package ru.zkir.urbaneye3d;

import org.openstreetmap.josm.data.Bounds;
import org.openstreetmap.josm.data.coor.LatLon;
import org.openstreetmap.josm.data.osm.*;
import org.openstreetmap.josm.spi.preferences.Config;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.geom.prep.PreparedGeometry;
import org.locationtech.jts.geom.prep.PreparedGeometryFactory;
import ru.zkir.urbaneye3d.meshers.buildingpassage.BuildingPassage;
import ru.zkir.urbaneye3d.utils.*;
import ru.zkir.urbaneye3d.utils.Contour;
import ru.zkir.urbaneye3d.utils.Mesh;
import ru.zkir.urbaneye3d.utils.ObjImporter;
import ru.zkir.urbaneye3d.utils.Point2D;
import ru.zkir.urbaneye3d.assetconfig.AssetConfig;
import ru.zkir.urbaneye3d.assetconfig.AssetConfigLoader;
import ru.zkir.urbaneye3d.assetconfig.AssetRule;
import ru.zkir.urbaneye3d.assetconfig.GeneratorRegistry;
import ru.zkir.urbaneye3d.assetconfig.ProceduralGenerator;

import java.awt.Color;
import java.util.*;
import java.util.stream.Collectors;

import static ru.zkir.urbaneye3d.RenderableElement.isPrimitiveUnderground;
import static ru.zkir.urbaneye3d.UrbanEye3dPlugin.DEFAULT_JET_HEIGHT;
import static ru.zkir.urbaneye3d.UrbanEye3dPlugin.DEFAULT_JET_SPACING;
import static ru.zkir.urbaneye3d.UrbanEye3dPlugin.DEFAULT_SHRUB_HEIGHT;
import static ru.zkir.urbaneye3d.UrbanEye3dPlugin.DEFAULT_TREE_HEIGHT;
import static ru.zkir.urbaneye3d.utils.OsmDataWasher.getTagD;


public class Scene {
    /** The list of scene "elements" that should be rendered.
    * renderable element can be either a building or a building part. */
    final List<RenderableElement> renderableElements = new ArrayList<>();
    final List<RenderableWire> renderableWires = new ArrayList<>();

    private int objectCount = 0;
    private int faceCount = 0;
    public int getObjectCount() {
        return objectCount;
    }

    public int getFaceCount() {
        return faceCount;
    }
    private final Map<String, Mesh> modelCache = new HashMap<>();

    private static final Map<String, List<Point3D>> POWER_ATTACHMENTS = Map.of(
        "tower", List.of(
            new Point3D(-6.0, 0, 14.0), new Point3D(6.0, 0, 14.0),
            new Point3D(-4.5, 0, 20.0), new Point3D(4.5, 0, 20.0),
            new Point3D(0, 0, 25.0)
        ),
        "pole", List.of(
            new Point3D(-1, 0, 9), new Point3D(1, 0, 9)
        )
    );

    public static class SceneUpdate {
        final List<RenderableElement> renderableElements;
        final List<RenderableWire> renderableWires;

        public SceneUpdate(List<RenderableElement> renderableElements, List<RenderableWire> renderableWires) {
            this.renderableElements = renderableElements;
            this.renderableWires = renderableWires;
        }
    }

    public void updateSelection(Collection<PrimitiveId> selectedPrimitivesIds) {
        for (RenderableElement element : renderableElements) {
            element.isSelected = selectedPrimitivesIds.contains(element.primitiveId);
        }
    }
    
    private Mesh loadModel(String resourcePath) {
        if (modelCache.containsKey(resourcePath)) {
            return modelCache.get(resourcePath);
        }
        ObjImporter importer = new ObjImporter();
        Mesh mesh = importer.loadModel(resourcePath);
        modelCache.put(resourcePath, mesh);
        return mesh;
    }


    /** ground plane represents earth surface with projected satellite image.
     *  Currently, it's separated from other scene objects    */
    final GroundPlane groundPlane = new GroundPlane();

    public GroundPlane getGroundPlane() {
        return groundPlane;
    }

    public void applyUpdate(SceneUpdate update) {
        renderableElements.clear();
        renderableWires.clear();
        objectCount = 0;
        faceCount = 0;
        if (update != null) {
            renderableElements.addAll(update.renderableElements);
            renderableWires.addAll(update.renderableWires);
            objectCount = renderableElements.size() + renderableWires.size();
            for (RenderableElement element : renderableElements) {
                if (element.getMesh() != null && element.getMesh().faces != null) {
                    faceCount += element.getMesh().faces.size();
                }
            }
        }

    }

