package ru.zkir.urbaneye3d;

import com.jogamp.opengl.GLProfile;

import javax.swing.SwingUtilities;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Runs JOGL's one-time initialization on a background thread and tells the Swing event thread when it is done.
 * <p>
 * Why: on macOS, the first {@link GLProfile} initialization waits for the AppKit main thread. If it runs on the
 * Swing event thread (EDT) while the AppKit thread waits for the EDT - which happens whenever an accessibility
 * client (window manager, launcher, automation tool) queries the focus owner - JOSM deadlocks forever at
 * "Rendering data set...". So the EDT must never trigger the first initialization, nor wait for it:
 * anything that creates a GL component (the {@link Renderer3D}) is created only from {@link #whenReady}.
 */
public class GLInitializer {

    /** How long a caller waits before a stuck initialization is reported as a failure.
     *  Must be declared before JOGL: static fields are initialized in declaration order. */
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(60);

    private static final GLInitializer JOGL = new GLInitializer(() -> {
        GLProfile.initSingleton();
        GLProfile.get(GLProfile.GL2);
    });

    private final Runnable initAction;
    private final Duration timeout;
    private CompletableFuture<Void> future;

    GLInitializer(Runnable initAction) {
        this(initAction, DEFAULT_TIMEOUT);
    }

    GLInitializer(Runnable initAction, Duration timeout) {
        this.initAction = initAction;
        this.timeout = timeout;
    }

    Duration timeout() {
        return timeout;
    }

    /** The process-wide initializer for JOGL. */
    public static GLInitializer jogl() {
        return JOGL;
    }

    /**
     * Starts initialization on a daemon thread, once. Later calls return the same future. Never blocks.
     */
    public synchronized CompletableFuture<Void> start() {
        if (future == null) {
            long t0 = System.nanoTime();
            UrbanEye3dPlugin.debugMsg("OpenGL initialization started");
            future = CompletableFuture.runAsync(initAction, r -> {
                Thread t = new Thread(r, "UrbanEye3D-GL-init");
                t.setDaemon(true);
                t.start();
            });
            future.whenComplete((v, e) -> UrbanEye3dPlugin.debugMsg("OpenGL initialization "
                    + (e == null ? "finished" : "FAILED: " + unwrap(e)) + " in " + (System.nanoTime() - t0) / 1_000_000 + " ms"));
        }
        return future;
    }

    /**
     * Starts initialization if needed, then runs exactly one of the callbacks on the event thread once it has
     * finished (also when it finished long ago). Never blocks. An initialization still running after the timeout is
     * reported through {@code onFailure} with a {@link java.util.concurrent.TimeoutException}; it keeps running, and
     * a later call succeeds once it has finished.
     *
     * @param onSuccess called when OpenGL is ready
     * @param onFailure called with the original exception when initialization failed or timed out
     */
    public void whenReady(Runnable onSuccess, Consumer<Throwable> onFailure) {
        start().copy().orTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS)
                .whenComplete((v, e) -> SwingUtilities.invokeLater(() -> {
                    if (e == null) {
                        onSuccess.run();
                    } else {
                        onFailure.accept(unwrap(e));
                    }
                }));
    }

    private static Throwable unwrap(Throwable e) {
        return (e instanceof CompletionException && e.getCause() != null) ? e.getCause() : e;
    }
}
