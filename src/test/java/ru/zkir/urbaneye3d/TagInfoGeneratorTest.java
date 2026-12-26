package ru.zkir.urbaneye3d;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class TagInfoGeneratorTest {

    private static final class ParsedTag {
        private final String key;
        private final String value;
        private final String originalKey;

        private ParsedTag(String key, String value, String originalKey) {
            this.key = key;
            this.value = value;
            this.originalKey = originalKey;
        }

        public String key() {
            return key;
        }

        public String value() {
            return value;
        }

        public String originalKey() {
            return originalKey;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ParsedTag parsedTag = (ParsedTag) o;
            return Objects.equals(key, parsedTag.key) && Objects.equals(value, parsedTag.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(key, value);
        }
    }

    /** This is our dictionary for tag (key=value) documentation */
    private final Map<String, String> TAG_DESCRIPTIONS = new HashMap<>();
    {
        TAG_DESCRIPTIONS.put("amenity=bench", "A bench, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("bench=yes", "Indicates the presence of a bench. Used for example on highway=bus_stop nodes.");
        TAG_DESCRIPTIONS.put("bench=no", "Used to explicitly indicate the absence of a bench, for example on a bus stop.");
        TAG_DESCRIPTIONS.put("backrest=no", "Used in combination with amenity=bench to select the 3D model without a backrest. ");
        TAG_DESCRIPTIONS.put("backrest=yes", "Used in combination with amenity=bench to select the 3D model with a backrest. ");
        TAG_DESCRIPTIONS.put("amenity=waste_basket", "A waste basket, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("amenity=bicycle_parking", "A bicycle parking, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("amenity=fountain", "A fountain that can have cultural, decorational or historical significance or which serves a recreational purpose.");
        TAG_DESCRIPTIONS.put("fountain=jet_water", "Rendered as a water jet without a stone basin.");
        TAG_DESCRIPTIONS.put("fountain=splash_pad", "Rendered as a water jet without a stone basin.");
        TAG_DESCRIPTIONS.put("bicycle_parking=stands", "Stands (staple/U-rack) type of bicycle parking. This is the default type in UrbanEye3D.");
        TAG_DESCRIPTIONS.put("bicycle_parking=floor", "Since this is just a piece of ground without any rack/stand, such bicycle parkings are EXCLUDED from 3D rendering.");
        TAG_DESCRIPTIONS.put("leisure=picnic_table", "A picnic table, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("barrier", "Barriers. Some values are rendered as 3D objects, others are used for 2D ground plane rendering.");
        TAG_DESCRIPTIONS.put("barrier=block", "A concrete rectangular block, often used to prevent vehicle access.");
        TAG_DESCRIPTIONS.put("barrier=bollard", "A sturdy, short, vertical post. Rendered as a red-and-white striped bollard.");
        TAG_DESCRIPTIONS.put("barrier=gate", "A swinging double-leaf gate. Rendered as a 3D model, and also creates a physical gap in the parent linear barrier.");
        TAG_DESCRIPTIONS.put("barrier=entrance", "A gap in a linear barrier without a physical gate. Creates a physical gap in the parent linear barrier.");
        TAG_DESCRIPTIONS.put("barrier=lift_gate", "A boom barrier. Rendered as a 3D model, and also creates a physical gap in the parent linear barrier.");
        TAG_DESCRIPTIONS.put("barrier=wicket_gate", "A door in a barrier. Rendered as a 3D model, and also creates a physical gap in the parent linear barrier.");
        TAG_DESCRIPTIONS.put("barrier=wall", "A wall: a freestanding structure, designed to restrict movement across a boundary. Rendered as 3D object.");
        TAG_DESCRIPTIONS.put("barrier=hedge", "A hedge: a line of closely spaced shrubs and trees, which form a barrier. Rendered as a green 3D object.");
        TAG_DESCRIPTIONS.put("barrier=fence", "A fence: similar to a wall, but is thinner. Rendered as 3D object.");
        TAG_DESCRIPTIONS.put("barrier=city_wall", "Historic fortified walls. Rendered as 3D object.");
        TAG_DESCRIPTIONS.put("building", "The main tag for identifying a building outline.");
        TAG_DESCRIPTIONS.put("building:part", "Identifies a part of a building, which is rendered as a separate 3D element.");
        TAG_DESCRIPTIONS.put("building:colour", "Specifies the color of the building's walls.");
        TAG_DESCRIPTIONS.put("building:material", "Specifies the material of the building's walls. Used for texturing and shading.");
        TAG_DESCRIPTIONS.put("building:height", "An alternative tag for the total height of the building, including the roof, in meters.");
        TAG_DESCRIPTIONS.put("est_height", "A strange alternative tag for the total height of the building.");
        TAG_DESCRIPTIONS.put("building:levels", "The number of floors (levels) of a building or a building part. Used to calculate height if not specified explicitly.");
        TAG_DESCRIPTIONS.put("building:min_level", "The number of floors to offset the building from the ground. Used to calculate min_height if not specified explicitly.");
        TAG_DESCRIPTIONS.put("colour", "Specifies the color of the object, especially barrier or man-made.");
        TAG_DESCRIPTIONS.put("height", "The total height of the building, including the roof, in meters.");
        TAG_DESCRIPTIONS.put("highway=bus_stop", "A bus stop, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("shelter=yes", "Indicates that a bus stop has a shelter, triggering appropriate 3D model rendering.");
        TAG_DESCRIPTIONS.put("shelter=no", "Indicates that a bus stop does NOT have a shelter, triggering appropriate 3D model rendering.");
        TAG_DESCRIPTIONS.put("highway=street_lamp", "A single street lamp, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("traffic_calming=bump", "A short, steep artificial convexity on a road. Rendered as a 3D model with white stripes on edges.");
        TAG_DESCRIPTIONS.put("traffic_calming=hump", "A longer, smoother artificial convexity on a road. Rendered as a 3D model with white stripes on edges.");
        TAG_DESCRIPTIONS.put("traffic_calming=table", "A speed table used for encouraging motorists to drive slower. More gradual than speed humps and speed bumps. Rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("lamp_mount=bent_mast", "A street lamp with a curved (bent) mast.");
        TAG_DESCRIPTIONS.put("lamp_mount=straight_mast", "A street lamp with a standard straight mast.");
        TAG_DESCRIPTIONS.put("emergency=fire_hydrant", "A fire hydrant, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("historic=wayside_cross", "A wayside cross, rendered as a 3D model (Latin or Orthodox variant).");
        TAG_DESCRIPTIONS.put("man_made=cross", "A cross, often rendered as a wayside cross.");
        TAG_DESCRIPTIONS.put("man_made=flagpole", "A flagpole rendered with a procedural mast and a waving flag.");
        TAG_DESCRIPTIONS.put("flag:colour", "The color of the flag on a flagpole.");
        TAG_DESCRIPTIONS.put("flag:wikidata", "Used to select the proper flag texture.");
        TAG_DESCRIPTIONS.put("flag:type=advertising", "Advertising flags use vertical format by default");
        TAG_DESCRIPTIONS.put("flag:height","Height of the flag on a flagpole");
        TAG_DESCRIPTIONS.put("flag:width","Width of the flag on a flagpole");
        TAG_DESCRIPTIONS.put("diameter", "Used for diameter of the flagpole and chimney features. Note that unit is millimeter!");
        TAG_DESCRIPTIONS.put("denomination=orthodox", "Used with wayside crosses to select the Orthodox cross model.");
        TAG_DESCRIPTIONS.put("historic=memorial", "A memorial or monument, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("memorial=statue", "A memorial statue (personage/animal), rendered as 3D model.");
        TAG_DESCRIPTIONS.put("statue=equestrian", "A rider on a horse. Used with memorial=statue to select the equestrian statue model.");
        TAG_DESCRIPTIONS.put("support=pedestal", "Used to select a statue model with a pedestal.");
        TAG_DESCRIPTIONS.put("support=ground", "Used to select a statue model without a pedestal.");
        TAG_DESCRIPTIONS.put("historic=monument", "A monument. Rendered as a 3D model together with a memorial=* subtype; statue subtypes share the models of memorials.");
        TAG_DESCRIPTIONS.put("memorial=sculpture", "A memorial non figurative sculpture, rendered as 3D model.");
        TAG_DESCRIPTIONS.put("memorial=bust", "A memorial bust, rendered as a 3D model on a pedestal.");
        TAG_DESCRIPTIONS.put("memorial=obelisk", "A memorial obelisk, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("memorial=war_memorial", "A war memorial, often rendered as an obelisk.");
        TAG_DESCRIPTIONS.put("memorial=stone", "A memorial stone or boulder with a plaque, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("memorial=stele", "A stone stele or vertical slab with carvings, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("memorial=stolperstein", "A Stolperstein (stumbling stone) memorial, rendered as a small concrete block with a brass top.");
        TAG_DESCRIPTIONS.put("memorial=eternal_flame", "An eternal flame, rendered as a star-shaped burner with a flame rising out of it.");
        TAG_DESCRIPTIONS.put("fire_hydrant:type=pillar", "Traditional fire hydrant shape. Also the default one.");
        TAG_DESCRIPTIONS.put("fire_hydrant:type=underground", "Underground hydrants are NOT rendered!");
        TAG_DESCRIPTIONS.put("public_transport=platform", "A place where passengers board or alight from public transport. Rendered as a bus stop sign or as a sheltered stop.");
        TAG_DESCRIPTIONS.put("indoor=yes", "Indicates that an object is located indoors. Such objects are not rendered in the 3D view.");
        TAG_DESCRIPTIONS.put("tourism=information", "General tourism information point.");
        TAG_DESCRIPTIONS.put("information=board", "An information board, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("information=post", "A generic information post.");
        TAG_DESCRIPTIONS.put("information=guidepost", "A signpost with arrows pointing to different locations.");
        TAG_DESCRIPTIONS.put("tourism=artwork", "Certain artwork types are rendered as 3D models.");
        TAG_DESCRIPTIONS.put("artwork_type=statue", "A three-dimensional work of art representing a person or animal, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("artwork_type=sculpture", "A non-figurative sculpture, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("artwork_type=installation", "Installation is considered to be a non-figurative sculpture, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("layer", "Objects with layer<0 are considered to be located underground -- and are not displayed");
        TAG_DESCRIPTIONS.put("material","Material for barrier or man-made object. This can influence the default color. ");
        TAG_DESCRIPTIONS.put("min_height", "The height of the ground floor of the building from the ground, in meters. Used to model buildings on stilts or slopes.");
        TAG_DESCRIPTIONS.put("natural=tree", "A single tree, rendered as a 3D billboard model.");
        TAG_DESCRIPTIONS.put("circumference", "Used to estimate height of trees (natural=tree)");
        TAG_DESCRIPTIONS.put("diameter_crown", "Specifies the diameter of the crown of foliage of a tree. Also used to estimate height of trees (natural=tree)");
        TAG_DESCRIPTIONS.put("natural=shrub", "A single shrub or bush, rendered as a 3D billboard model.");
        TAG_DESCRIPTIONS.put("natural=spring", "A natural spring, rendered as a small blue circle on the 2D ground plane.");
        TAG_DESCRIPTIONS.put("natural=wood", "A forested area. Automatically populated with 3D tree objects based on the forest density setting.");
        TAG_DESCRIPTIONS.put("species", "The Latin name of the tree species. Used to infer leaf_type and leaf_cycle if these tags are not specified.");
        TAG_DESCRIPTIONS.put("genus", "The Latin name of the tree genus. Used to infer leaf_type and leaf_cycle if these tags are not specified.");
        TAG_DESCRIPTIONS.put("landuse=forest", "A managed forest area. Automatically populated with 3D tree objects based on the forest density setting.");
        TAG_DESCRIPTIONS.put("natural=scrub", "An area of low, woody vegetation. Automatically populated with 3D bush objects based on the forest density setting.");
        TAG_DESCRIPTIONS.put("leaf_type=broadleaved", "Used to select an appropriate texture/model for trees.");
        TAG_DESCRIPTIONS.put("leaf_type=needleleaved", "Used to select an appropriate texture/model for trees.");
        TAG_DESCRIPTIONS.put("leaf_type=palm", "Used to select an appropriate texture/model for trees.");
        TAG_DESCRIPTIONS.put("leaf_type=mixed", "Indicates a mixed forest with both needleleaved and broadleaved trees. Not supported for trees.");
        TAG_DESCRIPTIONS.put("roof:colour", "Specifies the color of the roof.");
        TAG_DESCRIPTIONS.put("direction", "Specifies the direction an object is facing (e.g., for benches), in degrees or cardinal points.");
        TAG_DESCRIPTIONS.put("roof:direction", "Specifies the direction or orientation of the roof, typically in degrees. Used for directional roof shapes like 'skillion'.");
        TAG_DESCRIPTIONS.put("roof:height", "The height of the roof section of the building, in meters.");
        TAG_DESCRIPTIONS.put("roof:levels", "The number of floors (levels) within the roof structure. Used to calculate roof:height if not specified explicitly.");
        TAG_DESCRIPTIONS.put("roof:material", "Specifies the material of the roof. Used for texturing and shading.");
        TAG_DESCRIPTIONS.put("roof:orientation", "Specifies the orientation of the roof ridge, typically 'along' or 'across' the longer axis of the building.");
        TAG_DESCRIPTIONS.put("roof:orientation=along", "Roof is oriented along the longest side of the building. This is default value");
        TAG_DESCRIPTIONS.put("roof:orientation=across", "Roof is oriented across the longest side of the building.");

        TAG_DESCRIPTIONS.put("step:height", "Defines the height of each individual step for building:part=steps. 0.16 is used as default ");
        TAG_DESCRIPTIONS.put("type=multipolygon", "Members of a multipolygon relation can be downloaded automatically to prevent broken geometry");
        TAG_DESCRIPTIONS.put("type=building", "Used to match the outline of a building with building:parts. Members of a building relation can be downloaded automatically, to prevent incomplete buildings");

        TAG_DESCRIPTIONS.put("width", "Width of the feature. Primarily used for barriers");
        TAG_DESCRIPTIONS.put("length", "Length of the long side of man_made=street_cabinet features. Direction is along this side.");
        TAG_DESCRIPTIONS.put("maxwidth:physical", "Physical width limit of a passage or entrance. Used to define gap width in linear barriers.");
        TAG_DESCRIPTIONS.put("maxwidth", "Physical width limit of a feature. Used as a fallback for the width of a building passage.");
        TAG_DESCRIPTIONS.put("maxheight", "Physical height limit of a feature. Sets the height of the arch of a building passage.");
        TAG_DESCRIPTIONS.put("maxheight:physical", "Physical height limit of a feature. Preferred over maxheight for the height of the arch of a building passage.");
        TAG_DESCRIPTIONS.put("tunnel:height", "Used as a primary tag for a height of a building passage.");
        TAG_DESCRIPTIONS.put("tunnel=building_passage", "A road, a footway or a railway going through a building. An arch-shaped opening is cut in the walls and in the floor of the building.");
        TAG_DESCRIPTIONS.put("hyperboloid:top_rate", "Defines the relative width of the top of the structure compared to its base");
        TAG_DESCRIPTIONS.put("hyperboloid:middle_rate", "Defines the relative width of the narrowest part (the \"waist\") of the structure, as a ratio of the base width");

        TAG_DESCRIPTIONS.put("area=yes", "This tag causes a feature that would otherwise be considered linear to be considered polygonal.");
        TAG_DESCRIPTIONS.put("location=underground", "An object is located underground. Can be ignored for 3D rendering");
        TAG_DESCRIPTIONS.put("location=roof", "An object (chimney, flagpole, antenna, etc.) stands on a roof of a building. If min_height is not specified, the object is placed on top of the roof surface below it.");
        TAG_DESCRIPTIONS.put("shape=hyperboloid", "Building or man-made object has hyperboloid shape. Useful for cooling towers and chimneys. Homebrew SM3DB extension");
        TAG_DESCRIPTIONS.put("shape=frustum", "Building or man-made object has frustum shape. Useful for cooling towers and chimneys. Homebrew SM3DB extension");
        TAG_DESCRIPTIONS.put("shape=prism",   "Homebrew SM3DB extension: defines overall shape of the building. Default value. ");

        TAG_DESCRIPTIONS.put("wall=yes", "Used to override building=roof or building:part=roof. For building:part=roof + wall=yes walls are still created");
        TAG_DESCRIPTIONS.put("wall=no", "Alternative for building=roof or building:part=roof. In case of building:part=yes + wall=no walls are not generated and roof floats");

        TAG_DESCRIPTIONS.put("building=roof", "Supposed to be a canopy. If no building parts are present, it is rendered as a roof plus columns at the corners of the outline." );
        TAG_DESCRIPTIONS.put("building=carport", "Same as building=roof, but one level high when no height tags are given." );
        TAG_DESCRIPTIONS.put("building:part=roof", "Produces a floating roof without walls. Could be used to model canopies, awnings, or visors." );
        TAG_DESCRIPTIONS.put("building:part=steps", "Produces steps-shaped structure or a flight of stairs. Should be used together with roof:shape=skillion" );

        TAG_DESCRIPTIONS.put("roof:shape=apse_gabled", "A gabled apse. The apex of the apse is located above the middle of the longest side of the base.");
        TAG_DESCRIPTIONS.put("shape=star", "A star-shaped object, used for some types of memorials.");
        TAG_DESCRIPTIONS.put("roof:shape=cone", "A synonym for pyramidal. Rises to a single point. To generate a smooth cone, the building outline should be a circle with a sufficient number of nodes.");
        TAG_DESCRIPTIONS.put("roof:shape=cross_gabled" , "Two gabled roof sections at right angles. Only supported for quadrangular footprints. `roof:orientation` and `roof:direction` have no effect.");
        TAG_DESCRIPTIONS.put("roof:shape=crosspitched" , "A synonym for cross_gabled. Two gabled roof sections put together at right angles. Only quadrangular footprints are supported.");
        TAG_DESCRIPTIONS.put("roof:shape=dome" , "A hemispherical roof suitable for any base shape. A circular base produces a traditional dome, while a rectangular base produces a modern, elongated dome.");
        TAG_DESCRIPTIONS.put("roof:shape=flat" , "A standard flat roof. A fascia (vertical decorative band) is created if `roof:height` or `roof:levels` are specified.");
        TAG_DESCRIPTIONS.put("roof:shape=gabled" , "Classic pitched roof. Orientation can be controlled with `roof:orientation=along|across`. `roof:direction` is also supported but snaps to the nearest axis.");
        TAG_DESCRIPTIONS.put("roof:shape=gambrel" , "A symmetrical two-sided roof with two slopes on each side. The orientation can be specified with the `roof:orientation` tag.");
        TAG_DESCRIPTIONS.put("roof:shape=half-dome" , "Half of a dome, with the apex located above the middle of the longest side of the base. Useful for orthodox church apses.");
        TAG_DESCRIPTIONS.put("roof:shape=half-hipped" , "A mix of gabled and hipped styles. Orientation can be set with `roof:orientation`. Only supported for quadrangular building outlines.");
        TAG_DESCRIPTIONS.put("roof:shape=hipped" , "All sides slope down to the walls. Generated using a straight skeleton algorithm, which can create complex shapes for non-convex buildings.");
        TAG_DESCRIPTIONS.put("roof:shape=mansard" , "A four-sided gambrel-style hip roof with two slopes on each side. Supported on arbitrary outlines.");
        TAG_DESCRIPTIONS.put("roof:shape=onion" , "An onion-shaped dome. The building outline defines the tholobate (drum), and the onion dome is generated on top of it, getting wider than the base.");
        TAG_DESCRIPTIONS.put("roof:shape=pyramidal", "A roof that rises to a single point, generated from an arbitrary base outline. `roof:orientation` and `roof:direction` have no effect.");
        TAG_DESCRIPTIONS.put("roof:shape=round" , "A semi-cylindrical or hangar-like roof. Its orientation can be controlled with the `roof:orientation` tag.");
        TAG_DESCRIPTIONS.put("roof:shape=side_hipped" , "A roof hipped from one side and gabled from the other. Orientation is controlled by `roof:direction`.");
        TAG_DESCRIPTIONS.put("roof:shape=saltbox", "Asymmetrical gabled roof, as described in osm-wiki, but both front and back eaves have equal height.");
        TAG_DESCRIPTIONS.put("roof:shape=double_saltbox", "A symmetrical roof with two slopes on each side and a flat top");
        TAG_DESCRIPTIONS.put("roof:shape=quadruple_saltbox", "A flat-topped hipped roof");
        TAG_DESCRIPTIONS.put("roof:shape=skillion" , "A single-sloped roof surface (a lean-to). The slope direction is controlled by the `roof:direction` tag, which can be set to any angle.");
        TAG_DESCRIPTIONS.put("roof:shape=side_half-hipped", "A roof half-hipped from one side and gabled from the other. Orientation is controlled by `roof:direction`. Supported for quadrangular footprints only.");
        TAG_DESCRIPTIONS.put("roof:shape=many", "Interpreted as hipped for buildings (as better than flat), but not for building parts");

        TAG_DESCRIPTIONS.put("man_made", "Used to identify man-made objects. If height is specified, massing model is created");
        TAG_DESCRIPTIONS.put("man_made=communications_tower", "Can be rendered as 3D object");
        TAG_DESCRIPTIONS.put("man_made=cooling_tower",        "Can be rendered as 3D object");
        TAG_DESCRIPTIONS.put("man_made=manhole",              "A manhole cover, rendered as a tiny black dot on the 2D ground plane.");
        TAG_DESCRIPTIONS.put("man_made=tower",                "Can be rendered as 3D object");
        TAG_DESCRIPTIONS.put("man_made=water_tower",          "Can be rendered as 3D object");
        TAG_DESCRIPTIONS.put("man_made=water_well",           "A water well, rendered as a 3D model.");
        TAG_DESCRIPTIONS.put("man_made=water_tap",            "A water tap/standpipe, rendered as a 3D water column model.");
        TAG_DESCRIPTIONS.put("pump=no",                       "Used with water wells to trigger a 'traditional' windlass well model.");
        TAG_DESCRIPTIONS.put("man_made=chimney",              "Industrial chimney. Can be rendered as 3D object with frustum or cylinder shape");
        TAG_DESCRIPTIONS.put("man_made=street_cabinet",       "A utility cabinet for street infrastructure (electrical, telecom). Box-like structure respecting width/length/height tags.");

        TAG_DESCRIPTIONS.put("power=line", "A high-voltage power line, rendered with multiple sagging wires.");
        TAG_DESCRIPTIONS.put("power=minor_line", "A low-voltage or service power line, rendered with two sagging wires.");
        TAG_DESCRIPTIONS.put("structure=lattice", "Lattice structure for power towers, typically framework of steel beams.");
        TAG_DESCRIPTIONS.put("structure=solid", "Solid or tubular structure for power towers.");
        TAG_DESCRIPTIONS.put("structure=tubular", "Tubular structure for power towers. Synonym for solid.");
        TAG_DESCRIPTIONS.put("power=tower", "A large lattice power tower support.");
        TAG_DESCRIPTIONS.put("power=pole", "A standard power pole support.");

        TAG_DESCRIPTIONS.put("railway=buffer_stop", "A railway buffer stop, rendered as a 3D model.");

        TAG_DESCRIPTIONS.put("place", "place=* are NOT rendered and are EXCLUDED from multipolygon automatic download to save performance");

        TAG_DESCRIPTIONS.put("advertising=column",           "Can be rendered as 3D object");

        TAG_DESCRIPTIONS.put("amenity=recycling", "A recycling point. Rendered as a 3D container model.");
        TAG_DESCRIPTIONS.put("recycling_type=container", "Used with amenity=recycling to specify that the recycling point is a container.");
        TAG_DESCRIPTIONS.put("recycling_type=centre", "A larger recycling center, usually containing multiple containers. In UrbanEye3D, we exclude it from simple container rendering.");
        TAG_DESCRIPTIONS.put("amenity=waste_disposal", "A waste disposal point. Currently rendered using the same model as recycling containers.");
        TAG_DESCRIPTIONS.put("amenity=drinking_water", "A drinking water point, rendered as a 3D model (water column).");

        TAG_DESCRIPTIONS.put("leisure=pitch", "A sports pitch. If sport=soccer, tennis, volleyball, badminton or futsal, characteristic markings are rendered on the ground texture.");
        TAG_DESCRIPTIONS.put("sport=soccer", "Indicates that the pitch is used for soccer. Triggers rendering of soccer markings.");
        TAG_DESCRIPTIONS.put("sport=tennis", "Indicates that the pitch is used for tennis. Triggers rendering of tennis court markings.");
        TAG_DESCRIPTIONS.put("sport=volleyball", "Indicates that the pitch is used for volleyball. Triggers rendering of volleyball court markings.");
        TAG_DESCRIPTIONS.put("sport=badminton", "Indicates that the pitch is used for badminton. Triggers rendering of badminton court markings.");
        TAG_DESCRIPTIONS.put("sport=futsal", "Indicates that the pitch is used for futsal. Triggers rendering of futsal markings.");

        TAG_DESCRIPTIONS.put("rotor:diameter", "Specifies the rotor diameter for wind generators");
        TAG_DESCRIPTIONS.put("height:hub", "Specifies the height of the hub (support) for wind generators");
        TAG_DESCRIPTIONS.put("generator:source=wind", "Used to identify wind generator, for 3D model placement");
        TAG_DESCRIPTIONS.put("power=generator", "Used to identify wind generator, for 3D model placement");
        TAG_DESCRIPTIONS.put("generator:method=wind_turbine", "Used to identify wind generator, for 3D model placement");

        TAG_DESCRIPTIONS.put("man_made=mast","A mast is a vertical structure built to hold, for example, antennas");
        TAG_DESCRIPTIONS.put("tower:type=communication", "A communication tower/mast, rendered as a tapered pole with antenna platforms and bracing.");


        //add values from Materials enum. It is good enough description, so we can use it.
        for (var mat:Materials.values()){
            if (!TAG_DESCRIPTIONS.containsKey("building:material" +"="+ mat.displayName)){
                TAG_DESCRIPTIONS.put("building:material" +"="+ mat.displayName, "Recognized as material for a building facade. Default color " + mat.defaultColour );
            }
            if (!TAG_DESCRIPTIONS.containsKey("roof:material" +"="+ mat.displayName)){
                TAG_DESCRIPTIONS.put("roof:material" +"="+ mat.displayName, "Recognized as material for a roof. Default color " + mat.defaultColour);
            }
        }

        //add values from 2D mapCSS.
        HashSet<ParsedTag> usedTagsMapCSS = new HashSet<>();
        extractTagsFromMapCSS(usedTagsMapCSS, "/mapcss-styles/urbaneye2d.roads.mapcss");
        extractTagsFromMapCSS(usedTagsMapCSS, "/mapcss-styles/urbaneye2d.general.mapcss");
        for (var usedTag: usedTagsMapCSS){
            if (!TAG_DESCRIPTIONS.containsKey(usedTag.originalKey())){
                TAG_DESCRIPTIONS.put(usedTag.originalKey(), "Used for 2D ground plane rendering" );
            }
        }

        //add values for predictor tags from
        HashSet<ParsedTag> usedTagsFlagRules = new HashSet<>();
        extractTagsFromFlagRules(usedTagsFlagRules, "/data/flag_rules.json");
        for (var usedTag: usedTagsFlagRules){
            if (!TAG_DESCRIPTIONS.containsKey(usedTag.originalKey())){
                TAG_DESCRIPTIONS.put(usedTag.originalKey(), "Used to infer flag colour/texture for man_mad=flagpole objects" );
            }
        }

        usedTagsFlagRules = new HashSet<>();
        extractTagsFromFlagRules(usedTagsFlagRules, "/data/turbine_rules.json");
        for (var usedTag: usedTagsFlagRules){
            if (!TAG_DESCRIPTIONS.containsKey(usedTag.originalKey())){
                TAG_DESCRIPTIONS.put(usedTag.originalKey(), "Used to infer wind turbine hub height and rotor diameter " );
            }
        }


    }

    /** This list contains keys for which reporting of each particular value is not required.*/
    final Set<String> KEYS_WITH_UNDOCUMENTED_VALUES = Set.of("roof:direction");

    @Test
    void testGenerateAndValidateTagInfo() throws IOException {

        Set<String> errorMessages = new HashSet<>();

        // 1. Find all unique tags used in the source code
        Set<ParsedTag> usedTags = findTagsInSourceCode();

        // Add tags from TextureManager
        TextureManager.getInstance().getAllTags().stream()
                .map(entry -> new ParsedTag(entry.getKey(), entry.getValue(), entry.getKey() + "=" + entry.getValue()))
                .forEach(usedTags::add);

        extractTagsFromMapCSS(usedTags, "/assets.mapcss");
        extractTagsFromFlagRules(usedTags, "/data/flag_rules.json");
        extractTagsFromFlagRules(usedTags, "/data/turbine_rules.json");

        // Both 2D styles are parsed.
        extractTagsFromMapCSS(usedTags, "/mapcss-styles/urbaneye2d.general.mapcss");
        extractTagsFromMapCSS(usedTags, "/mapcss-styles/urbaneye2d.roads.mapcss");

        //Also add tags from Materials enum
        for (var mat:Materials.values()){
            usedTags.add( new ParsedTag("building:material", mat.displayName , "building:material" +"="+ mat.displayName));
            usedTags.add( new ParsedTag("roof:material", mat.displayName ,"roof:material" + "=" + mat.displayName));
        }

        // 2. Find all described tags.
        Set<ParsedTag> describedTags = TAG_DESCRIPTIONS.keySet().stream()
                .map(this::parseDescriptionKey)
                .collect(Collectors.toSet());

        // For faster lookups, create a set of all key parts that have descriptions
        Set<String> allDescribedKeyParts = describedTags.stream()
                .map(ParsedTag::key)
                .collect(Collectors.toSet());

        // 3. Validation
        // Assert that all tags used in the code have a description
        for (ParsedTag usedTag : usedTags) {
            boolean isDocumented;
            if (usedTag.value() != null) {
                // For key-value pairs, check for a specific match first, then a generic key match
                isDocumented = TAG_DESCRIPTIONS.containsKey(usedTag.originalKey()) ||
                               TAG_DESCRIPTIONS.containsKey(usedTag.key());
            } else {
                // For generic keys, check if the key itself is described OR if any specific value for that key is described
                isDocumented = TAG_DESCRIPTIONS.containsKey(usedTag.key()) ||
                               allDescribedKeyParts.contains(usedTag.key());
            }
            if (!isDocumented){
                errorMessages.add( "Tag '" + usedTag.originalKey() + "' is used in code but lacks a specific or generic description.");
            }

        }

        // Assert that all described tags are actually used in the code (no obsolete tags)
        Set<String> usedKeys = usedTags.stream().map(ParsedTag::key).collect(Collectors.toSet());
        for (ParsedTag describedTag : describedTags) {
            // Test for keys
            if(!usedKeys.contains(describedTag.key())) {
                errorMessages.add("Tag '" + describedTag.originalKey() + "' is described in TAG_DESCRIPTIONS but its key is not used in the code.");
            }
            // Test for key values.
            //TODO: this test cannot be done yet, because not all values are properly reported in code.
            if (describedTag.value()!=null){
               /*if(!usedTags.contains(describedTag)){
                   errorMessages.add("Tag '" + describedTag.originalKey() + "' is described in TAG_DESCRIPTIONS but it is not used in the code.");
               }*/
            }
        }
        assertEquals(0, errorMessages.size(), String.join("\n", errorMessages));

        // 4. Generate the JSON content
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = mapper.createObjectNode();
        root.put("data_format", 1);
        root.put("data_updated", ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")));
        
        ObjectNode project = mapper.createObjectNode();
        project.put("name", "Urban Eye 3D");
        project.put("description", "JOSM plugin for 3D visualization of buildings");
        project.put("project_url", "https://github.com/Zkir/UrbanEye3D");
        project.put("doc_url", "https://github.com/Zkir/UrbanEye3D/blob/master/README.md");
        project.put("icon_url", "https://raw.githubusercontent.com/Zkir/UrbanEye3D/refs/heads/master/docs/images/urbaneye3d.svg");
        project.put("contact_name", "Zkir");
        project.put("contact_email", "zkir@zkir.ru");
        root.set("project", project);

        ArrayNode tagsNode = root.putArray("tags");
        describedTags.stream()
                .sorted(Comparator.comparing(ParsedTag::originalKey))
                .forEach(parsedTag -> {
                    ObjectNode tagNode = mapper.createObjectNode();
                    tagNode.put("key", parsedTag.key());
                    if (parsedTag.value() != null) {
                        tagNode.put("value", parsedTag.value());
                    }
                    tagNode.put("description", TAG_DESCRIPTIONS.get(parsedTag.originalKey()));
                    tagsNode.add(tagNode);
                });
        
        String newJsonContent = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);

        // 5. Validate generated JSON against the schema
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V6);
        try (InputStream schemaStream = Files.newInputStream(Paths.get("docs/taginfo-project-schema.json"))) {
            JsonSchema schema = factory.getSchema(schemaStream);
            JsonNode jsonNode = mapper.readTree(newJsonContent);
            Set<ValidationMessage> errors = schema.validate(jsonNode);
            if (!errors.isEmpty()) {
                String errorsMessages1 = errors.stream()
                        .map(ValidationMessage::toString)
                        .collect(Collectors.joining("\n"));
                fail("JSON schema validation failed:\n" + errorsMessages1);
            }
        }

        // 6. Conditionally write the file
        Path outputPath = Paths.get("docs/taginfo.json");
        if (Files.exists(outputPath)) {
            String oldJsonContent = new String(Files.readAllBytes(outputPath), StandardCharsets.UTF_8);
            JsonNode oldNode = mapper.readTree(oldJsonContent);
            JsonNode newNode = mapper.readTree(newJsonContent);

            ((ObjectNode) oldNode).remove("data_updated");
            ((ObjectNode) newNode).remove("data_updated");

            if (oldNode.equals(newNode)) {
                //System.out.println("✅ taginfo.json is up-to-date. No changes needed.");
                return;
            }
        }
        
        Files.write(outputPath, newJsonContent.getBytes(StandardCharsets.UTF_8));
        //System.out.println("✅ Generated and updated taginfo.json with descriptions.");
        assertTrue(Files.exists(outputPath), "taginfo.json file was not created.");
    }

    private void extractTagsFromMapCSS(Set<ParsedTag> usedTags, String filename) {
        // Add tags from assets.mapcss
        try (InputStream is = getClass().getResourceAsStream(filename)) {
            if (is != null) {
                String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                // Simple regex to extract tags from [key=value] or [key]
                Pattern tagPattern = Pattern.compile("\\[\\s*([^\\]=!<>~\\s]+)\\s*(?:(!=|~=|=)\\s*(?:\"([^\"]+)\"|'([^']+)'|([^\\]]+))\\s*)?\\]");
                Matcher tagMatcher = tagPattern.matcher(content);
                while (tagMatcher.find()) {
                    String key = tagMatcher.group(1).trim();
                    // MapCSS also tests key presence ("[bridge?]", "[!tunnel?]") and compares values
                    // ("[level<0]"). Such selectors are not OSM tags and must not be documented.
                    if (key.indexOf('?') >= 0 || key.indexOf('<') >= 0 || key.indexOf('>') >= 0) {
                        continue;
                    }
                    String value = null;
                    if (tagMatcher.group(3) != null) value = tagMatcher.group(3);
                    else if (tagMatcher.group(4) != null) value = tagMatcher.group(4);
                    else if (tagMatcher.group(5) != null) value = tagMatcher.group(5).trim();

                    usedTags.add(new ParsedTag(key, value, value == null ? key : key + "=" + value));
                }
            } else {
                throw new IllegalStateException(filename + " not found");
            }
        } catch (Exception e) {
            throw new RuntimeException("Could not parse " + filename + " for TagInfo", e);
        }
    }

    private void extractTagsFromFlagRules(Set<ParsedTag> usedTags, String filename) {
        try (InputStream is = getClass().getResourceAsStream(filename)) {
            if (is != null) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(is).path("rules");
                Iterator<String> fieldNames = root.fieldNames();
                while (fieldNames.hasNext()) {
                    String predictorTag = fieldNames.next();
                    // we need to split, because we use virtual tags
                    String[] parts = predictorTag.split("\\+");
                    for (String part : parts) {
                        if (!part.isEmpty()) {
                            usedTags.add(new ParsedTag(part, null, part));
                        }
                    }
                }
            } else {
                throw new IllegalStateException(filename + " not found");
            }
        } catch (Exception e) {
            throw new RuntimeException("Could not parse " + filename + " for TagInfo", e);
        }
    }

    private ParsedTag parseDescriptionKey(String key) {
        String[] parts = key.split("=", 2);
        if (parts.length == 2) {
            return new ParsedTag(parts[0], parts[1], key);
        }
        return new ParsedTag(key, null, key);
    }

    private Set<ParsedTag> findTagsInSourceCode() throws IOException {
        Set<ParsedTag> tags = new HashSet<>();
        Pattern pattern1 = Pattern.compile("(?<!properties\\.|POWER_ATTACHMENTS\\.)(?:getTagStr|getTagD|get|hasKey|hasTag)\\s*\\(\\s*\"([a-zA-Z0-9:_.-]+)\"\\s*[,\\)]");
        Pattern pattern2 = Pattern.compile("inheritableKeys\\s*=\\s*Arrays\\.asList\\(([^)]+)\\)");
        Pattern pattern3 = Pattern.compile("hasTag\\s*\\(\\s*\"([^\"]+)\"\\s*,\\s*\"([^\"]+)\"\\s*\\)");

        try (Stream<Path> paths = Files.walk(Paths.get("src/main/java/ru/zkir/urbaneye3d"))) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            String content = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);

                            Matcher matcher1 = pattern1.matcher(content);
                            while (matcher1.find()) {
                                tags.add(new ParsedTag(matcher1.group(1), null, matcher1.group(1)));
                            }

                            Matcher matcher2 = pattern2.matcher(content);
                            if (matcher2.find()) {
                                String block = matcher2.group(1);
                                Pattern stringLiteralPattern = Pattern.compile("\"([a-zA-Z0-9:_.-]+)\"");
                                Matcher stringMatcher = stringLiteralPattern.matcher(block);
                                while (stringMatcher.find()) {
                                    tags.add(new ParsedTag(stringMatcher.group(1), null, stringMatcher.group(1)));
                                }
                            }
                            
                            Matcher matcher3 = pattern3.matcher(content);
                            while (matcher3.find()) {
                                String key = matcher3.group(1);
                                String value = matcher3.group(2);
                                tags.add(new ParsedTag(key, value, key + "=" + value));
                            }

                        } catch (IOException e) {
                            fail("Error processing file " + path, e);
                        }
                    });
        }
        return tags;
    }

    @Test
    void testFeaturesMarkdownIsSynced() throws IOException {
        // 1. Prepare validation data from TAG_DESCRIPTIONS
        Set<String> describedFullKeys = TAG_DESCRIPTIONS.keySet();

        // Create a set of all unique key parts (e.g., "roof:orientation" from "roof:orientation=along")
        Set<String> describedKeyParts = TAG_DESCRIPTIONS.keySet().stream()
                .map(key -> key.split("=")[0])
                .collect(Collectors.toSet());

        // Create a set of all unique values from key-value pairs
        Set<String> describedValues = TAG_DESCRIPTIONS.keySet().stream()
                .map(this::parseDescriptionKey)
                .filter(p -> p.value() != null)
                .map(ParsedTag::value)
                .collect(Collectors.toSet());

        // 2. Find all tags in the markdown file
        String markdownContent = new String(Files.readAllBytes(Paths.get("docs/features.md")), StandardCharsets.UTF_8);
        Set<String> markdownTags = new TreeSet<>();
        Pattern markdownPattern = Pattern.compile("`([a-zA-Z0-9:_.-]+(?:=[a-zA-Z0-9:_.-]+)?)`");
        Matcher matcher = markdownPattern.matcher(markdownContent);
        while (matcher.find()) {
            String tag = matcher.group(1);
            if (tag.endsWith("=*")) {
                tag = tag.substring(0, tag.length() - 2);
            }
            markdownTags.add(tag);
        }

        // 3. Validate each tag found in markdown and collect errors
        java.util.List<String> errors = new java.util.ArrayList<>();
        for (String mdTag : markdownTags) {
            boolean isPair = mdTag.contains("=");
            if (isPair) {
                String keyPart = mdTag.split("=")[0];
                if (KEYS_WITH_UNDOCUMENTED_VALUES.contains(keyPart)) {
                    // Relaxed rule: only check if the base key is documented
                    if (!describedKeyParts.contains(keyPart)) {
                        errors.add("Key '" + keyPart + "' from pair '" + mdTag + "' in features.md is not documented in TAG_DESCRIPTIONS.");
                    }
                } else {
                    // Strict rule: must exist exactly in TAG_DESCRIPTIONS
                    if (!describedFullKeys.contains(mdTag)) {
                        errors.add("Tag pair '" + mdTag + "' from features.md is not defined as a key in TAG_DESCRIPTIONS.");
                    }
                }
            } else {
                // Rule for single tags: must be a key part or a value in TAG_DESCRIPTIONS
                boolean isKeyPart = describedKeyParts.contains(mdTag);
                boolean isValue = describedValues.contains(mdTag);
                if (!isKeyPart && !isValue) {
                    errors.add("Tag/value '" + mdTag + "' from features.md is not found as a key or value in TAG_DESCRIPTIONS.");
                }
            }
        }

        if (!errors.isEmpty()) {
            fail("Found synchronization issues between features.md and TAG_DESCRIPTIONS:\n" + String.join("\n", errors));
        }
    }
}