    public SceneUpdate calculateUpdate(DataSet dataSet) {
        List<RenderableElement> newElements = new ArrayList<>();
        List<RenderableWire> newWires = new ArrayList<>();
        if (dataSet == null){
            return new SceneUpdate(newElements, newWires);
        }

        // A map to cache the expensive-to-create Contour objects for each primitive.
        HashMap<OsmPrimitive, Contour> primitiveContours = new HashMap<>();

        //preliminary lists of outlines and parts. partParents maps a part to its outline
        HashSet<OsmPrimitive> buildings = new HashSet<>();
        HashSet<OsmPrimitive> buildingParts = new HashSet<>();
        HashMap<OsmPrimitive, OsmPrimitive> partParents = new HashMap<>();
        HashSet<OsmPrimitive> manmades = new HashSet<>();

        //We need to do very interesting thing.
        // we need to collect both buildings and building parts.
        //building parts are rendered all
        // buildings -- only if they do not contain building parts.

        for (OsmPrimitive primitive : dataSet.allPrimitives()) {
            if (primitive instanceof Node || !isPrimitiveComplete(primitive)) {
                continue;
            }

            if (primitive.hasKey("building:part") && ! primitive.get("building:part").equals("no") ) {
                buildingParts.add(primitive);
                // Create and cache the contour for the building part.
                primitiveContours.put(primitive, new Contour(primitive));
            }
        }

        for (OsmPrimitive primitive : dataSet.allPrimitives()) {
            if (primitive instanceof  Node || !isPrimitiveComplete(primitive)) {
                continue;
            }

            if (primitive.hasKey("building") && ! primitive.get("building").equals("no") && !(primitive.hasKey("building:part") && ! primitive.get("building:part").equals("no"))   ) {
                // Create and cache the contour for the building, if not already present.
                if (!primitiveContours.containsKey(primitive)) {
                    primitiveContours.put(primitive, new Contour(primitive));
                }

                buildings.add(primitive); //building which have parts are suppressed later.

            }else if(primitive.hasKey("man_made")){
                Contour manmadeContour = new Contour(primitive);
                primitiveContours.put(primitive, manmadeContour);
                if (findContainedPartsSpatially(primitive, manmadeContour, buildingParts, primitiveContours).isEmpty() ) {
                    // for man-mades logic is different a bit.
                    //man-made cannot be a parent and it is just suppressed, if there are parts inside (see gh #36)
                    manmades.add(primitive);
                }
            }
        }

        //Parent of a part is searched for: first by membership in a relation type=building,
        //then, if the part is not in any such relation (or several relations disagree about its outline),
        //by geometric containment. First match wins.
        //Only OWN parts suppress an outline, foreign overhanging parts must not.
        //Keep in sync with SpatialConsistencyChecks.startTest.
        for (OsmPrimitive part : buildingParts) {
            //check by relation type=building
            OsmPrimitive parent = findParentBuildingByRelation(part);
            if (!buildings.contains(parent)){
                parent = null;
            }
            if (parent != null) {
                partParents.put(part, parent);
                continue; // the only parent is found, spatial check is not necessary
            }

            //spatial check
            parent = findParentBuildingSpatially(part, buildings, primitiveContours);
            if (parent!=null){
                partParents.put(part, parent);
            }
        }

        ArrayList<OsmPrimitive> allCandidates = new ArrayList<>();
        allCandidates.addAll(buildings);
        allCandidates.addAll(buildingParts);

        /*
         * Ways that go through a building (tunnel=building_passage).
         * Each of them cuts a real opening in the building it crosses (see PassageCutter).
         */
        List<Way> passages = new ArrayList<>();
        for (Way way : dataSet.getWays()) {
            if (BuildingPassage.isPassage(way) && !way.isIncomplete()) {
                passages.add(way);
            }
        }

        //Index of the rendered buildings/parts, used to place point objects tagged with location=roof.
        //Note that buildings which are not rendered (because they have building parts) are not indexed as well.
        BuildingSpatialIndex buildingSpatialIndex = new BuildingSpatialIndex();

        for (OsmPrimitive primitive : allCandidates) {
            if (partParents.containsValue(primitive)){
                continue; //skip a building which became a parent of parts - its own parts replace its volume
            }

            OsmPrimitive parent = partParents.get(primitive);
            Contour mainContour = primitiveContours.get(primitive);
            LatLon primitiveOrigin = primitive.getBBox().getCenter();
            Map<String, String> parentTags=null;
            if (parent!=null){
                parentTags=parent.getInterestingTags();
            }

            //A building which is a canopy (building=roof, or building=yes + wall=no) and has no building parts
            //is not a solid volume: its parts (a roof plus corner columns) are generated automatically.
            //wall=yes forces walls, so such a building stays a solid volume.
            if (isRoofCanopy(primitive)) {
                for (RenderableElement element : createRoofCanopyParts(primitive, primitiveOrigin, mainContour, passages)) {
                    newElements.add(element);
                    buildingSpatialIndex.add(element);
                }
                continue;
            }

            if (primitive instanceof Relation && mainContour.outerRings.size() > 1 && mainContour.innerRings.isEmpty()) {
                // Split multipolygon with multiple outer rings and no inner rings
                for (List<Point2D> outerRing : mainContour.outerRings) {
                    //TODO: this is not exactly correct. primitiveOrigin should be adjusted also (like blender ORIGIN_TO_GEOMETRY)
                    Contour partContour = new Contour(outerRing, mainContour.mode);

                    var element = RenderableElement.createBuildingOrPart(primitive, primitiveOrigin, partContour, primitive.getInterestingTags(), parentTags, passages);
                    if (element != null) {
                        newElements.add(element);
                        element.isSelected = primitive.isSelected();
                        buildingSpatialIndex.add(element);
                    }
                }
            } else {
                // Single outer ring, or multiple outer rings with inner rings, or a Way
                var element = RenderableElement.createBuildingOrPart(primitive, primitiveOrigin, mainContour, primitive.getInterestingTags(), parentTags, passages);
                if (element != null) {
                    newElements.add(element);
                    element.isSelected = primitive.isSelected();
                    buildingSpatialIndex.add(element);
                }
            }
        }

        /*
        * Barriers
        */
        for (OsmPrimitive primitive : dataSet.allPrimitives()) {
            if (isBuildingOrPart(primitive)){
                continue;
            }
            if (primitive instanceof Way && primitive.hasKey("barrier")) {
                var element = RenderableElement.createBarrier(primitive);
                if (element != null){
                    newElements.add(element);
                }
            }
        }

        /*
         * Experimental feature: man_made.
         */
        for (OsmPrimitive primitive : manmades) {
            if (!isPrimitiveComplete(primitive)){
                continue;
            }

            Contour contour = primitiveContours.get(primitive);

            var element = RenderableElement.createManMade(primitive, contour);
            if (element != null){
                newElements.add(element);
            }

        }

        // Some elements like ad columns might have been already rendered by one of the other loops. Be careful to not double-add them. 
        var alreadyRenderedPrimitiveIds = new HashSet<>(newElements.stream().map(e -> e.primitiveId).collect(Collectors.toCollection(HashSet::new)));

        // Get asset config singleton or initialize it if we haven't
        AssetConfig assetConfig = AssetConfigLoader.getInstance().getConfig();

        // Pre-filter roads for automatic orientation (still needed for nearest road calculation)
        List<Way> roads = new ArrayList<>();
        for (Way way : dataSet.getWays()) {
            if (way.hasKey("highway") && !NON_ROAD_FOR_SNAPPING.contains(way.get("highway"))) {
                roads.add(way);
            }
        }

        // Cache for power node angles, as they are used both for towers and for wires
        Map<Node, Double> powerNodeAngles = new HashMap<>();

        /*
         * Trees, street furniture, and other objects (using AssetConfig).
         */
        for (OsmPrimitive node : dataSet.allPrimitives()) {
            if (node.isDeleted() || alreadyRenderedPrimitiveIds.contains(node.getPrimitiveId())) {
                continue;
            }

            if (partParents.containsValue(node)){
                //object is suppressed building outline.
                // it is modeled by it's part, we should not create anything else for it.
                continue;
            }

            if (isPrimitiveUnderground(node))  {
                continue;
            }

            // Tags which are used both for the asset rule matching and for the model generation.
            // They may differ from the tags of the original object: see the enrichment of trees
            // and the inference of min_height for objects standing on a roof below.
            Map<String, String> tagsEnriched = node.getInterestingTags();
            boolean tagsWereAdjusted = false;

            // Objects standing on a roof (location=roof) are placed on top of the building below them.
            // The Z-coord of the roof plane at that point is used exactly as if it was given by the min_height tag,
            // so that all height calculations (height - min_height) remain consistent.
            // An explicit min_height tag always wins.
            if (node.hasTag("location", "roof") && !node.hasKey("min_height")) {
                Double locationRoofHeight = buildingSpatialIndex.getRoofHeight(node.getBBox().getCenter());
                if (locationRoofHeight != null) {
                    tagsEnriched.put("min_height", String.valueOf(locationRoofHeight));
                    tagsWereAdjusted = true;
                }
            }

            // For trees, we want to enrich tags BEFORE querying the config so that specific leaf_type rules can match
            if (node.hasTag("natural", "tree")) {
                tagsEnriched = TreeSpeciesDatabase.getInstance().enrichTags(tagsEnriched, node.getBBox().getCenter(), new Random(node.getId()));
                tagsWereAdjusted = true;
            }

            OsmPrimitive nodeEnriched = node;
            if (tagsWereAdjusted) {
                if(node instanceof Node) {
                    nodeEnriched = new Node((Node) node);
                } else if (node instanceof Way){
                    nodeEnriched = new Way((Way) node);
                } else {
                    nodeEnriched = new Relation((Relation) node);
                }

                //Here we are treading on very slippery path.
                //  we need a clone of a node, with "additional" tags, to build/select the proper model,
                //  but we should not  upload inferred tags back to main osm database,
                //  The problem is that we do not know for sure, whether the cloned node preserve all important properties,
                //  like coords and ID (which we use as a random seed), and also parents, which are used for orientation!
                //  Test show they do, but will JOSM maintain it?
                nodeEnriched.setKeys(tagsEnriched);
            }

            // Find best matching rule
            AssetRule rule = assetConfig.findBestMatch(nodeEnriched);

            if (rule != null) {
                String display = rule.properties.get("display");
                if ("false".equals(display)) {
                    continue;
                }

                Mesh mesh = null;
                //How the mesh of this object is obtained: see RenderableElement.ElementSource
                var assetType = RenderableElement.ElementSource.PREMADE_MODEL;
                if (rule.properties.containsKey("procedure")) {
                    String procedure = rule.properties.get("procedure");

                    ProceduralGenerator generator = GeneratorRegistry.getInstance().get(procedure);
                    if (generator == null) {
                        UrbanEye3dPlugin.debugMsg("Procedure for '" + procedure + "' not found");
                        continue;
                    }
                    mesh = generator.generate(nodeEnriched, new SplittableRandom(node.getId()));
                    assetType = RenderableElement.ElementSource.PROCEDURAL_MODEL;

                } else if (rule.properties.containsKey("model")) {
                    boolean isColorable = "true".equals(rule.properties.get("colorable"));
                    String modelPath = rule.properties.get("model");
                    mesh = loadModel(modelPath);
                    if (mesh == null) {
                        UrbanEye3dPlugin.debugMsg("Unable to load model: " + modelPath);
                        continue;
                    }

                    //Let's paint the main color of the model according to the tags.
                    if (isColorable) {

                        Color main_colour = OsmDataWasher.getColorByColourAndMaterial(node);

                        if (main_colour != null) {
                            mesh = mesh.clone(); //TODO: do something better with clone.
                            mesh.materials.set(0, main_colour);
                        }
                    }

                } else if (rule.properties.containsKey("billboard")) {
                    String texturePath = rule.properties.get("billboard");
                    Map<String, String> tags = nodeEnriched.getInterestingTags();
                    //default height and width from rule. It is mostly used for determining aspect ratio.
                    double defaultHeight = rule.properties.containsKey("height") ? Double.parseDouble(rule.properties.get("height")) : 1.0;
                    double defaultWidth = rule.properties.containsKey("width") ? Double.parseDouble(rule.properties.get("width")) : 0.9*defaultHeight;

                    double defaultAspectRatio = defaultWidth/defaultHeight;

                    double min_height = getTagD("min_height", tags, 0);
                    double height = getTagD("height", tags, defaultHeight + min_height) - min_height;

                    double width = height * defaultAspectRatio;
                    width = getTagD("diameter_crown", tags, width);

                    //dirty hack: bypass height value, calculated during enrichment.
                    // if there was not height originally, we will recalculate it using just aspect ratio
                    // TODO: implement it more accurately.
                    if (!node.hasTag("height")){
                        height = width / defaultAspectRatio;
                    }

                    mesh = RenderableElement.createBillboard(texturePath, width, height);
                    assetType = RenderableElement.ElementSource.BILLBOARD;
                }

                Mesh instanceMesh = mesh;

                boolean isRotatable = "true".equals(rule.properties.get("rotatable"));
                boolean isSnapToRoads = "true".equals(rule.properties.get("snap_to_roads"));

                // Check if rotation is allowed or automatic orientation is requested
                Double direction = null;
                Double spanLimit = null;
                Double roadWidth = null;
                Double translationZ = OsmDataWasher.getTagD("min_height", nodeEnriched, 0);
                if (isRotatable) { //rotatable means that direction tag is defined for this object
                    if (node.hasKey("direction")) {
                        direction = OsmDataWasher.parseDirection(node.get("direction"));
                    }
                }

                //Special case for barrier=block
                //TODO: those cases are not so special.
                //   we just need to determine who is the proper parent
                //       (e.g. for node barriers parent could be both a linear barrier and a road.)
                //   and what is orientation: along/across

                if (node instanceof Node) {
                    if (direction == null && node.hasTag("barrier", "block")) {
                        direction = calculateOrientationByParent((Node) node, way -> way.hasKey("highway") && !NON_ROAD_FOR_ORIENTATION.contains(way.get("highway")), false);
                        if (direction == null) {
                            direction = calculateOrientationByParent((Node) node, way -> way.hasKey("highway"), false);
                        }
                    }

                    // Special case for power towers/poles orientation
                    if (direction == null && node.hasKey("power") && (node.hasTag("power", "tower") || node.hasTag("power", "pole"))) {
                        Double lineAngle = powerNodeAngles.computeIfAbsent((Node)node, n -> {
                            Double a = calculateOrientationByParent(n, way -> way.hasKey("power") && ("line".equals(way.get("power")) || "minor_line".equals(way.get("power"))), true);
                            return a != null ? a : 0.0;
                        });
                        direction = -lineAngle;
                    }
                    //Special case for railway buffer stop
                    if (direction == null && node.hasTag("railway", "buffer_stop")) {
                        Double a = calculateOrientationByParent((Node)node, way -> way.hasKey("railway"), true);
                        direction = -(a != null ? a : 0.0);
                    }

                    // Special case for node barriers: gate and lift gate
                    if (direction == null && "align_with_parent".equals(rule.properties.get("orientation"))) {
                        // First, try to align along the parent barrier (fence, wall, etc.)
                        direction = calculateOrientationByParent((Node)node, way -> way.hasKey("barrier") && !"yes".equals(way.get("area")), false);
                        if (direction != null) {
                            // Model is perpendicular to its local Y axis, so we add 90 to align along the barrier
                            direction = (direction + 90.0) % 360.0;
                            // A gate is a part of the barrier, so it must not stick out past the
                            // neighbouring nodes of that barrier way. Only its width is limited,
                            // the height of the model is kept as is.
                            spanLimit = maximumSpanAlongParentBarrier((Node) node);
                        } else {
                            // If no barrier found, fall back to road-based orientation (perpendicular to the road)
                            direction = calculateOrientationByParent((Node)node, way -> way.hasKey("highway") && !NON_ROAD_FOR_ORIENTATION.contains(way.get("highway")), false);
                            if (direction == null) {
                                direction = calculateOrientationByParent((Node)node, way -> way.hasKey("highway"), false);
                            }
                        }
                        // A gate spans a road, so a mapped road width is the width of the gate.
                        // It is asked even when the gate is aligned along a barrier, because the usual
                        // case is exactly a gate in a fence across a road.
                        roadWidth = OsmDataWasher.getParentRoadWidth((Node) node);
                    }

                    // Automatic orientation if direction is missing and snap_to_roads is enabled
                    if (direction == null && isSnapToRoads) {
                        direction = calculateDirectionToNearestRoad((Node)node, roads);
                        if (direction != null) {
                            if (node.hasTag("man_made", "street_cabinet")) {
                                direction += 90; //See strange definition of direction for street cabinet on the OSM-WIKI.
                            }
                        }
                    }
                }

                // Width of a point gate comes from the road it spans, otherwise it is the width of the
                // model. The barrier way only puts an upper limit on it: a gate must not reach further
                // than the neighbouring nodes of the way, but it is never stretched to them.
                // The model spans its local X axis, so it is resized along X only, keeping the height.
                double modelWidth = mesh.getMaxBounds().x - mesh.getMinBounds().x;
                if (modelWidth > 1e-6) {
                    double wantedWidth = roadWidth != null ? roadWidth : modelWidth;
                    if (spanLimit != null) {
                        wantedWidth = Math.min(wantedWidth, spanLimit);
                    }
                    if (Math.abs(modelWidth - wantedWidth) > 1e-6) {
                        if (instanceMesh == mesh) {
                            instanceMesh = mesh.clone();
                        }
                        instanceMesh.scale(wantedWidth / modelWidth, 1.0, 1.0);
                    }
                }

                if (direction != null && direction != 0.0) {
                    if (instanceMesh == mesh) {
                        instanceMesh = mesh.clone();
                    }
                    instanceMesh.rotate(-direction);
                } else {
                    direction = 0.0;
                }

                if ("true".equals(rule.properties.get("scalable"))) {
                    double model_height = mesh.getMaxBounds().z;
                    double object_height = OsmDataWasher.getTagD("height", node, model_height + translationZ) - translationZ;
                    if (object_height < 0) {
                        object_height = model_height;
                    }
                    double scale_factor = (object_height) / model_height;

                    if (scale_factor != 1.0) {
                        if (instanceMesh == mesh) {
                            instanceMesh = mesh.clone();
                        }
                        instanceMesh.scale(scale_factor);
                    }
                }

                RenderableElement element = null;
                element = RenderableElement.createFromModel(node, node.getBBox().getCenter(), instanceMesh, direction, translationZ, assetType);


                if (element != null) {
                    newElements.add(element);
                }
            }
        }

        /*
         * Power Lines (Wires)
         */
        for (Way way : dataSet.getWays()) {
            if (way.isDeleted() || !way.hasKey("power")) continue;
            String power = way.get("power");
            if (!"line".equals(power) && !"minor_line".equals(power)) continue;

            float lineWidth = "line".equals(power) ? 1.5f : 1.0f;
            double sag = "line".equals(power) ? 2.5 : 1.0;

            List<Node> wayNodes = way.getNodes();
            for (int i = 0; i < wayNodes.size() - 1; i++) {
                Node n1 = wayNodes.get(i);
                Node n2 = wayNodes.get(i + 1);

                double angle1 = powerNodeAngles.computeIfAbsent(n1, n -> {
                    Double a = calculateOrientationByParent(n, w -> w.hasKey("power") && ("line".equals(w.get("power")) || "minor_line".equals(w.get("power"))), true);
                    return a != null ? a : 0.0;
                });
                double angle2 = powerNodeAngles.computeIfAbsent(n2, n -> {
                    Double a = calculateOrientationByParent(n, w -> w.hasKey("power") && ("line".equals(w.get("power")) || "minor_line".equals(w.get("power"))), true);
                    return a != null ? a : 0.0;
                });

                List<Point3D> offsets1 = getAttachmentOffsets(n1);
                List<Point3D> offsets2 = getAttachmentOffsets(n2);

                LatLon origin = n1.getCoor();
                // Base points in local coords
                Point3D base1 = new Point3D(0, 0, 0);
                double cosLat = Math.cos(Math.toRadians(origin.lat()));
                Point3D base2 = new Point3D(
                        (n2.lon() - origin.lon()) * cosLat * FlatEarth.GRAD_LENGTH_M,
                        (n2.lat() - origin.lat()) * FlatEarth.GRAD_LENGTH_M,
                        0
                );

                // Segment vector and its right-hand normal in 2D (XY plane)
                Point2D segV = new Point2D(base2.x - base1.x, base2.y - base1.y);
                Point2D segRight = new Point2D(segV.y, -segV.x);

                int wireCount = Math.min(offsets1.size(), offsets2.size());
                // We process wires in pairs (except for the top single wire of a tower)
                // to prevent crossing within each traverse level.
                for (int j = 0; j < wireCount; ) {
                    // Check if it's a pair (like indices 0,1 or 2,3) or a single wire (like index 4)
                    int batchSize = (j + 1 < wireCount && Math.abs(offsets1.get(j).z - offsets1.get(j+1).z) < 0.1) ? 2 : 1;

                    if (batchSize == 2) {
                        // It's a pair on one traverse. Match them to prevent twisting.
                        Point3D p1a = offsets1.get(j).rotateZ(angle1);
                        Point3D p1b = offsets1.get(j+1).rotateZ(angle1);
                        Point3D p2a = base2.add(offsets2.get(j).rotateZ(angle2));
                        Point3D p2b = base2.add(offsets2.get(j+1).rotateZ(angle2));

                        // Decide which is "right" at n1 and n2 based on projection onto segRight
                        boolean p1aIsRight = (p1a.x * segRight.x + p1a.y * segRight.y) > (p1b.x * segRight.x + p1b.y * segRight.y);
                        boolean p2aIsRight = (p2a.x * segRight.x + p2a.y * segRight.y) > (p2b.x * segRight.x + p2b.y * segRight.y);

                        // Connect right to right, left to left
                        Point3D startR = p1aIsRight ? p1a : p1b;
                        Point3D startL = p1aIsRight ? p1b : p1a;
                        Point3D endR = p2aIsRight ? p2a : p2b;
                        Point3D endL = p2aIsRight ? p2b : p2a;

                        newWires.add(new RenderableWire(way, origin, PowerLineMath.generateSaggingWire(startR, endR, sag, 10), lineWidth));
                        newWires.add(new RenderableWire(way, origin, PowerLineMath.generateSaggingWire(startL, endL, sag, 10), lineWidth));
                        j += 2;
                    } else {
                        // Single wire (e.g. lightning protector)
                        Point3D p1 = base1.add(offsets1.get(j).rotateZ(angle1));
                        Point3D p2 = base2.add(offsets2.get(j).rotateZ(angle2));
                        newWires.add(new RenderableWire(way, origin, PowerLineMath.generateSaggingWire(p1, p2, sag, 10), lineWidth));
                        j++;
                    }
                }
            }
        }

        /*
         * Forests, scrub and other polygons filled with point objects
         */
        int forestDensitySetting = Config.getPref().getInt("urbaneye3d.forest-density", 50);
        if (forestDensitySetting > 0) {
            double densityRatio = forestDensitySetting / 100.0;

            for (OsmPrimitive primitive : dataSet.allPrimitives()) {
                if (primitive instanceof Node || !isPrimitiveComplete(primitive)) {
                    continue;
                }
                String nodeKey = null;
                String nodeValue = null;
                Double minDist = null;
                Double baseHeight = null;
                double heightVariance = 0.5; // 0.5 gives 0.75..1.25 of the nominal height

                if (primitive.hasTag("natural", "wood") || primitive.hasTag("landuse", "forest")) {
                    nodeKey =   "natural";
                    nodeValue = "tree";
                    // Trees and bushes differ in size by a factor of six, so the spacing between the
                    // generated objects must depend on the object size, not on a single tree constant.
                    // We scale R inversely with the square root of density to maintain uniform coverage.
                    minDist =   (DEFAULT_TREE_HEIGHT / 3.0) / Math.sqrt(densityRatio);
                    baseHeight = DEFAULT_TREE_HEIGHT;
                } else if  (primitive.hasTag("natural", "scrub")) {
                    nodeKey =   "natural";
                    nodeValue = "shrub";
                    // bushes are packed at about their own width.
                    minDist =   DEFAULT_SHRUB_HEIGHT / Math.sqrt(densityRatio);
                    baseHeight = DEFAULT_SHRUB_HEIGHT;
                } else if (primitive.hasTag("amenity", "fountain") && primitive.hasTag("fountain", "splash_pad")) {
                    nodeKey =   "fountain";
                    nodeValue = "jet_water";
                    // A splash pad is designed as a grid of jets, so their distance is the design
                    // distance and the "forest density" preference must not thin them out.
                    // The jets are identical by design too: no height variance.
                    minDist =   DEFAULT_JET_SPACING;
                    baseHeight = DEFAULT_JET_HEIGHT;
                    heightVariance = 0;
                }
                if  (nodeKey != null) {

                    Contour forestContour = new Contour(primitive);
                    LatLon center = primitive.getBBox().getCenter();
                    forestContour.toLocalCoords(center);
                    Geometry forestGeom = forestContour.toJTSGeometry();

                    if (forestGeom == null || !forestGeom.isValid()) {
                        continue;
                    }
                    if (!(forestGeom instanceof Polygon) && !(forestGeom instanceof MultiPolygon)) {
                        //if for some reason contour is neither polygon or multipolygon, we can do nothing
                        continue;
                    }

                    Random random = new Random(primitive.getId());
                    for (int i = 0; i < forestGeom.getNumGeometries(); i++) {
                        Polygon forestPolygon = (Polygon) forestGeom.getGeometryN(i);

                        PreparedGeometry preparedPolygon = PreparedGeometryFactory.prepare(forestPolygon);
                        Envelope envelope = forestPolygon.getEnvelopeInternal();

                        List<Point2D> treePoints = PoissonDiskSampler.generatePoints(envelope, minDist, preparedPolygon, random);

                        for (Point2D p : treePoints) {
                            // 1. First of all our virtual nodes for trees should be initialized.
                            //    Some tags should be cleared (like landuse=forest itself), some could be inherited.
                            //    Also new key value pair should be assigned, to indicate transition from forest to a tree
                            // 2. The rest should be the same as in normal process for primitive processing
                            //    e.g `natural=tree` gets its normal model
                            //    TODO: use the same code as in the cycle above

                            LatLon treeOrigin = FlatEarth.fromLocalCoords(p.x, p.y, center);

                            // Randomize height slightly. (probably could be a parameter)
                            // heightVariance = 0.5 keeps the previous 0.75..1.25 spread, 0 gives the nominal height.
                            double objectHeight = baseHeight * (1 - heightVariance / 2 + random.nextDouble() * heightVariance);

                            // Synthetic tags for the individual tree or bush
                            Map<String, String> treeTags = new HashMap<>(primitive.getInterestingTags());
                            treeTags.remove("landuse");
                            treeTags.remove("natural");
                            //  new tags, defining the point object are inserted
                            treeTags.put(nodeKey, nodeValue);

                            // Handle mixed forest
                            if ("mixed".equals(treeTags.get("leaf_type"))) {
                                if (random.nextBoolean()) {
                                    treeTags.put("leaf_type", "broadleaved");
                                } else {
                                    treeTags.put("leaf_type", "needleleaved");
                                }
                                //treeTags.remove("leaf_type");
                            }
                            Node dummyNode = new Node();
                            if ("tree".equals(treeTags.get("natural"))) {
                                // this tag enrichment is done for trees only, in the same way as in the normal process for real nodes.
                                treeTags = TreeSpeciesDatabase.getInstance().enrichTags(treeTags, center, new Random(dummyNode.getId()));
                            }

                            treeTags.put("height", String.valueOf(objectHeight));

                            // Query AssetConfig to determine the correct texture based on enriched tags
                            dummyNode.setKeys(treeTags);
                            AssetRule treeRule = assetConfig.findBestMatch(dummyNode);
                            String texturePath;
                            if (treeRule != null && treeRule.properties.containsKey("billboard")) {
                                texturePath = treeRule.properties.get("billboard");
                            }else {
                                UrbanEye3dPlugin.debugMsg("Unable to find proper tree model for forest " + primitive.getPrimitiveId() );
                                continue;// we cannot generate tree without texture.
                            }
                            double defaultHeight = treeRule.properties.containsKey("height") ? Double.parseDouble(treeRule.properties.get("height")) : 1.0;
                            double defaultWidth = treeRule.properties.containsKey("width") ? Double.parseDouble(treeRule.properties.get("width")) : 0.9*defaultHeight;

                            double aspectRatio = defaultWidth/defaultHeight;

                            double width = objectHeight * aspectRatio;
                            var mesh =  RenderableElement.createBillboard(texturePath, width, objectHeight);
                            RenderableElement element = RenderableElement.createFromModel(primitive, treeOrigin, mesh, 0 ,0, RenderableElement.ElementSource.BILLBOARD);
                            if (element != null) {
                                newElements.add(element);
                            }
                        }
                    }
                }
            }
        }
		
        return new SceneUpdate(newElements, newWires);
    }

