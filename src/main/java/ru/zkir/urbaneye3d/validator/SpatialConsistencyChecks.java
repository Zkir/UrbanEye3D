package ru.zkir.urbaneye3d.validator;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.operation.union.UnaryUnionOp;
import org.openstreetmap.josm.data.coor.LatLon;
import org.openstreetmap.josm.data.osm.*;
import org.openstreetmap.josm.data.validation.Severity;
import org.openstreetmap.josm.data.validation.Test;
import org.openstreetmap.josm.data.validation.TestError;
import org.openstreetmap.josm.gui.progress.ProgressMonitor;
import org.openstreetmap.josm.io.OsmWriter;
import org.openstreetmap.josm.io.OsmWriterFactory;
import ru.zkir.urbaneye3d.UrbanEye3dPlugin;
import ru.zkir.urbaneye3d.utils.Contour;
import ru.zkir.urbaneye3d.utils.FlatEarth;
import ru.zkir.urbaneye3d.utils.OsmDataWasher;


import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.openstreetmap.josm.tools.I18n.tr;
import static ru.zkir.urbaneye3d.UrbanEye3dPlugin.DEFAULT_LEVEL_HEIGHT;
import static ru.zkir.urbaneye3d.utils.Contour.hasCompleteContour;

/**
 *  This class contains checks for building and building part spatial validity.
 *  It is used together with josm validator system.
 */
public class SpatialConsistencyChecks extends Test {

    public static final int BUILDING_NOT_COVERED_BY_PARTS = 1001;
    public static final int ORPHANED_BUILDING_PART = 1002;
    public static final int BUILDING_HEIGHT_MISMATCH = 1003;
    private HashMap<OsmPrimitive, OsmPrimitive> partParents;

    public SpatialConsistencyChecks() {
        super(tr("[UrbanEye3D] Building and building parts spatial consistency check"), tr("Building outline should be fully covered by parts. Parts should not be orphans. Note this test may show false positives on incomplete data"));
    }

