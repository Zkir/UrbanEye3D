package ru.zkir.urbaneye3d;

import com.jogamp.common.nio.Buffers;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.GLProfile;
import com.jogamp.opengl.GLOffscreenAutoDrawable;
import com.jogamp.opengl.GLDrawableFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.data.coor.LatLon;
import org.openstreetmap.josm.data.osm.DataSet;
import org.openstreetmap.josm.data.osm.Node;
import org.openstreetmap.josm.data.preferences.JosmBaseDirectories;
import org.openstreetmap.josm.data.preferences.JosmUrls;
import org.openstreetmap.josm.data.projection.ProjectionRegistry;
import org.openstreetmap.josm.data.projection.Projections;
import org.openstreetmap.josm.spi.preferences.Config;
import org.openstreetmap.josm.spi.preferences.MemoryPreferences;
import ru.zkir.urbaneye3d.utils.Mesh;
import ru.zkir.urbaneye3d.utils.ObjImporter;
import ru.zkir.urbaneye3d.utils.Point3D;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Renders every model shipped in /models as a standalone preview image into
 * docs/images/model_previews/. The images are committed and referenced from
 * docs/ASSET-LIST.md, which AssetListTest checks.
 *
 * Requires an OpenGL context, just like RendererTest, so this test is excluded
 * from the headless GitHub workflows.
 */
class ModelPreviewTest {

    private static final Path PREVIEW_DIR = Paths.get("docs", "images", "model_previews");
    private static final int SIZE = 256;
    /**
     * Offscreen OpenGL has no multisample buffers here, so anti-aliasing is done by
     * supersampling: the frame is rendered larger and then averaged down.
     */
    private static final int SUPER_SAMPLING = 4;
    private static final int RENDER_SIZE = SIZE * SUPER_SAMPLING;
    private static final LatLon MODEL_ORIGIN = new LatLon(55.7538654, 37.6168927);
    /** Largest dimension of a model in the rendered frame, in meters. */
    private static final double REFERENCE_SIZE_M = 12.0;
    /**
     * Most models (statues, bus stops, benches) face the opposite way from the default camera,
     * so previews are taken from the front, turned by 45 degrees in the XY plane.
     */
    private static final double CAMERA_AZIMUTH_DEG = 135.0;
    private static final double CAMERA_ELEVATION_DEG = 20.0;

    @BeforeAll
    public static void setUp() throws Exception {
        Config.setPreferencesInstance(new MemoryPreferences());
        Config.setBaseDirectoriesProvider(JosmBaseDirectories.getInstance());
        Config.setUrlsProvider(JosmUrls.getInstance());
        ProjectionRegistry.setProjection(Projections.getProjectionByCode("EPSG:3857"));
        Files.createDirectories(PREVIEW_DIR);
    }

    @Test
    void renderPreviewForEachModel() throws Exception {
        List<String> models = findModels();
        assertTrue(!models.isEmpty(), "No models found under src/main/resources/models");

        GLProfile profile = GLProfile.get(GLProfile.GL2);
        GLCapabilities capabilities = new GLCapabilities(profile);
        GLDrawableFactory factory = GLDrawableFactory.getFactory(profile);

        List<String> problems = new ArrayList<>();
        for (String modelPath : models) {
            Mesh mesh = new ObjImporter().loadModel(modelPath);
            assertNotNull(mesh, "Failed to load model: " + modelPath);

            // Every model is normalized to a common size before rendering: the projection near
            // plane is 10 m, so a 0.5 m object could not be framed from close enough otherwise.
            double modelSize = modelSize(mesh);
            mesh.scale(REFERENCE_SIZE_M / modelSize);

            // Models stand on the ground (z = 0), while the camera looks at the origin,
            // so each model is lowered by half of its own height to sit in the middle of the frame.
            double sink = (mesh.getMinBounds().z + mesh.getMaxBounds().z) / 2.0;

            BufferedImage image = downscale(renderSingleModel(factory, capabilities, mesh, sink));
            assertNotNull(image, "No image rendered for " + modelPath);

            // Models are flat shaded, so counting colors is not a reliable "is it there" test.
            // The background is the most common color; what must be true is that the model
            // is actually framed: its silhouette has to span most of the frame.
            double extent = silhouetteExtent(image);
            if (extent < 0.5) {
                problems.add(modelPath + " silhouette spans only " + Math.round(extent * 100) + "% of the frame");
                continue;
            }

            String previewName = modelPath.substring(modelPath.lastIndexOf('/') + 1).replace(".obj", ".png");
            ImageIO.write(image, "png", PREVIEW_DIR.resolve(previewName).toFile());
        }

        assertTrue(problems.isEmpty(), "Some models did not render properly:\n" + String.join("\n", problems));
    }

