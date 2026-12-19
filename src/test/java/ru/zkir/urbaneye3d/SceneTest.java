package ru.zkir.urbaneye3d;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.data.osm.OsmPrimitive;
import org.openstreetmap.josm.data.osm.PrimitiveId;
import org.openstreetmap.josm.data.osm.DataSet;
import org.openstreetmap.josm.io.OsmReader;
import org.openstreetmap.josm.spi.preferences.Config;
import ru.zkir.urbaneye3d.utils.Mesh;
import ru.zkir.urbaneye3d.utils.Point3D;

import org.openstreetmap.josm.data.osm.Node;
import org.openstreetmap.josm.data.osm.Way;
import org.openstreetmap.josm.data.coor.LatLon;
import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import ru.zkir.urbaneye3d.utils.FlatEarth;
import ru.zkir.urbaneye3d.utils.ObjImporter;

import static org.junit.jupiter.api.Assertions.*;
import static ru.zkir.urbaneye3d.RoofGeneratorTopologyTest.*;
import static ru.zkir.urbaneye3d.utils.ObjExporter.saveMeshToObj;
import static ru.zkir.urbaneye3d.utils.Settings.SAVE_TEST_RESULTS_TO_FILE;

import org.openstreetmap.josm.data.preferences.JosmBaseDirectories;
import org.openstreetmap.josm.data.preferences.JosmUrls;
import org.openstreetmap.josm.spi.preferences.MemoryPreferences;

class SceneTest {
    private static final String TEST_OUTPUT_DIR = "target/test-output/scene";

    @BeforeAll
    public static void setUp() throws IOException {
        if(SAVE_TEST_RESULTS_TO_FILE) {
            Files.createDirectories(Paths.get(TEST_OUTPUT_DIR));
        }
        Config.setPreferencesInstance(new MemoryPreferences());
        Config.setBaseDirectoriesProvider(JosmBaseDirectories.getInstance());
        Config.setUrlsProvider(JosmUrls.getInstance());
    }

    private DataSet loadDataSetFromOsmFile(String resourceName) throws Exception {
        InputStream is = getClass().getResourceAsStream("/osm_test_files/" + resourceName);
        if (is == null) {
            throw new IllegalArgumentException("Resource not found: " + resourceName);
        }
        return OsmReader.parseDataSet(is, null);
    }

    /**
     * If there building parts belonging to the building, the building itself is not rendered.
     */
    @Test
    void testBuildingWithPartIsNotRendered() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("building_with_part.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        // We expect only the building:part to be rendered, not the parent building.
        assertEquals(1, scene.renderableElements.size());
    }


    /**
     * Here we test how relation type=building affects geometry generation
     * We have a tailored case (although reported by a real user, see  github issue #82)
     * There are two overlapping buildings, so spatial check is not able to properly assign parts to the outlines.
     * So two relations of type=building are invited to help us out.
     * we test that both outlines are suppressed (since both have parts) and attributes are properly inherited
     */
    @Test
    void testOverlappingBuildingRelations() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("relation_type_building.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Primitives are referred to by the name tag, to avoid dependence on id formatting
        Map<String, OsmPrimitive> named = new HashMap<>();
        for (OsmPrimitive primitive : dataSet.allPrimitives()) {
            if (primitive.hasKey("name")) {
                named.put(primitive.get("name"), primitive);
            }
        }
        Map<PrimitiveId, RenderableElement> rendered = new HashMap<>();
        for (RenderableElement element : scene.renderableElements) {
            rendered.put(element.primitiveId, element);
        }

        // Assert: only building parts are rendered, both outline buildings have their own parts
        assertEquals(7, scene.renderableElements.size(),
                "Expected 7 building parts, but got " + scene.renderableElements.size());
        for (String outline : new String[]{"upper outline", "lower outline"}) {
            assertNull(rendered.get(named.get(outline).getPrimitiveId()),
                    outline + " should not be rendered as a solid volume");
        }

        // Assert: each part inherits its attributes from its own building (building:colour is inherited)
        Color red = new Color(255, 0, 0);
        Color green = new Color(0, 255, 0);
        assertEquals(red, rendered.get(named.get("slab").getPrimitiveId()).getMesh().materials.get(Mesh.WALL_COLOUR_IDX),
                "Slab belongs to the upper building");
        assertEquals(green, rendered.get(named.get("column1").getPrimitiveId()).getMesh().materials.get(Mesh.WALL_COLOUR_IDX),
                "Column belongs to the lower building");
    }

    @Test
    void testOverhangingBuildings() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("building_relation_priority.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // We expect 3 parts and one building, so just one outline out of two should be suppressed.
        assertEquals(4, scene.renderableElements.size(),
                "Expected 4 renderable elements (3 parts +1 outline), but got " + scene.renderableElements.size());

    }