    /**
     * Find the parent building for part via relation type = building.
     * A part cannot have more than one parent building, so if several type=building relations declare
     * different outlines for it (see tests/st_nicholas_tower.osm), the relations are not trusted at all:
     * null is returned and the caller performs the geometric check.
     */
    private OsmPrimitive findParentBuildingByRelation(OsmPrimitive part) {
        OsmPrimitive outline = null;
        for (OsmPrimitive referrer : part.getReferrers()) {
            if (!(referrer instanceof Relation)) {
                continue;
            }
            Relation relation = (Relation) referrer;
            if (!"building".equals(relation.get("type"))) {
                continue;
            }

            for (RelationMember member : relation.getMembers()) {
                if ("outline".equals(member.getRole())) {
                    OsmPrimitive candidate = member.getMember();
                    if (candidate == null || part.equals(candidate)) { //it seems that part cannot be its own parent
                        continue;
                    }
                    if (outline != null && !outline.equals(candidate)) { //two different outlines claim this part
                        //this part is a member of several building relations, falling back to geometric check
                        return null;
                    }
                    outline = candidate;
                }
            }
        }
        return outline;
    }

    /** Find the parent building spatially */
    private OsmPrimitive findParentBuildingSpatially(OsmPrimitive part, Collection<OsmPrimitive> buildings, HashMap<OsmPrimitive, Contour> primitiveContours) {
        for (OsmPrimitive building : buildings) {
            Contour buildingContour = primitiveContours.get(building);
            if (building.getBBox().bounds(part.getBBox())) {
                Contour partContour = primitiveContours.get(part);
                if (buildingContour.contains(partContour)) {
                    return building;
                }
            }
        }
        return null;
    }

