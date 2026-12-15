package ru.zkir.urbaneye3d;

import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link GLInitializer}: OpenGL (JOGL) initialization must never run on, or block, the Swing event thread.
 * <p>
 * On macOS, JOGL's first initialization waits for the AppKit main thread. If the AppKit thread is at that moment
 * waiting for the event thread (e.g. an accessibility client asks for the focus owner), initializing on the event
 * thread deadlocks JOSM at "Rendering data set...". These tests need neither OpenGL nor macOS: a fake init action
 * stands in for JOGL.
 */
class GLInitializerTest {

    private static final long TIMEOUT_S = 10;

    @Test
    void initRunsOnDaemonThreadOffTheEventThread() throws Exception {
        AtomicReference<Thread> initThread = new AtomicReference<>();
        AtomicBoolean initOnEdt = new AtomicBoolean(true);
        GLInitializer initializer = new GLInitializer(() -> {
            initThread.set(Thread.currentThread());
            initOnEdt.set(SwingUtilities.isEventDispatchThread());
        });

        AtomicReference<CompletableFuture<Void>> future = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> future.set(initializer.start()));
        future.get().get(TIMEOUT_S, TimeUnit.SECONDS);

        Thread t = initThread.get();
        assertNotNull(t);
        assertTrue(t.isDaemon(), "init thread must be a daemon");
        assertEquals("UrbanEye3D-GL-init", t.getName());
        assertFalse(initOnEdt.get(), "init must not run on the event thread");
    }

    /** The shared JOGL instance must be fully configured (a null timeout crashed whenReady in JOSM). */
    @Test
    void sharedJoglInstanceHasATimeout() {
        assertNotNull(GLInitializer.jogl().timeout());
    }

    @Test
    void startIsIdempotent() throws Exception {
        AtomicInteger runs = new AtomicInteger();
        GLInitializer initializer = new GLInitializer(runs::incrementAndGet);

        CompletableFuture<Void> f1 = initializer.start();
        CompletableFuture<Void> f2 = initializer.start();
        assertSame(f1, f2);
        f1.get(TIMEOUT_S, TimeUnit.SECONDS);
        assertEquals(1, runs.get());
    }

    @Test
    void whenReadyRunsSuccessOnEventThreadAfterInit() throws Exception {
        GLInitializer initializer = new GLInitializer(() -> { });
        CountDownLatch done = new CountDownLatch(1);
        AtomicBoolean onEdt = new AtomicBoolean();
        AtomicBoolean failed = new AtomicBoolean();

        initializer.whenReady(() -> {
            onEdt.set(SwingUtilities.isEventDispatchThread());
            done.countDown();
        }, e -> failed.set(true));

        assertTrue(done.await(TIMEOUT_S, TimeUnit.SECONDS), "onSuccess was not called");
        assertTrue(onEdt.get(), "onSuccess must run on the event thread");
        assertFalse(failed.get());
    }

    @Test
    void whenReadyAfterCompletionStillRuns() throws Exception {
        GLInitializer initializer = new GLInitializer(() -> { });
        initializer.start().get(TIMEOUT_S, TimeUnit.SECONDS);

        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        initializer.whenReady(done::countDown, failure::set);
        assertTrue(done.await(TIMEOUT_S, TimeUnit.SECONDS), "onSuccess was not called, failure: " + failure.get());
        assertNull(failure.get());
    }

    @Test
    void failureIsReportedOnEventThreadAndSuccessNotRun() throws Exception {
        IllegalStateException noGl = new IllegalStateException("no GL");
        GLInitializer initializer = new GLInitializer(() -> { throw noGl; });
        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Throwable> reported = new AtomicReference<>();
        AtomicBoolean onEdt = new AtomicBoolean();
        AtomicBoolean succeeded = new AtomicBoolean();

        initializer.whenReady(() -> succeeded.set(true), e -> {
            reported.set(e);
            onEdt.set(SwingUtilities.isEventDispatchThread());
            done.countDown();
        });

        assertTrue(done.await(TIMEOUT_S, TimeUnit.SECONDS), "onFailure was not called");
        assertSame(noGl, reported.get());
        assertTrue(onEdt.get(), "onFailure must run on the event thread");
        assertFalse(succeeded.get());
    }

    /**
     * Regression test for the macOS hang: the init action itself needs the event thread to make progress
     * (as JOGL needs the AppKit thread, which is waiting for the event thread). Requesting the 3D window from the
     * event thread must neither block it nor deadlock.
     */
    @Test
    void doesNotDeadlockWhenInitNeedsTheEventThread() throws Exception {
        GLInitializer initializer = new GLInitializer(() -> {
            CountDownLatch edt = new CountDownLatch(1);
            SwingUtilities.invokeLater(edt::countDown);
            try {
                if (!edt.await(TIMEOUT_S, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("EDT blocked");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
        });
        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        AtomicLong callMs = new AtomicLong();

        SwingUtilities.invokeAndWait(() -> {
            long t0 = System.nanoTime();
            initializer.whenReady(done::countDown, failure::set);
            callMs.set((System.nanoTime() - t0) / 1_000_000);
        });

        assertTrue(callMs.get() < 1000, "whenReady blocked the event thread for " + callMs.get() + " ms");
        assertTrue(done.await(TIMEOUT_S, TimeUnit.SECONDS),
                "onSuccess was not called: initialization deadlocked, failure: " + failure.get());
        assertNull(failure.get());
    }

    /**
     * An initialization that never finishes must be reported as a failure after the timeout instead of leaving the
     * 3D window silently missing; once it does finish, later requests succeed.
     */
    @Test
    void stuckInitIsReportedAfterTimeoutAndLaterRequestsSucceed() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        GLInitializer initializer = new GLInitializer(() -> {
            try {
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, Duration.ofMillis(200));

        CountDownLatch failed = new CountDownLatch(1);
        AtomicReference<Throwable> reported = new AtomicReference<>();
        AtomicBoolean succeeded = new AtomicBoolean();
        initializer.whenReady(() -> succeeded.set(true), e -> {
            reported.set(e);
            failed.countDown();
        });
        assertTrue(failed.await(TIMEOUT_S, TimeUnit.SECONDS), "a stuck initialization was not reported");
        assertTrue(reported.get() instanceof TimeoutException, "expected TimeoutException, got " + reported.get());
        assertFalse(succeeded.get());

        release.countDown();
        initializer.start().get(TIMEOUT_S, TimeUnit.SECONDS);
        CountDownLatch done = new CountDownLatch(1);
        initializer.whenReady(done::countDown, reported::set);
        assertTrue(done.await(TIMEOUT_S, TimeUnit.SECONDS), "onSuccess was not called after a late initialization");
    }

}