    /**
     * A part is wrongly listed in two relations type=building with different outlines.
     * A part cannot have two parent buildings, so the relations are not used for it and the
     * geometric check decides; otherwise one outline is left without parts and is rendered as a volume.
     */
    @Test
    void testPartInTwoBuildingRelationsFallsBackToGeometry() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("part_in_two_building_relations.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        Map<String, OsmPrimitive> named = new HashMap<>();
        for (OsmPrimitive primitive : dataSet.allPrimitives()) {
            if (primitive.hasKey("name")) {
                named.put(primitive.get("name"), primitive);
            }
        }
        Map<PrimitiveId, RenderableElement> rendered = new HashMap<>();
        for (RenderableElement element : scene.renderableElements) {
            rendered.put(element.primitiveId, element);
        }

        // Assert: both outlines own their own part, so neither of them is rendered as a solid volume
        for (String outline : new String[]{"tower outline", "annex outline"}) {
            assertNull(rendered.get(named.get(outline).getPrimitiveId()),
                    outline + " should not be rendered as a solid volume");
        }
        assertEquals(2, scene.renderableElements.size(),
                "Expected 2 building parts and no outlines, but got " + scene.renderableElements.size());

        // Assert: each part inherits its attributes from the outline it really belongs to
        Color red = new Color(255, 0, 0);
        Color green = new Color(0, 255, 0);
        assertEquals(red, rendered.get(named.get("part of the tower").getPrimitiveId()).getMesh().materials.get(Mesh.WALL_COLOUR_IDX),
                "This part belongs to the red tower");
        assertEquals(green, rendered.get(named.get("part of the annex").getPrimitiveId()).getMesh().materials.get(Mesh.WALL_COLOUR_IDX),
                "This part belongs to the green annex");
    }


    /**
     * More complex belonging topology test.
     * Usually nodes of part lie on the same contour as building.
     * it's not a problem with a simple bbox test of belonging,
     * but is always very tricky for polygon/polygon topology test
     */
    @Test
    void testNodesOnContourBelonging() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("nodes_on_contour.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        // We expect only the building:part to be rendered, not the parent building.
        assertEquals(2, scene.renderableElements.size());
    }


    /**
     * Even more complex belonging topology test.
     * Part should be inside outer ring(s), but outside inner ring(s).
     */
    @Test
    void testMultipolygonBelonging() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("multipolygons_belonging.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        // We expect only the building:part to be rendered, not the parent building.
        assertEquals(3, scene.renderableElements.size());
    }


    /**
     * Even more complex multipolygon belonging topology test.
     * This time with common nodes for both outer and inner rings.
     */
    @Test
    void testMultipolygonBelonging2() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("multipolygons_belonging2.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        // We expect only the building:part to be rendered, not the parent building.
        assertEquals(1, scene.renderableElements.size());
    }