    /** Spatial check for parts of the building */
    private List<OsmPrimitive> findContainedPartsSpatially(OsmPrimitive primitive, Contour buildingContour, Collection<OsmPrimitive> buildingParts, Map<OsmPrimitive, Contour> primitiveContours) {
        List<OsmPrimitive> containedParts = new ArrayList<>();
        for (OsmPrimitive part: buildingParts ){
            // First, a quick BBox check. It is much cheaper and will filter out most of the candidates.
            if (primitive.getBBox().bounds(part.getBBox())) {
                // If BBoxes intersect, then perform a more expensive contour check.
                Contour partContour = primitiveContours.get(part);
                // spatial check requires original contour, before simplification.
                if (buildingContour.contains(partContour)) {
                    //there is a building part for this building. goodbye!
                    containedParts.add(part);
                }
            }
        }
        return containedParts;
    }

    /** Cross-section of an automatically generated column of a canopy, meters */
    private static final double ROOF_CANOPY_COLUMN_SIZE = 0.4;

    /**
     * A building is a canopy (a roof on columns, not a solid volume) if it is tagged building=roof
     * or building=carport, or building=yes together with wall=no.
     * An explicit wall=yes always wins and keeps the building solid.
     */
    private static boolean isRoofCanopy(OsmPrimitive primitive) {
        if (primitive.hasTag("wall", "yes")) {
            return false; //an explicit wall=yes keeps the building a solid volume
        }
        return primitive.hasTag("building", "roof") || primitive.hasTag("building", "carport") ||
                (primitive.hasTag("building", "yes") && primitive.hasTag("wall", "no"));
    }