    /**
     * This method is invoked by JOSM (surprise!) before test starts, and we have a chance to perform some global
     * calculations, considering all the primitives in the current layer.
     * Since we are going to do geometric containment checks, we need to determine parent buildings and child parts
     */
    @Override
    public void startTest(ProgressMonitor monitor) {
        super.startTest(monitor);
        DataSet ds = OsmDataManager.getInstance().getActiveDataSet();
        if (ds == null) return;
        partParents = new HashMap<>();
        HashMap<OsmPrimitive, Contour> primitiveContours = new HashMap<>();
        ArrayList<OsmPrimitive> buildingParts = new ArrayList<>();
        ArrayList<OsmPrimitive> buildings = new ArrayList<>();

        for (OsmPrimitive primitive : ds.allPrimitives()) {
            if (primitive instanceof Node) {
                continue;
            }

            if (primitive.isUsable()) {
                if (primitive.hasKey("building:part") && !primitive.get("building:part").equals("no")) {
                    buildingParts.add(primitive);
                    primitiveContours.put(primitive, new Contour(primitive));
                } else if (primitive.hasKey("building") && !primitive.get("building").equals("no")) {
                    buildings.add(primitive);
                    primitiveContours.put(primitive, new Contour(primitive));
                }else if (primitive.hasKey("man_made") && hasOutlineRole(primitive)) {
                    //we cannot accept any object as parent, because there is a bad practice of adding just unclosed was as building relation members
                    buildings.add(primitive);
                    primitiveContours.put(primitive, new Contour(primitive));
                }
            }
        }

        //Parenthood is searched per part, the same two checks as in Scene.calculateUpdate, same order:
        //relation type=building first, geometric check when the part is not in any such relation
        //or when several type=building relations disagree about its outline.
        //NB: man_made with the "outline" role is a parent here, unlike in the scene.

        for (OsmPrimitive part : buildingParts) {
            //relation type building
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

    }

    /**
     * Find the parent building for part via relation type = building.
     * Same rule as in Scene.findParentBuildingByRelation: if several relations declare different
     * outlines for one part, the relations are not trusted and the geometric check decides.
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
    private OsmPrimitive findParentBuildingSpatially(OsmPrimitive part, ArrayList<OsmPrimitive> buildings, HashMap<OsmPrimitive, Contour> primitiveContours) {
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

    @Override
    public void endTest() {
        super.endTest();
        partParents = null;
    }

    /** Calculation of building height or part height.
     * It's a simplified version in comparison with what we have is RenderableElement.createBuildingOrPartRecipe()
     * We do not use any default height, because for the purposes of validator it is not needed. */
    private double getPrimitiveHeight(OsmPrimitive p) {
        //First try: from height tag.
        Double height = OsmDataWasher.getTagD("height", p.getInterestingTags(), null);
        if (height != null) {
            return height;
        }

        height = OsmDataWasher.getTagD("est_height", p.getInterestingTags(), null);
        //Second try: from est_height tag.
        if (height != null) {
            return height;
        }

        //Third try: from building:levels and roof:levels
        Double building_levels = OsmDataWasher.getTagD("building:levels", p.getInterestingTags(), null);
        Double roof_levels = OsmDataWasher.getTagD("roof:levels", p.getInterestingTags(), 0);
        if (building_levels != null) {
            return (building_levels + roof_levels) * DEFAULT_LEVEL_HEIGHT;
        }

        return 0.0; // No height information
    }

    @Override
    public void visit(Way w) {
        checkPrimitive(w);
    }

    @Override
    public void visit(Relation r) {
        checkPrimitive(r);
    }

    /**
     * Josm validator system invokes visit() method one by one per primitive.
     * Luckily, we have parent-children relationship hashmap prepared already in startTest()
     */
    private void checkPrimitive(OsmPrimitive p) {

        if (!p.isUsable() || !(p.hasKey("building") || p.hasKey("building:part"))) {
            return;
        }
        if (!hasCompleteContour(p)){
            return;
        }

        // the most complex check is whether parts fully cover buildings.
        // we invoke JTS (java topology suite) to do the job for us.
        if (p.hasKey("building") && (!p.hasKey("building:part")  || p.get("building:part").equals("no"))) {
            List<OsmPrimitive> parts = new ArrayList<>();
            //here we do some kind of reverse search and find the list of parts of the particular building.
            for (HashMap.Entry<OsmPrimitive, OsmPrimitive> entry : partParents.entrySet()) {
                if (entry.getValue().equals(p)) {
                    parts.add(entry.getKey());
                }
            }

            if (!parts.isEmpty()) {
                // Coverage check
                List<Geometry> partPolygons = new ArrayList<>();
                for(OsmPrimitive part : parts) {
                    if (!hasCompleteContour(part)){
                        //it happened somehow, that a child part is not fully loaded.
                        //probably we should have identified that earlier, but anyway
                        //we cannot continue test of this building
                        return;
                    }
                    Contour partContour = new Contour(part);
                    Geometry partGeom = partContour.toJTSGeometry();
                    if (partGeom != null && !partGeom.isEmpty()) {
                        partGeom = partGeom.buffer(0); // zero buffer heals broken geometry.

                        if (!(partGeom instanceof Polygon) && !(partGeom instanceof MultiPolygon)) {
                            UrbanEye3dPlugin.debugMsg("Unexpected topology problem with " + part.getOsmPrimitiveId() );
                            // we can just exit here, because topology problems like way self intersections and duplicated segments
                            // are checked by other JOSM validation rules. We do not need to worry about that here.
                            return;
                        }

                        partPolygons.add(partGeom);
                    }
                }

                if (!partPolygons.isEmpty()) {
                    Contour buildingContour = new Contour(p);
                    Geometry buildingPolygon = buildingContour.toJTSGeometry();
                    if (buildingPolygon != null && !buildingPolygon.isEmpty()) {
                        Geometry partsUnion = UnaryUnionOp.union(partPolygons); // unite parts.
                        partsUnion = partsUnion.buffer(0.05/ FlatEarth.GRAD_LENGTH_M, 1); // 5cm buffer to handle precision issues.
                        if (!partsUnion.covers(buildingPolygon)) {
                            errors.add(TestError.builder(this, Severity.WARNING, BUILDING_NOT_COVERED_BY_PARTS)
                                    .message(tr("Building is not fully covered by its parts"))
                                    .primitives(p)
                                    .build());
                            // DO NOT REMOVE: this useful for debug purposes.
                            //saveAsOSMFile(buildingPolygon.difference(partsUnion));
                            //saveAsOSMFile(p.getOsmPrimitiveId(), partsUnion);
                        }
                    }
                }

                // Height check
                double maxPartHeight = 0.0;
                for (OsmPrimitive part : parts) {
                    double partHeight = getPrimitiveHeight(part);
                    if (partHeight > maxPartHeight) {
                        maxPartHeight = partHeight;
                    }
                }

                if (maxPartHeight > 0) {
                    double buildingHeight = getPrimitiveHeight(p);
                    if (buildingHeight > 0 && Math.abs(buildingHeight - maxPartHeight) / Math.max(buildingHeight, maxPartHeight) > 0.1) {
                        errors.add(TestError.builder(this, Severity.WARNING, BUILDING_HEIGHT_MISMATCH)
                                .message(tr("Building height ({0}m) and calculated part height ({1}m) differ significantly",
                                        String.format("%.1f", buildingHeight), String.format("%.1f", maxPartHeight)))
                                .primitives(p)
                                .build());
                    }
                }
            }
        }

        //the other check is just a value comparisons.
        if (p.hasKey("building:part") && !p.get("building:part").equals("no")) {
            if (!partParents.containsKey(p)) {
                errors.add(TestError.builder(this, Severity.WARNING, ORPHANED_BUILDING_PART)
                        .message(tr("Orphaned building part"))
                        .primitives(p)
                        .build());
            }

        }
    }

    /**
     * Saves jts polygon as osm file, for debug purposes.
     * @param geometry JTS geometry to be saved
     */
    private void saveAsOSMFile(PrimitiveId id, Geometry geometry) {
        try (FileOutputStream fos = new FileOutputStream("tests\\validator\\"+id.toString()+".osm")) {
            DataSet dataSet = new DataSet();

            for (int i = 0; i < geometry.getNumGeometries(); i++) {
                Geometry subGeometry = geometry.getGeometryN(i);
                if (subGeometry instanceof Polygon) {
                    Polygon polygon = (Polygon) subGeometry;

                    if (polygon.getNumInteriorRing() > 0) {
                        Relation multipolygon = new Relation();
                        multipolygon.setKeys(new TagMap("type", "multipolygon"));
                        dataSet.addPrimitive(multipolygon);

                        // Outer ring
                        Way outerWay = createWayFromLinearRing((LinearRing) polygon.getExteriorRing(), dataSet);
                        multipolygon.addMember(new RelationMember("outer", outerWay));

                        // Inner rings
                        for (int j = 0; j < polygon.getNumInteriorRing(); j++) {
                            Way innerWay = createWayFromLinearRing((LinearRing) polygon.getInteriorRingN(j), dataSet);
                            multipolygon.addMember(new RelationMember("inner", innerWay));
                        }
                    } else {
                        Way way = createWayFromLinearRing((LinearRing) polygon.getExteriorRing(), dataSet);
                        way.setKeys(new TagMap("debug", "polygon"));
                    }
                }
            }

            PrintWriter printWriter = new PrintWriter(new OutputStreamWriter(fos, StandardCharsets.UTF_8));
            OsmWriter writer = OsmWriterFactory.createOsmWriter(printWriter, true, dataSet.getVersion());
            writer.write(dataSet);
            writer.flush();
            printWriter.flush();
        } catch (IOException e) {
            // It's a debug method, so just print the stack trace
            e.printStackTrace();
        }
    }

    private Way createWayFromLinearRing(LinearRing ring, DataSet dataSet) {
        Way way = new Way();
        List<Node> nodes = new ArrayList<>();
        for (Coordinate coord : ring.getCoordinates()) {
            Node node = new Node(new LatLon(coord.y, coord.x));
            // Let's not try to find duplicates for now, it will make things complicated.
            // JOSM will merge nodes on read.
            dataSet.addPrimitive(node);
            nodes.add(node);
        }
        way.setNodes(nodes);
        dataSet.addPrimitive(way);
        return way;
    }

    private boolean hasOutlineRole(OsmPrimitive primitive) {
        boolean member_of_building_relation = false;
        for (var r: primitive.getReferrers()) {
            if (r instanceof  Relation) {
                var rr = (Relation)r;
                if ("building".equals(rr.get("type"))) {
                    var outlines=rr.findRelationMembers("outline");
                    if (outlines.contains(primitive)) {
                        member_of_building_relation = true;
                        break;
                    }
                }
            }
        }
        return member_of_building_relation;
    }
}