    @Test
    void roundRoofPentagon() throws Exception {

        DataSet dataSet = loadDataSetFromOsmFile("round_roof_pentagon.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        // We expect only the building:part to be rendered, not the parent building.
        assertEquals(1, scene.renderableElements.size());
    }


    /**
     * Test various buildings just from raw osm data
     */
    @Test
    void testCityCenter() throws Exception {

        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("city_center.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        if (SAVE_TEST_RESULTS_TO_FILE) {
            for (var re : scene.renderableElements) {
                saveMeshToObj(re.getMesh(), TEST_OUTPUT_DIR + "/CityCenter/" + re.primitiveId.toString() + ".obj");
            }
        }

        // Assert: Verify the outcome
        //  The exact numbers are not so important by themselves.
        //  What matters is that the composition of the scene does not change silently.
        //  Every "kind" of object is counted separately.
        Map<RenderableElement.ElementSource, Integer> objectsByType = new TreeMap<>();
        for (var re : scene.renderableElements) {
            objectsByType.merge(re.elementSource, 1, Integer::sum);
        }

        Map<RenderableElement.ElementSource, Integer> expectedByType = new TreeMap<>();
        expectedByType.put(RenderableElement.ElementSource.BUILDING, 5243); //with polygonal memorials and building=roof generated parts: roofs and columns
        expectedByType.put(RenderableElement.ElementSource.BARRIER, 475);
        expectedByType.put(RenderableElement.ElementSource.MAN_MADE, 1);
        expectedByType.put(RenderableElement.ElementSource.PREMADE_MODEL, 1133);
        expectedByType.put(RenderableElement.ElementSource.BILLBOARD, 5562); //including the trees generated inside forests
        expectedByType.put(RenderableElement.ElementSource.PROCEDURAL_MODEL, 38);

        // Every known kind must match its own number, not just the maps as wholes:
        // this keeps the message about the changed category specific.
        for (Map.Entry<RenderableElement.ElementSource, Integer> expected : expectedByType.entrySet()) {
            assertEquals(expected.getValue(), objectsByType.getOrDefault(expected.getKey(), 0),
                    "Number of " + expected.getKey() + " objects differs. ");
        }

        // And the total must be exactly the sum of the numbers above. If Scene starts producing
        // a kind of element that is not in the list, its own count is not checked, but the totals
        // stop matching, so a new ElementSource cannot slip into the scene unnoticed.
        int expectedTotal = expectedByType.values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(expectedTotal, scene.renderableElements.size(),
                "Total number of objects is not the sum of the counts by type.");

        long NumberOfBuildingPassagesCut =    scene.renderableElements.stream().filter(e -> e.building_passages > 0).count();
        long NumberOfBuildingPassagesFailed = scene.renderableElements.stream().filter(e -> e.building_passages < 0).count();
        //two of them belong to building=roof canopies, which have no walls to cut through
        assertEquals(108, NumberOfBuildingPassagesCut, "Number of cut building passages differs.");
        assertEquals(0, NumberOfBuildingPassagesFailed, "Some building passages failed.");

        //Some kind of hack: topology test for parts with building passage only.
        for (var re : scene.renderableElements) {
            if (re.building_passages>0) {
                //the name of the object must be in the message, otherwise a bad cut cannot be found in the scene
                RoofGeneratorTopologyTest.AssertMeshTopology(re.getMesh(), re.getMesh().getMinBounds().z, re.getMesh().getMaxBounds().z, re.primitiveId + " some roof shape");
            }
        }
    }

    /**
     * Here we test that buildings and building parts do not disappear suddenly.
     * Building is rendered even without specified height, and a part should follow
     * the height of the parent.
     */
    @Test
    void testPartWithoutHeight() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("part_without_height.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        assertEquals(1, scene.renderableElements.size());

    }

    @Test
    void testSkillionSteps() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("steps.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        assertEquals(1, scene.renderableElements.size());
        var re = scene.renderableElements.get(0);
        //ru.zkir.urbaneye3d.utils.ObjExporter.saveMeshToObj(re.getMesh(), "tests/output/skillion_steps.obj");
        //We do not have original height and min_height, so constraint test is just formal
        RoofGeneratorTopologyTest.AssertMeshTopology(re.getMesh(), re.getMesh().getMinBounds().z, re.getMesh().getMaxBounds().z, "unknown");

    }

    @Test
    void testBarriers() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("barriers.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        assertEquals(4, scene.renderableElements.size(), "Expected 4 barrier, but got " + scene.renderableElements.size());
        for (var re : scene.renderableElements) {
            RoofGeneratorTopologyTest.AssertMeshTopology(re.getMesh(), re.getMesh().getMinBounds().z, re.getMesh().getMaxBounds().z, "unknown");
        }
    }


    /**
     * This test checks to things:
     * 1. Man made should not be rendered, if specified as an outline role in building relation.
     * 2. Hyperboloids are generated correctly.
     */
    @Test
    void testManMadeAndParts1() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("shukhov_tower.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        assertEquals(6, scene.renderableElements.size(), "Expected 6 building parts rendered, but got " + scene.renderableElements.size());
        for (var re : scene.renderableElements) {
            RoofGeneratorTopologyTest.AssertMeshTopology(re.getMesh(), re.getMesh().getMinBounds().z, re.getMesh().getMaxBounds().z, "unknown");
        }
    }

    /**
     * Man-made object is suppressed if there are parts inside, even without building relation.
     * (I doubt however that it is always true)
     */
    @Test
    void testManMadeAndParts2() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("manmade_and_parts.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        assertEquals(1, scene.renderableElements.size(), "Expected 1 elements rendered, but got " + scene.renderableElements.size());
    }


    @Test
    void testSingleTree() {
        // Arrange
        DataSet dataSet = new DataSet();
        Node treeNode = new Node(new LatLon(55.75, 37.61));
        treeNode.put("natural", "tree");
        treeNode.put("height", "15");
        dataSet.addPrimitive(treeNode);

        Scene scene = new Scene();

        // Act
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert
        assertEquals(1, scene.renderableElements.size(), "Should have exactly one renderable element for the tree.");

        RenderableElement treeElement = scene.renderableElements.get(0);
        assertNotNull(treeElement.getMesh().textureName, "The texture name should be set for the tree.");
        assertTrue(treeElement.getMesh().textureName.contains("tree_"), "The texture name should contain 'tree_'.");

        Mesh treeMesh = treeElement.getMesh();
        assertNotNull(treeMesh, "Tree mesh should not be null.");

        // More detailed topology assertions
        assertBillboardTopology(treeMesh);
    }

    @Test
    void testForest() {
        // Arrange
        DataSet dataSet = new DataSet();
        Node n1 = new Node(new LatLon(55.750, 37.610));
        Node n2 = new Node(new LatLon(55.751, 37.610));
        Node n3 = new Node(new LatLon(55.751, 37.611));
        Node n4 = new Node(new LatLon(55.750, 37.611));
        dataSet.addPrimitive(n1);
        dataSet.addPrimitive(n2);
        dataSet.addPrimitive(n3);
        dataSet.addPrimitive(n4);

        Way forestWay = new Way();
        forestWay.setNodes(Arrays.asList(n1, n2, n3, n4, n1));
        forestWay.put("natural", "wood");
        dataSet.addPrimitive(forestWay);

        // Set high density for testing
        Config.getPref().putInt("urbaneye3d.forest-density", 100);

        Scene scene = new Scene();

        // Act
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert
        // Area is roughly 111m * 63m = 7000 m2.
        // treeDensity = 1.0 * 0.01 = 0.01 trees/m2.
        // Expected treeCount = 7000 * 0.01 = 70 trees.
        assertTrue(scene.renderableElements.size() > 10, "Should have generated multiple trees for the forest. Got: " + scene.renderableElements.size());

        for (RenderableElement element : scene.renderableElements) {
            assertTrue(element.getMesh().textureName.contains("tree_"), "Unexpected tree texture name '" + element.getMesh().textureName + "'");
            assertTrue(element.origin.lat() >= 55.7499 && element.origin.lat() <= 55.7511);
            assertTrue(element.origin.lon() >= 37.6099 && element.origin.lon() <= 37.6111);
        }
    }

    @Test
    void testMixedForest() {
        // Arrange
        DataSet dataSet = new DataSet();
        Node n1 = new Node(new LatLon(55.750, 37.610));
        Node n2 = new Node(new LatLon(55.751, 37.610));
        Node n3 = new Node(new LatLon(55.751, 37.611));
        Node n4 = new Node(new LatLon(55.750, 37.611));
        dataSet.addPrimitive(n1);
        dataSet.addPrimitive(n2);
        dataSet.addPrimitive(n3);
        dataSet.addPrimitive(n4);

        Way forestWay = new Way();
        forestWay.setNodes(Arrays.asList(n1, n2, n3, n4, n1));
        forestWay.put("natural", "wood");
        forestWay.put("leaf_type", "mixed");
        dataSet.addPrimitive(forestWay);

        // Set high density for testing
        Config.getPref().putInt("urbaneye3d.forest-density", 100);

        Scene scene = new Scene();

        // Act
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert
        assertTrue(scene.renderableElements.size() > 20, "Should have generated many trees for the mixed forest.");

        long broadleavedCount = scene.renderableElements.stream()
                .filter(e -> "/textures/trees/tree_000.png".equals(e.getMesh().textureName))
                .count();
        long needleleavedCount = scene.renderableElements.stream()
                .filter(e -> "/textures/trees/tree_001.png".equals(e.getMesh().textureName))
                .count();

        assertTrue(broadleavedCount > 0, "Mixed forest should contain broadleaved trees (/textures/trees/tree_000.png).");
        assertTrue(needleleavedCount > 0, "Mixed forest should contain needleleaved trees (/textures/trees/tree_001.png).");
    }

    private void assertBillboardTopology(Mesh mesh) {
        assertNotNull(mesh, "Mesh should not be null for a billboard.");
        assertEquals(8, mesh.verts.size(), "Billboard mesh should have 8 vertices.");
        assertEquals(2, mesh.faces.size(), "Billboard mesh should have 2 faces.");
        assertEquals(4, mesh.uvs.size(), "Billboard mesh should have 4 UV coordinates.");

        assertNoZeroLengthEdges(mesh, "BillboardTree");
        assertNoDuplicatesInFaces(mesh, "BillboardTree");
        assertFaceListEquity(mesh, "BillboardTree");
        assertBillboardNormals(mesh);
    }

    private void assertBillboardNormals(Mesh mesh) {
        assertEquals(2, mesh.faces.size(), "Billboard normal check requires exactly 2 faces.");

        // Calculate normal for the first face
        int[] face1 = mesh.faces.get(0);
        Point3D v0 = mesh.verts.get(face1[0]);
        Point3D v1 = mesh.verts.get(face1[1]);
        Point3D v2 = mesh.verts.get(face1[2]);
        Point3D normal1 = calculateNormal(v0, v1, v2);

        // Calculate normal for the second face
        int[] face2 = mesh.faces.get(1);
        v0 = mesh.verts.get(face2[0]);
        v1 = mesh.verts.get(face2[1]);
        v2 = mesh.verts.get(face2[2]);
        Point3D normal2 = calculateNormal(v0, v1, v2);

        // Assert that normals are perpendicular (dot product is close to zero)
        assertEquals(0, normal1.dot(normal2), 1e-6, "Normals of billboard planes should be perpendicular.");

        // Assert that normals are horizontal (Z component is zero)
        assertEquals(0, normal1.z, 1e-6, "Normal of the first plane should be horizontal (Z=0).");
        assertEquals(0, normal2.z, 1e-6, "Normal of the second plane should be horizontal (Z=0).");
    }

    @Test
    void testStreetLamp() throws Exception {
        // Arrange
        DataSet dataSet = loadDataSetFromOsmFile("street_lamp.osm");
        Scene scene = new Scene();

        // Act
        scene.applyUpdate(scene.calculateUpdate(dataSet));

        // Assert
        assertEquals(1, scene.renderableElements.size(), "Should have exactly one renderable element for the street lamp.");

        RenderableElement lampElement = scene.renderableElements.get(0);
        assertNotNull(lampElement.getMesh(), "Street lamp mesh should not be null.");
        assertTrue(!lampElement.getMesh().verts.isEmpty(), "Street lamp mesh should have vertices.");
        assertNull(lampElement.getMesh().textureName, "The texture name should be null for the street lamp.");
    }

    @Test
    void testColoredModelLoads() {
        // Arrange
        ObjImporter importer = new ObjImporter();

        // Act
        Mesh mesh = importer.loadModel("/models/colored_cube.obj");

        // Assert
        assertNotNull(mesh, "Mesh should not be null.");
        assertEquals(8, mesh.verts.size(), "Should have 8 vertices.");
        assertEquals(6, mesh.faces.size(), "Should have 6 faces.");
        assertEquals(3, mesh.materials.size(), "Should have 3 materials loaded from .mtl file.");

        // Check that the specific colors were loaded
        assertTrue(mesh.materials.contains(Color.RED), "Material list should contain RED");
        assertTrue(mesh.materials.contains(Color.GREEN), "Material list should contain GREEN");
        assertTrue(mesh.materials.contains(Color.BLUE), "Material list should contain BLUE");

        // Check that the faces are assigned the correct materials
        long redFaces = mesh.faceMaterials.stream().map(i -> mesh.materials.get(i)).filter(c -> c.equals(Color.RED)).count();
        long greenFaces = mesh.faceMaterials.stream().map(i -> mesh.materials.get(i)).filter(c -> c.equals(Color.GREEN)).count();
        long blueFaces = mesh.faceMaterials.stream().map(i -> mesh.materials.get(i)).filter(c -> c.equals(Color.BLUE)).count();

        assertEquals(2, redFaces, "Should be 2 red faces.");
        assertEquals(2, greenFaces, "Should be 2 green faces.");
        assertEquals(2, blueFaces, "Should be 2 blue faces.");
    }

    @Test
    void testTreeSpeciesEnrichment() {
        // Arrange
        DataSet dataSet = new DataSet();
        Node treeNode = new Node(new LatLon(55.0, 37.0));
        treeNode.put("natural", "tree");
        treeNode.put("species", "Abies alba");
        dataSet.addPrimitive(treeNode);

        Scene scene = new Scene();

        // Act
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert
        assertEquals(1, scene.renderableElements.size());
        RenderableElement treeElement = scene.renderableElements.get(0);

        // Abies alba should be enriched to needleleaved, so it should get tree_001.png
        // (based on current textures.cfg)
        assertEquals("/textures/trees/tree_001.png", treeElement.getMesh().textureName);
    }

    @Test
    /**
     * The main purpose of this test is to verify that barrier=gate makes hole in liner barrier and
     *  gate object put in the hole is oriented properly
     */
    void testBarrierGate() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("barrier_gate.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        // We expect 2 elements: the wall and the the gate
        assertEquals(2, scene.renderableElements.size(), "Expected 2 elements, but got " + scene.renderableElements.size());

        RenderableElement wall = null;
        RenderableElement gate = null;
        for (var re : scene.renderableElements) {
            OsmPrimitive primitive = dataSet.getPrimitiveById(re.primitiveId);
            String ref = primitive.get("ref");
            
            if ("0".equals(ref)) {
                wall = re;
            }

            if ("1".equals(ref)) {
                gate = re;
            }
        }

        assertNotNull(wall, "Wall element not found");
        assertNotNull(gate, "Gate element not found");

        // The wall should have been split into two segments by the gate gap.
        // For a simple buffered line without gap, we'd have a single closed polygon (box).
        // With a gap in the middle, we have two separate polygons.
        // In our Mesh, this means more vertices/faces than a single box.
        // A single wall segment (box) has 24 vertices (6 faces * 4 verts).
        // Two wall segments should have roughly double.
        assertTrue(wall.getMesh().faces.size() >= 12, "Wall should have at least 12 faces (two segments), but got " + wall.getMesh().faces.size());

        // Verify gate orientation.
        assertEquals(120, Math.round(gate.direction) % 180, "gate should be orientated along the wall");

    }

    @Test
    /**
     * here we test automatic orientations of various objects
     */
    void testAutomaticOrientations() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("auto_orientation.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Mapping ref -> expected orientation (rounded and normalized to [0..359])
        Map<String, Integer> expectedOrientations = new HashMap<>();
        expectedOrientations.put("1", 120);
        expectedOrientations.put("2", 72);
        expectedOrientations.put("3", 120);
        expectedOrientations.put("4", 94);
        expectedOrientations.put("5", 301);
        expectedOrientations.put("6", 29);
        expectedOrientations.put("7", 0);
        expectedOrientations.put("8", 120);
        expectedOrientations.put("9", 298);
        expectedOrientations.put("10", 121);
        expectedOrientations.put("11", 102);
        expectedOrientations.put("12", 295);
        expectedOrientations.put("13", 107);
        expectedOrientations.put("14", 86);
        expectedOrientations.put("15", 143);
        expectedOrientations.put("16", 70);
        expectedOrientations.put("17", 250);
        expectedOrientations.put("18", 30);

        // Assert: Verify the outcome
        assertEquals(expectedOrientations.size() + 1 , scene.renderableElements.size(),
                "Expected "+expectedOrientations.size()+" elements, but got " + scene.renderableElements.size());

        for (var re : scene.renderableElements) {
            OsmPrimitive primitive = dataSet.getPrimitiveById(re.primitiveId);

            String ref = primitive.get("ref");
            if (ref != null ) {
                int expected = expectedOrientations.get(ref);
                int actual = (int) (Math.round(re.direction + 360) % 360);
                assertEquals(expected, actual, "Orientation mismatch for ref=" + ref + " (" + primitive.getPrimitiveId() + ")" + " Note: " + primitive.get("note"));
            }

            //UrbanEye3dPlugin.debugMsg(ref + " "   + Math.round(re.direction+360) % 360 + " Note: " + primitive.get("note"));
        }

    }

    @Test
    void testStreetCabinet() throws Exception {
        DataSet dataSet = loadDataSetFromOsmFile("street_cabinet.osm");
        Scene scene = new Scene();

        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        assertEquals(4, scene.renderableElements.size(), "Expected 4 street cabinet elements, but got " + scene.renderableElements.size());

        RenderableElement cab1 = null;
        for (var re : scene.renderableElements) {
            OsmPrimitive primitive = dataSet.getPrimitiveById(re.primitiveId);
            if (primitive.getId() == 1000001) {
                cab1 = re;
                break;
            }
        }

        assertNotNull(cab1, "Street cabinet with id 1000001 not found");
        assertNotNull(cab1.getMesh(), "Street cabinet mesh should not be null");

        RoofGeneratorTopologyTest.AssertMeshTopology(cab1.getMesh(), 0,2,"street_cabinet");

        RenderableElement cabDefault = null;
        for (var re : scene.renderableElements) {
            OsmPrimitive primitive = dataSet.getPrimitiveById(re.primitiveId);
            if (primitive.getId() == 1000002) {
                cabDefault = re;
                break;
            }
        }
        assertNotNull(cabDefault, "Street cabinet with id=1000002 (defaults) not found");
        assertNotNull(cabDefault.getMesh(), "Default street cabinet mesh should not be null");

        RenderableElement cabMinH = null;
        for (var re : scene.renderableElements) {
            OsmPrimitive primitive = dataSet.getPrimitiveById(re.primitiveId);
            if (primitive.getId() == 1000003) {
                cabMinH = re;
                break;
            }
        }
        assertNotNull(cabMinH, "Street cabinet with id=1000003 (min_height) not found");
        assertTrue(cabMinH.zOffset >= 0.25,
            "Cabinet with min_height=0.3 should have bottom above z=0.25");
    }

    @Test
    void testLocationRoof() throws Exception {
        DataSet dataSet = loadDataSetFromOsmFile("location_roof.osm");
        Scene scene = new Scene();

        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        Map<String, Double> expectedMinHeight = new HashMap<>();
        expectedMinHeight.put("01", 0.0);
        expectedMinHeight.put("02", 6.0);
        expectedMinHeight.put("03", 11.58);
        expectedMinHeight.put("04", 12.0);
        expectedMinHeight.put("05", 10.0);
        expectedMinHeight.put("06", 8.3);

        for (var re : scene.renderableElements) {
            OsmPrimitive primitive = dataSet.getPrimitiveById(re.primitiveId);
            String ref = primitive.get("ref");
            if (ref != null) {
                double expected = expectedMinHeight.get(ref);
                double actual =  Math.round(re.zOffset*100.0)/100.0;
                //double actual =  re.zOffset;
                assertEquals(expected, actual, "Min_height mismatch for ref=" + ref + " (" + primitive.getPrimitiveId() + ")" + " Note: " + primitive.get("note"));
            }
        }
    }

    @Test
    void testNonConvexGabled() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("gabled_nonconvex.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        assertEquals(1, scene.renderableElements.size());

        var re = scene.renderableElements.get(0);
        if (SAVE_TEST_RESULTS_TO_FILE) {
            saveMeshToObj(re.getMesh(), TEST_OUTPUT_DIR + "/NonConvexGabled/" + "testNonConvexGabled.obj");
        }
        //We do not have original height and min_height, so constraint test is just formal
        RoofGeneratorTopologyTest.assertNoVertexDuplicates(re.getMesh(), "Gabled_non_convex");
        RoofGeneratorTopologyTest.assertNoDegeneratedFaces(re.getMesh(), "Hipped_non_convex");
        RoofGeneratorTopologyTest.AssertMeshTopology(re.getMesh(), re.getMesh().getMinBounds().z, re.getMesh().getMaxBounds().z, "Gabled_non_convex");

    }

    @Test
    void testNonConvexHipped() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("hipped_nonconvex.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        assertEquals(1, scene.renderableElements.size());

        var re = scene.renderableElements.get(0);
        if (SAVE_TEST_RESULTS_TO_FILE) {
            saveMeshToObj(re.getMesh(), TEST_OUTPUT_DIR + "/NonConvexHipped/" + "testNonConvexHipped.obj");
        }
        RoofGeneratorTopologyTest.assertNoVertexDuplicates(re.getMesh(), "Hipped_non_convex");
        RoofGeneratorTopologyTest.assertNoDegeneratedFaces(re.getMesh(), "Hipped_non_convex");
        RoofGeneratorTopologyTest.AssertMeshTopology(re.getMesh(), re.getMesh().getMinBounds().z, re.getMesh().getMaxBounds().z, "Hipped_non_convex");

    }

    @Test
    void testHippedWithHole() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("hipped_with_hole.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        assertEquals(1, scene.renderableElements.size());

        var re = scene.renderableElements.get(0);
        if (SAVE_TEST_RESULTS_TO_FILE) {
            saveMeshToObj(re.getMesh(), TEST_OUTPUT_DIR + "/HippedWithHole/" + "testHippedWithHole.obj");
        }
        RoofGeneratorTopologyTest.assertNoVertexDuplicates(re.getMesh(), "HippedWithHole");
        RoofGeneratorTopologyTest.assertNoDegeneratedFaces(re.getMesh(), "HippedWithHole");
        RoofGeneratorTopologyTest.AssertMeshTopology(re.getMesh(), re.getMesh().getMinBounds().z, re.getMesh().getMaxBounds().z, "HippedWithHole");

    }

    /**
     * A building tagged building=roof and having no building parts is a canopy, not a solid volume:
     * the plugin generates its parts automatically, one building:part=roof plus four corner columns.
     */
    @Test
    void testRoofBuildingGetsParts() {
        // Arrange: a 10x6 building=roof, rotated by 30 degrees so that columns must follow the outline, not the BBox
        DataSet dataSet = new DataSet();
        LatLon center = new LatLon(55.75, 37.61);
        double cos = Math.cos(Math.toRadians(30));
        double sin = Math.sin(Math.toRadians(30));
        Way canopy = new Way();
        for (double[] corner : new double[][]{{-5, -3}, {5, -3}, {5, 3}, {-5, 3}}) {
            Node cornerNode = new Node(FlatEarth.fromLocalCoords(corner[0] * cos - corner[1] * sin,
                    corner[0] * sin + corner[1] * cos, center));
            dataSet.addPrimitive(cornerNode);
            canopy.addNode(cornerNode);
        }
        canopy.addNode(canopy.firstNode());
        canopy.put("building", "roof");
        canopy.put("min_height", "4");
        canopy.put("height", "6");
        canopy.put("roof:shape", "gabled");
        canopy.put("roof:height", "2");
        canopy.put("roof:colour", "#00ff00");
        dataSet.addPrimitive(canopy);

        Scene scene = new Scene();

        // Act
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: one roof and four columns
        assertEquals(5, scene.renderableElements.size(), "Expected a roof part plus four columns.");
        int roofs = 0;
        int columns = 0;
        for (var re : scene.renderableElements) {
            RoofGeneratorTopologyTest.AssertMeshTopology(re.getMesh(), re.getMesh().getMinBounds().z,
                    re.getMesh().getMaxBounds().z, "building=roof canopy");
            double top = re.getMesh().getMaxBounds().z;
            double bottom = re.getMesh().getMinBounds().z;
            if (top > 5.9 && top < 6.1) {
                //the roof: from the top down to the underside of the slab
                assertEquals(3.75, bottom, 0.01, "Roof slab is not extruded downwards");
                roofs++;
            } else {
                //a column: from the ground up to the underside of the roof.
                //The underside of a gabled roof slab is offset from the sloped surface, so above
                //a corner it is a bit lower than the nominal eaves height of 4 m.
                assertEquals(0.0, bottom, 0.01, "Column should stand on the ground");
                assertEquals(3.888, top, 0.02, "Column should reach the underside of the roof");
                //column must stand at a corner of the outline, inside the outline
                double cx = (re.getMesh().getMinBounds().x + re.getMesh().getMaxBounds().x) / 2;
                double cy = (re.getMesh().getMinBounds().y + re.getMesh().getMaxBounds().y) / 2;
                double along = cx * cos + cy * sin;     //in the coordinate system of the rotated outline
                double across = -cx * sin + cy * cos;
                assertTrue(Math.abs(along) < 5 && Math.abs(across) < 3,
                        "Column at (" + along + "," + across + ") is outside of the outline");
                assertTrue(Math.abs(along) > 4.4 && Math.abs(across) > 2.4,
                        "Column at (" + along + "," + across + ") does not stand at a corner of the outline");
                columns++;
            }
            if (SAVE_TEST_RESULTS_TO_FILE) {
                saveMeshToObj(re.getMesh(), TEST_OUTPUT_DIR + "/RoofCanopy/element_" + roofs + "_" + columns + ".obj");
            }
        }
        assertEquals(1, roofs, "Expected exactly one generated roof part");
        assertEquals(4, columns, "Expected exactly four generated columns");
    }

    /**
     * Columns of a canopy stand at the corners of the drawn outline, not at the corners of its bounding box:
     * an L-shaped outline has six corners, so it must get six columns, all of them inside the outline.
     */
    @Test
    void testRoofCanopyColumnsFollowOutlineCorners() {
        DataSet dataSet = new DataSet();
        LatLon center = new LatLon(55.75, 37.61);
        double[] xs = {0, 10, 10, 4, 4, 0};
        double[] ys = {0, 0, 4, 4, 10, 10};
        Way canopy = new Way();
        for (int i = 0; i < xs.length; i++) {
            Node node = new Node(FlatEarth.fromLocalCoords(xs[i] - 5, ys[i] - 5, center));
            dataSet.addPrimitive(node);
            canopy.addNode(node);
        }
        canopy.addNode(canopy.firstNode());
        canopy.put("building", "roof");
        canopy.put("min_height", "3");
        canopy.put("height", "4");
        dataSet.addPrimitive(canopy);

        Scene scene = new Scene();
        scene.applyUpdate(scene.calculateUpdate(dataSet));

        int columns = 0;
        for (var re : scene.renderableElements) {
            if (re.getMesh().getMinBounds().z > 1) {
                continue; //the roof, which floats
            }
            columns++;
            double cx = (re.getMesh().getMinBounds().x + re.getMesh().getMaxBounds().x) / 2;
            double cy = (re.getMesh().getMinBounds().y + re.getMesh().getMaxBounds().y) / 2;
            boolean inside = (cx > -5 && cx < 5 && cy > -5 && cy < -1) || (cx > -5 && cx < -1 && cy > -5 && cy < 5);
            assertTrue(inside, "Column at (" + cx + "," + cy + ") grows outside of the L-shaped outline");
        }
        assertEquals(6, columns, "An L-shaped outline has six corners, so six columns are expected");
    }

    /**
     * A column ends where the underside of the roof above it is, not at the nominal eaves height:
     * a skillion canopy is higher on one side than on the other, so its columns must differ in height
     * and each of them must touch the roof exactly.
     */
    @Test
    void testRoofCanopyColumnsReachTheRoofUnderside() {
        //a T-shaped outline, skillion roof sloping towards north
        DataSet dataSet = new DataSet();
        LatLon center = new LatLon(55.75, 37.61);
        double[] xs = {0, 12, 12, 8, 8, 4, 4, 0};
        double[] ys = {0, 0, 4, 4, 8, 8, 4, 4};
        Way canopy = new Way();
        for (int i = 0; i < xs.length; i++) {
            Node node = new Node(FlatEarth.fromLocalCoords(xs[i] - 6, ys[i] - 4, center));
            dataSet.addPrimitive(node);
            canopy.addNode(node);
        }
        canopy.addNode(canopy.firstNode());
        canopy.put("building", "roof");
        canopy.put("min_height", "4");
        canopy.put("height", "8");
        canopy.put("roof:shape", "skillion");
        canopy.put("roof:height", "3");
        canopy.put("roof:direction", "0"); //the roof rises towards north
        dataSet.addPrimitive(canopy);

        Scene scene = new Scene();
        scene.applyUpdate(scene.calculateUpdate(dataSet));

        Mesh roof = null;
        for (var re : scene.renderableElements) {
            if (re.getMesh().getMinBounds().z > 1) {
                roof = re.getMesh();
            }
        }
        assertNotNull(roof, "The floating roof of the canopy is not rendered");

        int columns = 0;
        boolean followsRoofShape = false;
        double lowest = Double.MAX_VALUE;
        double highest = -Double.MAX_VALUE;
        for (var re : scene.renderableElements) {
            Mesh column = re.getMesh();
            if (column == roof || column.getMinBounds().z > 1) {
                continue;
            }
            columns++;
            double cx = (column.getMinBounds().x + column.getMaxBounds().x) / 2;
            double cy = (column.getMinBounds().y + column.getMaxBounds().y) / 2;
            double underside = roof.getBottommostVerticalRayIntersection(cx, cy);
            assertEquals(underside, column.getMaxBounds().z, 0.02,
                    "Column at (" + cx + "," + cy + ") does not reach the underside of the roof");
            //8 - 3 = 5 is the nominal eaves height of this roof
            if (Math.abs(column.getMaxBounds().z - 5.0) > 0.05) {
                followsRoofShape = true;
            }
            lowest = Math.min(lowest, column.getMaxBounds().z);
            highest = Math.max(highest, column.getMaxBounds().z);
        }
        assertEquals(8, columns, "A T-shaped outline has eight corners, so eight columns are expected");
        assertTrue(followsRoofShape, "Columns must follow the actual roof shape, not the nominal eaves height");
        //the skillion rises towards north by roof:height=3 over 8 meters of the outline
        assertTrue(highest - lowest > 2.0 && highest - lowest < 3.2,
                "Columns of a skillion canopy must differ in height, but they span only " + (highest - lowest) + " m");
    }

    @Test
    void testSideHippedNonConvex() throws Exception {
        // Arrange: Load the specific test case
        DataSet dataSet = loadDataSetFromOsmFile("side_hipped.osm");
        Scene scene = new Scene();

        // Act: Run the method being tested
        Scene.SceneUpdate update = scene.calculateUpdate(dataSet);
        scene.applyUpdate(update);

        // Assert: Verify the outcome
        assertEquals(1, scene.renderableElements.size());

        var re = scene.renderableElements.get(0);
        if (SAVE_TEST_RESULTS_TO_FILE) {
            saveMeshToObj(re.getMesh(), TEST_OUTPUT_DIR + "/SideHippedNonConvex/" + "testSideHippedNonConvex.obj");
        }

        RoofGeneratorTopologyTest.assertNoVertexDuplicates(re.getMesh(), "SideHippedNonConvex");
        RoofGeneratorTopologyTest.assertNoDegeneratedFaces(re.getMesh(), "SideHippedNonConvex");
        RoofGeneratorTopologyTest.AssertMeshTopology(re.getMesh(), re.getMesh().getMinBounds().z, re.getMesh().getMaxBounds().z, "SideHippedNonConvex");

    }

}