    /**
     * Generates the building parts of a canopy: its outline is replaced by one
     * building:part=roof with the tags of the building, plus rectangular columns at the corners of its outline.
     * Columns rise up to the underside of the roof, so the roof shape of the building is respected.
     */
    private List<RenderableElement> createRoofCanopyParts(OsmPrimitive primitive, LatLon origin, Contour contour, List<Way> passages) {
        Map<String, String> tags = primitive.getInterestingTags();

        Map<String, String> roofTags = new HashMap<>(tags);
        roofTags.remove("building");
        roofTags.put("building:part", "roof");
        //a carport is a storey under a roof, so without explicit height tags it is one level high
        if (primitive.hasTag("building", "carport")) {
            roofTags.putIfAbsent("building:levels", "1");
        }

        //the recipe of the roof gives us the height its underside rests at
        BuildingRecipe roof = RenderableElement.createBuildingOrPartRecipe(primitive, origin, contour, roofTags, null);
        if (roof == null) {
            return Collections.emptyList();
        }

        List<RenderableElement> result = new ArrayList<>();
        RenderableElement roofElement = RenderableElement.createBuildingOrPart(primitive, origin, contour, roofTags, null, passages);
        if (roofElement != null) {
            result.add(roofElement);
        }

        Map<String, String> columnTags = new HashMap<>(tags);
        columnTags.remove("building");
        columnTags.remove("wall"); //columns are solid, wall=no belongs to the roof, not to them
        columnTags.remove("min_height");
        columnTags.remove("building:min_level");
        columnTags.remove("roof:shape");
        columnTags.remove("roof:height");
        columnTags.remove("roof:levels");
        columnTags.put("building:part", "column");

        Mesh roofMesh = roofElement != null ? roofElement.getMesh() : null;

        for (Contour columnContour : cornerColumnContours(contour.outerRings, ROOF_CANOPY_COLUMN_SIZE)) {
            //the column must reach the actual underside of the roof above it, which is not
            //the same as wallHeight for a roof of a complex shape (like in location=roof handling)
            double height = roof.wallHeight;
            if (roofMesh != null) {
                double cx = 0;
                double cy = 0;
                for (Point2D p : columnContour.outerRings.get(0)) {
                    cx += p.x;
                    cy += p.y;
                }
                int n = columnContour.outerRings.get(0).size();
                double underside = roofMesh.getBottommostVerticalRayIntersection(cx / n, cy / n);
                if (!Double.isNaN(underside) && underside > 0) {
                    height = underside;
                }
            }
            columnTags.put("height", String.valueOf(height));
            RenderableElement column = RenderableElement.createBuildingOrPart(primitive, origin, columnContour, columnTags, null);
            if (column != null) {
                result.add(column);
            }
        }
        return result;
    }