    private List<String> findModels() throws IOException {
        Path models = Paths.get("src", "main", "resources", "models");
        try (Stream<Path> stream = Files.walk(models)) {
            return stream.filter(Files::isRegularFile)
                    .map(p -> "/models/" + models.relativize(p).toString().replace('\\', '/'))
                    .filter(p -> p.endsWith(".obj"))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    /** The same offscreen pipeline as in RendererTest: a scene with a single model, no ground plane. */
    private BufferedImage renderSingleModel(GLDrawableFactory factory, GLCapabilities capabilities, Mesh mesh, double sink) {
        Scene scene = new Scene();
        Node node = new Node(MODEL_ORIGIN);
        DataSet dataSet = new DataSet(node);
        RenderableElement element = RenderableElement.createFromModel(node, MODEL_ORIGIN, mesh, 0, -sink);
        assertNotNull(element, "Cannot create a renderable element for the model");
        scene.applyUpdate(new Scene.SceneUpdate(java.util.Collections.singletonList(element), new ArrayList<>()));

        Renderer3D renderer3D = new Renderer3D(scene);
        renderer3D.setCameraPosition(MODEL_ORIGIN);
        renderer3D.setCameraOrbit(cameraDistanceFor(mesh), CAMERA_ELEVATION_DEG, CAMERA_AZIMUTH_DEG);

        GLOffscreenAutoDrawable offscreen = factory.createOffscreenAutoDrawable(null, capabilities, null, RENDER_SIZE, RENDER_SIZE);
        offscreen.addGLEventListener(renderer3D);

        BufferedImage[] captured = new BufferedImage[1];
        offscreen.addGLEventListener(new GLEventListener() {
            @Override
            public void init(GLAutoDrawable drawable) {
            }

            @Override
            public void dispose(GLAutoDrawable drawable) {
            }

            @Override
            public void display(GLAutoDrawable drawable) {
                renderer3D.display(drawable);

                GL2 gl = drawable.getGL().getGL2();
                ByteBuffer buffer = Buffers.newDirectByteBuffer(RENDER_SIZE * RENDER_SIZE * 4);
                gl.glReadPixels(0, 0, RENDER_SIZE, RENDER_SIZE, GL2.GL_RGBA, GL2.GL_UNSIGNED_BYTE, buffer);

                BufferedImage image = new BufferedImage(RENDER_SIZE, RENDER_SIZE, BufferedImage.TYPE_INT_ARGB);
                int[] pixels = new int[RENDER_SIZE * RENDER_SIZE];
                for (int y = 0; y < RENDER_SIZE; y++) {
                    for (int x = 0; x < RENDER_SIZE; x++) {
                        int r = buffer.get() & 0xFF;
                        int g = buffer.get() & 0xFF;
                        int b = buffer.get() & 0xFF;
                        int a = buffer.get() & 0xFF;
                        pixels[(RENDER_SIZE - 1 - y) * RENDER_SIZE + x] = (a << 24) | (r << 16) | (g << 8) | b;
                    }
                }
                image.setRGB(0, 0, RENDER_SIZE, RENDER_SIZE, pixels, 0, RENDER_SIZE);
                captured[0] = image;
            }

            @Override
            public void reshape(GLAutoDrawable drawable, int x, int y, int w, int h) {
                renderer3D.reshape(drawable, x, y, w, h);
            }
        });

        offscreen.display();
        offscreen.destroy();
        return captured[0];
    }

    /** Box filter downscale: SUPER_SAMPLING x SUPER_SAMPLING blocks averaged into one pixel. */
    private BufferedImage downscale(BufferedImage big) {
        BufferedImage small = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int a = 0, r = 0, g = 0, b = 0;
                for (int dy = 0; dy < SUPER_SAMPLING; dy++) {
                    for (int dx = 0; dx < SUPER_SAMPLING; dx++) {
                        int rgb = big.getRGB(x * SUPER_SAMPLING + dx, y * SUPER_SAMPLING + dy);
                        a += (rgb >> 24) & 0xFF;
                        r += (rgb >> 16) & 0xFF;
                        g += (rgb >> 8) & 0xFF;
                        b += rgb & 0xFF;
                    }
                }
                int n = SUPER_SAMPLING * SUPER_SAMPLING;
                small.setRGB(x, y, ((a / n) << 24) | ((r / n) << 16) | ((g / n) << 8) | (b / n));
            }
        }
        return small;
    }

    /**
     * How much of the frame the model silhouette spans, relative to the frame size.
     * The background is the most common color in a flat shaded render.
     */
    private double silhouetteExtent(BufferedImage image) {
        // The corner pixel is background in every frame that contains a model.
        int background = image.getRGB(0, 0);

        int minX = image.getWidth(), maxX = -1;
        int minY = image.getHeight(), maxY = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (image.getRGB(x, y) == background) {
                    continue;
                }
                minX = Math.min(minX, x);
                maxX = Math.max(maxX, x);
                minY = Math.min(minY, y);
                maxY = Math.max(maxY, y);
            }
        }
        if (maxX < minX) {
            return 0.0;
        }
        int spanX = maxX - minX + 1;
        int spanY = maxY - minY + 1;
        return (double) Math.max(spanX, spanY) / Math.min(image.getWidth(), image.getHeight());
    }

    /** Largest dimension of the model bounding box, in meters. */
    private double modelSize(Mesh mesh) {
        Point3D min = mesh.getMinBounds();
        Point3D max = mesh.getMaxBounds();
        return Math.max(max.x - min.x, Math.max(max.y - min.y, max.z - min.z));
    }

    /**
     * Fits the model into the frame: the camera looks at the origin, so the distance is
     * chosen from the model's own bounding box. Models are pre-scaled to a common size,
     * because the projection near plane (10 m) does not let a small model be framed closely.
     */
    private double cameraDistanceFor(Mesh mesh) {
        return modelSize(mesh) * 1.8;
    }
}
