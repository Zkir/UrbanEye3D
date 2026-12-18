package ru.zkir.urbaneye3d;

import com.drew.lang.annotations.NotNull;
import org.openstreetmap.josm.data.osm.PrimitiveId;
import ru.zkir.urbaneye3d.meshers.s3db.RoofShapes;
import ru.zkir.urbaneye3d.utils.Contour;
import ru.zkir.urbaneye3d.utils.OsmDataWasher;
import ru.zkir.urbaneye3d.utils.Point2D;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import static ru.zkir.urbaneye3d.UrbanEye3dPlugin.DEFAULT_STEP_HEIGHT;

/**
 * Data necessary to produce building\part mesh according to S3DB specification */
public class BuildingRecipe {
    private static final List<RoofShapes>  ALLOWED_SHAPES_FOR_COMPLEX_BASE = List.of(
            RoofShapes.SKILLION,
            RoofShapes.HIPPED,
            RoofShapes.GABLED,
            RoofShapes.MANSARD,
            RoofShapes.QUADRUPLE_SALTBOX
            );

    public final PrimitiveId primitiveId; //potentially for random seed
    public final double roofHeight;
    public final double minHeight;  // z0 -- z-coordinate of building bottom
    public final double wallHeight; // z1 -- z coordinate of walls top
    public final double height;     // z2 -- z coordinate of roof top
    public final @NotNull Color color;
    public final @NotNull Color roofColor;
    public final @NotNull Color bottomColor;
    public final RoofShapes roofShape;
    public final Double roofDirection;
    public final String roofOrientation;
    public final boolean noWalls;
    private final Contour contour;
    public final double stepHeight;
    public final Double hyperboloidTopRate;
    public final Double hyperboloidMiddleRate;

    public BuildingRecipe(PrimitiveId primitiveId, Contour contour,
                              double height, double minHeight, double roofHeight, String wallColor, String roofColor,
                              String roofShape, String roofDirectionStr, String roofOrientation, Double stepHeight,
                              boolean noWalls, Double hyperboloidTopRate, Double hyperboloidMiddleRate ) {

        this.primitiveId = primitiveId;

        if (contour == null) {
            throw new RuntimeException("contour must be specified");
        }

        if (contour.outerRings.isEmpty()) {
            throw new RuntimeException("There can be empty multipolygon relations, broken or not fully downloaded. " +
                    "However, renderable building cannot be created without outer ring. " +
                    "This condition should be checked outside this constructor. (" + this.primitiveId + ")"
            );
        }
        if (!contour.mode.equals("XY")){
            throw new RuntimeException("To create a building mesh, contour should be in local coords");
        }

        this.contour = contour;
        this.height = height;
        this.minHeight = minHeight;

        //default value for roofHeight
        if (roofShape.isEmpty()) {
            roofShape = "flat";
        }

        if (roofShape.equals("double_gabled")){
            roofShape = "gabled";
            roofDirectionStr = null;
        }

        if (roofHeight > height - minHeight) {
            roofHeight = height - minHeight;
        }

        var requestedShape = RoofShapes.fromString(roofShape);
        //some kind of a dirty hack
        //    we still do not have full support for certain roof shapes on "complex" outlines,
        //    but we can render them almost correctly with a more simple roof shape.
        //    Nobody will ever notice!
        if (contour.isComplex()){
            if (requestedShape == RoofShapes.GAMBREL) {
                requestedShape = RoofShapes.MANSARD;
            } else if (requestedShape == RoofShapes.DOUBLE_SALTBOX){
                requestedShape = RoofShapes.QUADRUPLE_SALTBOX;
            }
        }

        // there are some roof shapes that cannot be constructed on outlines with holes.
        // also, if roof's height is zero, it's flat!
        if ((roofHeight == 0) || (contour.isComplex() && !ALLOWED_SHAPES_FOR_COMPLEX_BASE.contains(requestedShape))) {
            this.roofShape = RoofShapes.FLAT;
        } else {
            this.roofShape = requestedShape;
        }

        this.roofDirection = OsmDataWasher.parseDirection(roofDirectionStr);
        if (roofOrientation == null) {
            roofOrientation = "";
        }
        this.roofOrientation = roofOrientation;

        this.roofHeight = roofHeight;
        this.wallHeight = height - roofHeight;

        this.color = OsmDataWasher.parseColor(wallColor, new Color(204, 204, 204));
        this.roofColor = OsmDataWasher.parseColor(roofColor, new Color(150, 150, 150));
        this.bottomColor = this.color.darker().darker(); //Fake AO LOL!

        if (stepHeight == null || stepHeight == 0) {
            this.stepHeight = DEFAULT_STEP_HEIGHT;
        } else {
            this.stepHeight = stepHeight;
        }

        this.noWalls = noWalls;
        this.hyperboloidTopRate = hyperboloidTopRate != null ? hyperboloidTopRate : 0.6;
        this.hyperboloidMiddleRate = hyperboloidMiddleRate != null ? hyperboloidMiddleRate : this.hyperboloidTopRate;
    }

    /**
     * Height tags are decimal, so `height - roof:height` can exceed `min_height` by a floating point
     * glitch only (22.62 - 17.34 = 5.280000000000001 against min_height=5.28). The vertex cache of Mesh
     * merges such coincident vertices, so a wall layer thinner than this must be treated as absent:
     * otherwise wall faces reference vertices which were never created.
     */
    public static final double WALL_HEIGHT_EPS = 1e-3;

    public boolean hasWalls() {
        return wallHeight - minHeight > WALL_HEIGHT_EPS;
    }

    public List<Point2D> getContour() {
        return contour.outerRings.isEmpty() ? new ArrayList<>() : contour.outerRings.get(0);
    }

    public Contour getContour2() {
        return contour;
    }

    public List<List<Point2D>> getContourOuterRings() {
        return contour.outerRings;
    }

    public List<List<Point2D>> getContourInnerRings() {
        return contour.innerRings;
    }

    public boolean hasComplexContour() {
        return contour.isComplex();
    }

    public boolean isQuadrangular(){
        return !this.hasComplexContour() && this.getContour().size() == 4;
    }

}