    /**
     * Contours of columns standing at the corners of the outline: a small square is put at every
     * corner vertex of each outer ring, directed along the bisector of the corner and growing INSIDE
     * the outline, so the column really supports the roof above that corner.
     * Nearly straight vertices (a node in the middle of a wall) get no column.
     */
    private static List<Contour> cornerColumnContours(List<List<Point2D>> outerRings, double size) {
        List<Contour> result = new ArrayList<>();
        GeometryFactory factory = new GeometryFactory();
        for (List<Point2D> ring : outerRings) {
            Geometry outline = new Contour(ring, "XY").toJTSGeometry();
            int n = ring.size();
            if (n > 1 && ring.get(0).distance(ring.get(n - 1)) < 1e-6) {
                n--; //a closed way repeats its first node at the end
            }
            for (int i = 0; i < n; i++) {
                Point2D prev = ring.get((i - 1 + n) % n);
                Point2D corner = ring.get(i);
                Point2D next = ring.get((i + 1) % n);
                Point2D in = corner.subtract(prev);
                Point2D out = next.subtract(corner);
                if (in.length() < 1e-6 || out.length() < 1e-6) {
                    continue;
                }
                in = in.normalized();
                out = out.normalized();
                double turn = Math.atan2(in.cross(out), in.dot(out));
                if (Math.abs(turn) < Math.toRadians(20)) {
                    continue; //not a corner, just a node on a straight wall
                }
                //bisector of the corner; the inset shifts the column into the outline (a reflex corner grows the other way)
                Point2D bisector = new Point2D(out.x - in.x, out.y - in.y).normalized();
                double inset = size / Math.sqrt(2) + 0.01;
                if (outline != null && !insideOutline(outline, factory, corner.x + inset * bisector.x, corner.y + inset * bisector.y)) {
                    bisector = bisector.mult(-1);
                    if (!insideOutline(outline, factory, corner.x + inset * bisector.x, corner.y + inset * bisector.y)) {
                        continue; //nowhere to put a column at this corner without sticking out
                    }
                }
                //axes of the square, at 45 degrees to the bisector: for a right corner they are parallel to the walls
                double ux = Math.cos(Math.PI / 4) * bisector.x + Math.sin(Math.PI / 4) * bisector.y;
                double uy = -Math.sin(Math.PI / 4) * bisector.x + Math.cos(Math.PI / 4) * bisector.y;
                double vx = Math.cos(Math.PI / 4) * bisector.x - Math.sin(Math.PI / 4) * bisector.y;
                double vy = Math.sin(Math.PI / 4) * bisector.x + Math.cos(Math.PI / 4) * bisector.y;
                double cx = corner.x + inset * bisector.x;
                double cy = corner.y + inset * bisector.y;
                double half = size / 2;
                List<Point2D> square = new ArrayList<>();
                for (double[] offset : new double[][]{{-half, -half}, {half, -half}, {half, half}, {-half, half}}) {
                    square.add(new Point2D(cx + offset[0] * ux + offset[1] * vx, cy + offset[0] * uy + offset[1] * vy));
                }
                result.add(new Contour(square, "XY"));
            }
        }
        return result;
    }

    /** A column fits into the outline only if it is fully covered by it */
    private static boolean insideOutline(Geometry outline, GeometryFactory factory, double x, double y) {
        return outline.covers(factory.createPoint(new Coordinate(x, y)));
    }

    /**
     * primitive can be considered building or building part in case it has appropriate tags
     * or is a member of a Building relation
     * This actually means that man_made=something can be a parent for parts even without building tag,
     * if it has the *outline* role.
     */
    private boolean isBuildingOrPart(OsmPrimitive primitive){
        return ( (primitive.hasKey("building") && !primitive.get("building").equals("no")) ||
                 (primitive.hasKey("building:part") && !primitive.get("building:part").equals("no")) ||
                  isBuildingRelationMember(primitive));
    }

    private boolean isBuildingRelationMember(OsmPrimitive primitive) {
        boolean member_of_building_relation = false;
        for (var r: primitive.getReferrers()) {
            if( "building".equals(r.get("type"))){
                member_of_building_relation =true;
            }
        }
        return member_of_building_relation;
    }


    private boolean isPrimitiveComplete(OsmPrimitive primitive) {
        if(primitive.isDeleted()){
            //sometimes a deleted relation appears in the list of active objects
            //see github issue #37
            return false;
        }
        boolean isComplete=true;
        if (primitive instanceof Relation){
            Relation rel = (Relation)primitive;
            if (!rel.getIncompleteMembers().isEmpty()) {
                isComplete=false;
            }
        }else if (primitive instanceof Way){
            Way way = (Way) primitive;
            if(!way.isClosed()){
                isComplete=false;
            }

        }

        return isComplete;
    }

    /**
     *  Returns the bounds of visible area based on active GROUND TILES.
     *  It is assumed that ground tiles have been created and activated already based on camera position and other settings
     */
    public Bounds getVisibleArea() {
        var tiles=this.groundPlane.getActiveTiles();
        Bounds bounds = null;
        for (var tile:tiles){
            if (bounds==null){
                bounds = new Bounds(tile.bounds);
            }else {
                bounds.extend(tile.bounds);
            }
        }
        return bounds;
    }

    private List<Point2D> getNeighbors(Node node, java.util.function.Predicate<Way> wayFilter) {
        List<Way> parentWays = node.getParentWays();
        List<Point2D> neighbors = new ArrayList<>();
        LatLon nodeCoor = node.getCoor();

        for (Way way : parentWays) {
            if (wayFilter.test(way)) {
                List<Node> wayNodes = way.getNodes();
                for (int i = 0; i < wayNodes.size(); i++) {
                    if (wayNodes.get(i).equals(node)) {
                        if (i > 0) neighbors.add(FlatEarth.getLocalCoords(wayNodes.get(i-1).lat(), wayNodes.get(i-1).lon(), nodeCoor));
                        if (i < wayNodes.size() - 1) neighbors.add(FlatEarth.getLocalCoords(wayNodes.get(i+1).lat(), wayNodes.get(i+1).lon(), nodeCoor));
                    }
                }
            }
        }
        return neighbors;
    }

    /**
     * Largest width a point barrier (gate) may occupy along the parent barrier way without
     * sticking out past the neighbouring nodes of that way.
     * Only barrier ways are considered, roads are ignored on purpose: a gate is a part of a
     * fence/wall, and it is the fence that must not be cut into pieces by an oversized gate.
     * Returns null when the node has no barrier way parent.
     */
    private Double maximumSpanAlongParentBarrier(Node node) {
        LatLon nodeCoor = node.getCoor();
        double nearestNeighborDistance = Double.POSITIVE_INFINITY;

        for (Way way : node.getParentWays()) {
            if (!way.hasKey("barrier") || "yes".equals(way.get("area"))) {
                continue;
            }
            List<Node> wayNodes = way.getNodes();
            for (int i = 0; i < wayNodes.size(); i++) {
                if (!wayNodes.get(i).equals(node)) {
                    continue;
                }
                if (i > 0) {
                    Point2D prev = FlatEarth.getLocalCoords(wayNodes.get(i - 1).lat(), wayNodes.get(i - 1).lon(), nodeCoor);
                    nearestNeighborDistance = Math.min(nearestNeighborDistance, prev.length());
                }
                if (i < wayNodes.size() - 1) {
                    Point2D next = FlatEarth.getLocalCoords(wayNodes.get(i + 1).lat(), wayNodes.get(i + 1).lon(), nodeCoor);
                    nearestNeighborDistance = Math.min(nearestNeighborDistance, next.length());
                }
            }
        }

        if (Double.isInfinite(nearestNeighborDistance)) {
            return null;
        }
        // The gate is centered on the node, so it may reach half of its width to each side.
        return 2.0 * nearestNeighborDistance;
    }

    private static final List<String> NON_ROAD_FOR_ORIENTATION = Arrays.asList(
        "footway", "cycleway", "path", "pedestrian", "steps", "corridor", "bridleway", "track", "platform", "sidewalk"
    );

    private static final List<String> NON_ROAD_FOR_SNAPPING = Arrays.asList(
        "footway", "cycleway", "path", "pedestrian", "steps", "corridor", "bridleway", "track", "service", "platform", "sidewalk"
    );

    private Point2D getDirectionVector(List<Point2D> neighbors) {
        if (neighbors.isEmpty()) return null;
        if (neighbors.size() >= 2) {
            Point2D v1 = neighbors.get(0).normalized();
            Point2D v2 = neighbors.get(1).normalized();
            Point2D direction = new Point2D(v2.x - v1.x, v2.y - v1.y);
            return (direction.length() < 1e-6) ? v2 : direction;
        } else {
            Point2D v1 = neighbors.get(0).normalized();
            return new Point2D(-v1.x, -v1.y);
        }
    }

    private Double calculateOrientationByParent(Node node, java.util.function.Predicate<Way> wayFilter, boolean isPower) {
        List<Point2D> neighbors = getNeighbors(node, wayFilter);
        if (neighbors.isEmpty()) return null;

        Point2D direction = getDirectionVector(neighbors);
        double angle = Math.toDegrees(Math.atan2(direction.y, direction.x));

        if (isPower) {
            double rotationOffset = 90.0;
            if (neighbors.size() >= 2) {
                Point2D v1 = neighbors.get(0).normalized();
                Point2D v2 = neighbors.get(1).normalized();
                if (v1.x * v2.x + v1.y * v2.y > 0) {
                    rotationOffset = 0.0; // Snap logic for power lines
                }
            }
            return angle + rotationOffset;
        } else {
            double azimuth = 90.0 - angle;
            return azimuth < 0 ? azimuth + 360.0 : azimuth;
        }
    }

    private Double calculateDirectionToNearestRoad(Node node, List<Way> roads) {
        if (roads.isEmpty()) return null; 

        LatLon nodeCoor = node.getCoor();
        double minDistSq = Double.POSITIVE_INFINITY;
        Point2D closestPoint = null;

        for (Way road : roads) {
            List<Node> roadNodes = road.getNodes();
            for (int i = 0; i < roadNodes.size() - 1; i++) {
                Node n1 = roadNodes.get(i);
                Node n2 = roadNodes.get(i + 1);

                // Fast distance check (within ~100m)
                if (Math.abs(n1.lat() - nodeCoor.lat()) > 0.001 && Math.abs(n2.lat() - nodeCoor.lat()) > 0.001) continue;
                if (Math.abs(n1.lon() - nodeCoor.lon()) > 0.001 && Math.abs(n2.lon() - nodeCoor.lon()) > 0.001) continue;

                Point2D p1 = FlatEarth.getLocalCoords(n1.lat(), n1.lon(), nodeCoor);
                Point2D p2 = FlatEarth.getLocalCoords(n2.lat(), n2.lon(), nodeCoor);

                // Find closest point on segment to origin (0,0)
                double dx = p2.x - p1.x;
                double dy = p2.y - p1.y;
                double lenSq = dx * dx + dy * dy;
                if (lenSq < 1e-9) continue;

                double t = ((-p1.x) * dx + (-p1.y) * dy) / lenSq;
                t = Math.max(0, Math.min(1, t));

                double cpX = p1.x + t * dx;
                double cpY = p1.y + t * dy;

                double distSq = cpX * cpX + cpY * cpY;
                if (distSq < minDistSq) {
                    minDistSq = distSq;
                    closestPoint = new Point2D(cpX, cpY);
                }
            }
        }

        if (closestPoint != null && minDistSq < 2500) { // Limit to 50m
            // Azimuth: 0 is North (Y+), 90 is East (X+)
            double azimuth = Math.toDegrees(Math.atan2(closestPoint.x, closestPoint.y));
            if (azimuth < 0) azimuth += 360.0;
            return azimuth;
        }

        return null;
    }

    private List<Point3D> getAttachmentOffsets(Node node) {
        if (node.hasTag("power", "tower")) {
            return POWER_ATTACHMENTS.get("tower");
        }
        if (node.hasTag("power", "pole")) {
            return POWER_ATTACHMENTS.get("pole");
        }
        // Default for unknown nodes on the line
        return List.of(new Point3D(0, 0, 10));
    }

}