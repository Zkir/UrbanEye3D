# Supported Features

This document outlines the OpenStreetMap tags supported by the UrbanEye3D plugin for rendering 3D buildings and other objects.

## Buildings

The plugin visualizes objects tagged with `building` and `building:part`, following the [S3DB standard](https://wiki.openstreetmap.org/wiki/Simple_3D_Buildings): a building is an outline (`building=*`) with parts (`building:part=*`) attached to it.

### Buildings and Building Parts

The plugin strictly follows these principles regarding buildings and their parts:

1. **A building with parts is not rendered itself.** If a building outline has parts belonging to it, the building's own volume is suppressed. Otherwise the coarse massing model of the whole building would hide the parts — that is, the more detailed model.

2. **Rendering a building together with its parts is considered deeply flawed.** Some other 3D renderers do this in certain cases, using heuristics such as "the parts cover less than 80% of the building outline". Such rules produce nonsense rather than reasonable results, and they also compromise the meaning of `height` on the building, which means the **total** height of the building, not the height of one of its sections.

3. **Part-to-building belonging is determined geometrically and by `type=building` relations, with the relation taking priority.** A part is considered to belong to the building whose outline contains it. A [`type=building` relation](https://wiki.openstreetmap.org/wiki/Relation:building) explicitly links parts to an outline (role *outline*) and overrides the geometric answer. One exception: if two `type=building` relations name different outlines for one part, the relations are ignored and the geometric check decides.

4. **A part belongs to exactly one building.** The part inherits certain attributes from that building (`building:colour`, `roof:colour`, `building:material` and `roof:material`). If you draw a part that lies inside two buildings at once (buildings whose outlines overlap), only one of those buildings is suppressed; the relation lets you say which one exactly.

5. **`type=building` relations are justified only in exceptional cases** — for example, when an L-shaped building overhangs something (another building, say) and simply has to be drawn along its footprint, its ground imprint. There the relation makes sense: it attaches the parts that stick out beyond the outline and resolves the ambiguity of which building those parts belong to.

6. **In all other cases, draw the building as its projection onto the ground, not as its footprint.** Then the geometric containment check works perfectly, and a `type=building` relation is simply not needed.

### Height and Levels

The following tags are used to determine the dimensions of the building:

- `height`: The total height of the building, including the roof.
- `building:height`: An alternative to `height`.
- `min_height`: The height of the building's base from the ground.
- `building:levels`: The number of floors. This is used to calculate the building's height if `height` is not specified (assuming a default height per level).
- `building:min_level`: The number of floors the building is raised from the ground.

### Roof Dimensions

- `roof:height`: The height of the roof.
- `roof:levels`: The number of levels the roof occupies. Used to calculate `roof:height` if not specified.

### Color and Material

- `building:colour`: The color of the building's walls.
- `roof:colour`: The color of the roof.
- `building:material`: The material of the walls. This can influence the default color.
- `roof:material`: The material of the roof. This can influence the default color.

### Other Tags

- `roof:direction`: Specifies the direction for certain roof types, like `skillion`. Can be a numerical value (0-360) or a cardinal direction (N, E, S, W as well as NE, SW, etc.).
- `roof:orientation`: Defines the orientation for roofs like `gabled` and `saltbox` (e.g., `along` or `across`).


## Supported Roof Shapes (`roof:shape`)

Below is a list of all supported `roof:shape` values. The [S3DB standard](https://wiki.openstreetmap.org/wiki/Simple_3D_Buildings) is supported, as well as several additional roof shapes.

|roof:shape    |picture|comments|
|--------------|-------|--------|
| `flat`       |![Image of a flat roof](images/roof_flat.png)| A standard flat roof. If `roof:levels` or `roof:height` are specified, a [fascia](https://en.wikipedia.org/wiki/Fascia_(architecture)) is created. <br /> ![Image of a flat roof with fascia](images/roof_flat_fascia.png) |
| `skillion`   |![Image of a skillion roof](images/roof_skillion.png) | A single-sloped roof surface. The direction is controlled by `roof:direction`. `roof:direction` can be arbitrary. |
| `hipped`     |![Image of a hipped roof](images/roof_hipped.png) | A roof where all sides slope downwards to the walls. The [straight skeleton algorithm](https://en.wikipedia.org/wiki/Straight_skeleton) is used. So in the case of non-convex building footprints, interesting shapes are created. Luckily, they are quite close to real architecture. ![hipped_roof_straight_skeleton](images/hipped_roof_straight_skeleton.png) Since this roof shape is completely automatic, neither `roof:direction` nor `roof:orientation` have any effect. |
| `gabled`     |![Gabled roof on a rectangular base](images/roof_gabled.png) | A classic roof with two sloping sides meeting at a ridge. There are **two** algorithms for constructing a gabled roof. For rectangular footprints, both yield identical results; however, they differ when applied to non-rectangular—especially non-convex—footprints. <br /><br /> The **first algorithm** is used when `roof:direction` or `roof:orientation` is explicitly specified. In this case, a gable roof with a single straight ridge is generated for the entire footprint—as if the footprint were a quadrilateral—with excess portions subsequently trimmed away by vertical planes. This approach produces realistic results only if the footprint is essentially quadrilateral. `roof:orientation` can be either `along` or `across`, `roof:direction` can be cardinal direction or a number, but it always snaps to the nearest along/across direction. <br /><img src="images/roof_gabled-old-nonconvex.png" height="128px" alt="Gabled roof for T-Shaped building, single ridge"></img>  <br /><br /> The **second one** is based on the "straight skeleton" algorithm, where a ridge and corresponding roof slopes are generated for each individual segment or section of the building. For non-convex footprints, the resulting roof resembles a hipped roof, but incorporates vertical triangular gables. While this algorithm tends to produce results that more closely resemble actual buildings (and can hardly be achieved with building parts), the roof shape is entirely automated and cannot be influenced by `roof:direction` or `roof:orientation`. <br /> <img src="images/roof_gabled-new-nonconvex.png" height="128px" alt="Gabled roof for T-Shaped building" > </img> <img src="images/roof_gabled-new-nonconvex-2.png" height="128px" alt="Gabled roof for U-Shaped building" > </img> |
| `half-hipped`|![Image of a half-hipped roof](images/roof_half-hipped.png)| A combination of a gabled and a hipped roof. The orientation (`along` or `across`) can be specified with `roof:orientation`. `roof:direction` is also supported, but roof orientation snaps to the nearest along/across direction. This roof shape is supported for quadrangular bases only.
| `gambrel`    |![Image of a gambrel roof](images/roof_gambrel.png) | A symmetrical two-sided roof with two slopes on each side. The orientation (`along` or `across`) can be specified with `roof:orientation`. `roof:direction` is also supported, but roof orientation snaps to the nearest along/across direction. |
| `round`      |![Image of a round roof](images/roof_round.png) | A round, semi-cylinder or hangar-like roof. The orientation (`along` or `across`) can be specified with `roof:orientation`. `roof:direction` is also supported, but roof orientation snaps to the nearest along/across direction. |
| `mansard`    |![Image of a mansard roof](images/roof_mansard.png) | A four-sided gambrel-style hip roof characterized by two slopes on each of its sides. Built in two levels: a steeper lower part and a smaller hipped roof on top. Supported for arbitrary (including non-convex) building outlines. |
| `pyramidal` (or `cone`) | ![Image of a pyramidal roof](images/roof_pyramidal.png) | A roof that rises to a single point. Suitable for arbitrary bases. `roof:shape=pyramidal` and `roof:shape=cone` are considered to be complete synonyms. To get an actual cone, you need a circular base with enough nodes. Keys `roof:orientation` and `roof:direction` have no effect for the obvious reason. |
| `dome`        | ![Image of a dome roof](images/roof_dome.png) | A hemispherical roof. Like `pyramidal`, this roof shape is suitable for arbitrary bases. To get a traditional dome, you need a circular base with enough nodes. In the case of a rectangular base, you will get a modern-like dome. |
| `onion`       |  ![Image of an onion roof](images/roof_onion.png) | An onion-shaped dome, often found on churches. Currently, there are no additional parameters to control the onion shape. Note: here we follow the F4 map approach, and an original OSM way/relation defines a [tholobate](https://en.wikipedia.org/wiki/Tholobate), and the onion itself gets wider.|
| `saltbox`     | ![Image of a saltbox roof](images/roof_saltbox.png) | The saltbox roof is supported as asymmetrical gabled roof in accordance with the corresponding [osm-wiki page](https://wiki.openstreetmap.org/wiki/Tag:roof:shape%3Dsaltbox), with the following exception: both front and back eaves have equal height. There is no tagging scheme currently to specify different heights (only `roof:height`). `roof:orientation` can be `along` or `across`, but it cannot unambigously specify roof orientation, due to its assimmetrical nature. `roof:direction` specifies direction of the longer slope. <br />**Note:** There are several other interpretations in the OSM community what the saltbox roof is.  We follow the _main_ wiki page with tag definition. F4 map renderes this roof shape differently.  |
| `cross_gabled` (or `crosspitched`) | ![Image of a cross_gabled roof](images/roof_cross_gabled.png) |Two gabled roof sections are put together at right angles. Only quadrangular footprints are supported. Neither `roof:orientation` nor `roof:direction` has any effect. |
| `side_hipped` | ![Image of a side_hipped roof](images/roof_side_hipped.png) | A one-sided hipped roof: hipped from one side and gabled from the other. This roof shape is supported for both quadrangular and complex (even non-convex) footprints.  <br /> ![side_hipped_direction explanation](images/RoofOrientationForSideHippedExplaining.jpg) <br /> The roof orientation can be controlled via the `roof:direction` tag. The direction value signifies the direction from the roof centroid to the triangular face (`roof:direction=0` or `roof:direction=north` in this example). This roof shape is particularly useful for building parts, to easily create a building like this: <br /> ![side_hipped roof example](images/side_hipped_building_example.png) |
| `side_half-hipped` | ![Image of a side_half-hipped roof](images/roof_side_half-hipped.png) | A combination of a half-hipped and a gabled roof. One end is half-hipped (a vertical trapezoid wall topped with a small sloped roof triangle), and the other end is a full vertical gable. This is common for semi-detached houses where the whole building has a `half-hipped` roof. <br /> Only quadrangular footprints are supported. The orientation is controlled via the `roof:direction` tag. The direction value signifies the direction from the roof centroid to the half-hipped face. |
| `half-dome`   | ![Image of a half-dome roof](images/roof_half-dome.png) | Half of a dome roof. Especially useful for orthodox church architecture. The apex of the dome is located above the middle of the longest side of the base. |
| `apse_gabled` | ![Image of a apse_gabled roof](images/roof_apse_gabled.png) | This is a gabled roof with a semicircular apse at one end. The apex of the apse is located above the middle of the longest side of the base. |
| `double_saltbox` |![Image of a double saltbox roof](images/roof_double_saltbox.png) | A symmetrical roof with two slopes on each side and a flat top. |
| `quadruple_saltbox`|![Image of a quadruple saltbox roof](images/roof_quadruple_saltbox.png)  | A flat-topped hipped roof|

### Special `building:part` values

Certain values for the `building:part` tag have a special meaning and affect how the geometry is generated.

#### `building:part=roof`

This tag is intended for parts of a building that consist only of a roof structure, such as canopies, awnings, or visors.

![roof without walls](images/building_part_roof.jpeg)

-   When this tag is used, no vertical walls are generated for the object. The model will consist of the roof volume only.
-   The object is positioned at its correct height level, appearing as a floating roof.
-   This behavior can be overridden by explicitly adding the `wall=yes` tag, which will force the walls to be rendered.

#### `building=roof` without parts

An outline tagged `building=roof` that has no own parts, the plugin renders a canopy, and its parts are generated automatically: 
a roof and columns at the corners of the outline. 

![building=roof](images/building_roof.png)

-   As in case of `building:part=roof`,  this behavior can be overridden with the `wall=yes` tag, which will force the walls to be rendered.

#### `building:part=steps`

This value is used to model flights of stairs. It does not have an effect on its own, but works in combination with other tags:

-   This tag works in conjunction with `roof:shape=skillion`. This approach ensures backward compatibility, as other 3D applications will render a sloped ramp, which is a good fallback for stairs. Use `roof:direction` to set the direction of the flight of stairs.
-   The height of each individual step can be controlled with the `step:height` tag. If not provided, a default value of **0.16 meters** is used.

### Building Passages

A way tagged `tunnel=building_passage` cuts a rectangular-shaped passage through every building (or building part) the way crosses:

![building passage](images/building_passage.png)

* The width of a passage can be affected by the `width` and `lanes` tags (These are well-established tags for roads, which is 
essentially what 'building passages' are.

* The height of a passage can be specified using the `tunnel:height`, `maxheight`, `maxheight:physical` and `height` tags. These tag appear to be the best options for now and are already in use for tunnels (not only building passages).



## Supported Building Shapes (`shape`)

The plugin also supports the `shape` tag to define the overall geometry of a building or structure. Note that this is a custom feature and is not part of the [S3DB standard](https://wiki.openstreetmap.org/wiki/Simple_3D_Buildings).

### `hyperboloid`
This shape is used to model hyperboloid structures, common in cooling towers, observation towers, and other architectural designs.

![Tags for hyperboloid shape](release_notes/v1.9.0/hyperboloid_tags.png)

This tag can be applied to `building=*`, `building:part=*`, and the following `man_made` features: `tower`, `water_tower`, `communications_tower`, and `cooling_tower`. It works on closed ways and multipolygons without inner rings.

The geometry of the hyperboloid is controlled by two additional tags:

- `hyperboloid:top_rate`: Defines the relative width of the top of the structure compared to its base. A value greater than 1 makes the top wider than the base, while a value less than 1 makes it narrower.
- `hyperboloid:middle_rate`: Defines the relative width of the narrowest part (the "waist") of the structure, as a ratio of the base width. It ranges from 0 (a single point) to 1 (no narrowing). `hyperboloid:middle_rate` cannot be greater than `hyperboloid:top_rate`.

Unlike F4Map, the plugin does not *assume* a hyperboloid shape for any object, even for cooling towers; the `shape=hyperboloid` tag must be set manually.

## Barriers

The plugin also supports rendering of `barrier` objects (`barrier=*`)

- `barrier=wall`: Rendered as a wall with a default width of 0.25m and height of 1.5m.
- `barrier=hedge`: Rendered as a hedge with a default width of 0.5m and height of 1.5m.
- `barrier=fence`: Rendered as a fence with a default width of 0.1m and height of 1.5m.
- `barrier=city_wall`: Rendered as a wall with a default width of 1m and height of 5m.

### Gates and Gaps

The plugin supports gates and entrances that are typically placed as nodes on linear barriers (walls, fences).

- `barrier=gate`: A swinging double-leaf gate.
- `barrier=lift_gate`: A boom barrier.
- `barrier=wicket_gate`: A smaller gate or door for pedestrians.
- `barrier=entrance`: A simple gap or opening in the barrier without a physical gate. It creates a physical hole in the barrier but no 3D model is rendered.

![barrier=gate](images/barrier_gate_small.png)

**Features:**
- **Physical Gaps:** The plugin automatically creates a physical gap in the parent linear barrier at the location of the gate or entrance node.
- **Gap Width:** 
    - For `barrier=entrance`, the width of the gap can be controlled by the `width` or `maxwidth:physical` tag on the node. If not specified, a default width of 1.5m is used.
    - For `barrier=gate`, `barrier=lift_gate` and `barrier=wicket_gate`, a **fixed width** is used to match the physical dimensions of the 3D models. Tags like `width` are currently ignored for such gates to prevent visual artifacts.
- **Intelligent Orientation:** Gate models are automatically aligned to be flush with the parent barrier way.

### Point Barriers

- `barrier=block`: Rendered as a concrete rectangular block.
    - **Automatic Alignment:** If placed on a road node, it automatically rotates to be perpendicular to the road. If placed beside a road, it aligns to stay perpendicular to the road direction. The `direction` tag, if present, overrides this behavior.
- `barrier=bollard`: Rendered as a red-and-white striped post (bollard).

For all barrier types, the following tags can be used to override the default values:

- `height`: The height of the barrier.
- `width`: The width of the barrier.
- `colour`: The color of the barrier.

Note that in OSM `barrier=*` is considered to be a linear object, even if the way is closed. To override this, use the `area=yes` tag. In the later case the `width` tag is not applied.

## Other 3D Objects

This section describes various standalone 3D objects rendered by the plugin.

Like buildings, these objects obey the `height` and `min_height` tags, and additionally support `location=roof`: the object is placed on the roof of the building below it. Unlike buildings, each object type has its own tags that control the geometry, such as `colour`, `width` or `rotor:diameter`.

### Street Lamps

-   Nodes tagged with `highway=street_lamp` are rendered using a pre-defined 3D model.
-   Specialized model is supported for `lamp_mount=bent_mast` (street lamps with curved masts).
-   Lamps with bent mast are oriented automatically towards a road, but can be oriented manually using the `direction` tag.

### Benches

-   Nodes tagged with `amenity=bench` are rendered using a pre-defined 3D model.
-   The orientation of the bench can be specified using the `direction` tag (in degrees or cardinal points like N, NE, etc.).
-   The `colour` (and `material`) tag sets the colour of the bench.

### Advertising Columns

-   Nodes tagged with `advertising=column` are rendered as 3D Morris columns.
-   The height and width of the column are determined by the `height` and `width` tags.

### Chimneys

-   Point and polygon objects tagged with `man_made=chimney` are rendered as procedural 3D objects.
-   Supported shapes via the `shape` tag: `frustum` (default for points), `hyperboloid`, and `prism` (via `shape=prism` or default for polygons).
-   For hyperboloid shapes tapering can be controlled via `hyperboloid:top_rate` and `hyperboloid:middle_rate` tags.
-   The base size for point chimneys is determined by the `diameter` tag. Note that default unit for diameter is **millimeters**!

### Waste Baskets

-   Nodes tagged with `amenity=waste_basket` are rendered using a pre-defined 3D model.

### Recycling Containers

-   Nodes tagged with `amenity=recycling` (optionally with `recycling_type=container`) are rendered using a pre-defined 3D model.
-   The orientation can be specified using the `direction` tag.

### Bus Stops

-   Nodes tagged with `highway=bus_stop` with `shelter=yes` are rendered using a pre-defined 3D model of a bus shelter.
-   **Automatic Alignment:** The bus stop model automatically rotates to face the nearest road (`highway=*`, excluding footways). 
-   The model features semi-transparent glass panels and an integrated bench.

### Railway Objects

- `railway=buffer_stop`: Rendered using a specialized 3D model (metal supports with a horizontal wooden beam).
- **Automatic Alignment:** Buffer stops automatically align with the railway track they are placed on.

### Flagpoles

- Nodes tagged with `man_made=flagpole` are rendered as a procedural 3D flagpole with a mast, a gold finial, and a waving flag.
![Textured flags example: UN building, NY US](images/flags_un.png)
- The plugin knows texutures of all the national flags and some regional and commercial flags. The `flag:wikidata` tag is mainly considered, but other popular tags, like `flag:name`, `subject`, `subject:wikidata`, `country`,  `brand` are also used to select the flag texture. 
The correlation between these tags and flag texture/color is determined based on existing osm data (statistics is extracted from planet.osm).
- The `flag:colour` tag for the flag and the `colour` tag for the mast are also supported. Of course, just one color for a flag is a rough approximation, but still better than nothing at all.
- You can control the height of the object via the `height` tag. Additionnaly, you can set the diameter of the mast via the `diameter` tag. Note that default unit for diameter is **millimeters**.
- Large flagpoles often taper towards the top; this can be controlled using the `shape` tag. Supported values are `shape=frustum` and `shape=prism` (default).
- The size of the flag cloth can be controlled by the `flag:width`, `flag:height` tags. If those tags are absent, the flag cloth is scaled non-linear based on mast height. 
![Additional tags for flags](images/flagpole_tags.png)


### Water Wells

- `man_made=water_well`: Rendered as a traditional wooden well with side posts and a gable roof. 
- If some value for `pump` is present (except 'no'), it is rendered as a standpipe.
- `man_made=water_tap`: Rendered as a water column/standpipe.

### Fountains

- `amenity=fountain`: Rendered as a decorative fountain by default: a round two-tier stone basin with a jet of water in the centre.
- `amenity=fountain` + `fountain=jet_water`, `fountain=splash_pad` or `natural=water`: Rendered as a water
  jet about three metres high, without a basin. Such fountains have no stone base of their own, and a
  fountain mapped as water sits in a pond that is already painted on the ground plane.
- An area tagged `amenity=fountain` + `fountain=splash_pad` is filled with a grid of such water jets.
- **Colour:** the `colour` or `material` tag repaints the stone basin (if any); the water jet keeps its own texture.

## Memorials and Artworks

The plugin visualizes various types of memorials and artworks.

### Memorials

- `historic=memorial`: Rendered as a 3D model.
- `historic=monument`: Recognized as well, but only together with a `memorial=*` subtype; such objects use the same models as memorials.
- The `memorial=*` tag defines the subtype: `statue`, `sculpture`, `bust`, `stone`, `stele`, `obelisk`, `war_memorial` or `eternal_flame`.
- A `memorial=statue` gets a human figure on a pedestal; adding `statue=equestrian` selects a rider on a horse instead. 
- **Support:** `support=ground` draws a statue standing directly on the ground, without a pedestal.
- The `direction` tag can be used to rotate the memorial.
- **Colour:** the `colour` tag repaints the main body of the memorial — the figure, the horse, the bust or the stone; pedestals and plaques keep their own colour.

![equestrian statue](images/equestrian_statue.png)

### Wayside Crosses

- `historic=wayside_cross` or `man_made=cross`: Rendered as a 3D model.
- **Denomination Support:** The plugin distinguishes between a classic Latin cross (default) and an Orthodox cross (selected if `denomination=orthodox` is present).
- The `direction` tag can be used to rotate the cross.
- **Dynamic Scaling:** Like memorials, crosses respect the `height` tag for accurate representation.

### Artworks

- `tourism=artwork`: Rendered as a 3D model.
- The `artwork_type=*` tag defines the subtype: `statue`, `sculpture` or `installation`.
- A `artwork_type=statue` is rendered as a human figure standing on the ground; adding `statue=equestrian` selects a rider on a horse instead.
- **Support:** `support=pedestal` puts such a statue on a pedestal.
- **Colour:** the `colour` tag repaints the artwork itself; a pedestal or a base keeps its own colour.

### Dynamic Scaling

Unlike most other point objects that have fixed-size pre-defined models (like benches or street lamps), memorials and artworks are **automatically scaled** according to the `height` tag. This allows for accurate representation of both small commemorative stones and massive monuments using the same base models.

- `height`: The total height of the object. If not specified, the default model height is used.


## Wind generators (wind turbines)
Wind turbines or wind generators are rendered using a procedural model: a three-bladed rotor plus a nacelle on a tapered tower, built to match the OSM height and realistic proportions.

- **Trigger:** `power=generator` with `generator:source=wind`, or `power=generator` with `generator:method=wind_turbine`.
- **Height parameters:**
  - `height`: total height to the rotor tip; when present it drives the model, combining with `rotor:diameter` to derive `height:hub`.
  - `rotor:diameter`: rotor diameter, or if absent derived as ~0.66 x height.
  - `height:hub`: ground-to-hub height, or if absent derived from height (leaving ~0.5 x rotor diameter clearance below the rotor).
  - `min_height`: lifts the whole turbine above the ground, subtracted from height and height:hub.
- **Color**:  the `colour` tag is respected, the whole model uses it: hub, rotor and nacelle.
- **Rotor phase** is randomized per object. 
- **Pitfalls:** the hub height tag is [height:hub](https://taginfo.openstreetmap.org/keys/height%3Ahub) (not hub:height as one might expect). 
- **Limitations:** a single pre-made rotor and nacelle model. No animations yet!

![wind generator](images/wind_generator_tags.png)
<!-- DIAMETER??? -->
### Automatic Sizing and Model Database:
- If `height` and/or `rotor:diameter` are not tagged, but `manufacturer` and `model` are (e.g. *manufacturer=Enercon* + *model=E-101*), the missing values are inferred from a statistics 
database built from global OSM data. Realistic turbines are produced without extra tagging (an Enercon E-101 renders at its real typical 135 m hub height and 101 m rotor diameter).
- You can check known models here: [turbine_models.md](turbine_models.md)

## Communication masts

Node objects tagged as communication masts are rendered with a procedural model: telescopic tube mast with an antenna head on top. 

- **Trigger:** `man_made=mast` **and** `tower:type=communication`.
- **Height:** The model respects height (+ min_height); mast body scales accordingly.
- **Color**:  the `colour` tag is respected, the whole model uses it.
- **Limitations:** one antenna model.
<!-- DIAMETER??? -->

## Power Infrastructure

The plugin provides 3D visualization for electrical power networks.

![power lines](images/power_lines.png)

### Power Lines

- Objects tagged with `power=line` or `power=minor_line` are rendered as 3D wires.
- **Realistic Catenary:** Wires are modeled with a realistic parabolic sag (catenary curve).
- **Multi-Wire Support:** The renderer automatically assigns the number of parallel wires based on the voltage and importance:
    - High-voltage lines (`power=line`) feature 5 parallel wires, including a lightning protection wire at the very top of the tower.
    - Minor lines (`power=minor_line`) are rendered with 2 parallel wires.
- **Limitations:** Tags for cables, circuits or voltage are NOT respected yet. 

### Power Supports

- Nodes tagged with `power=tower` or `power=pole` are rendered as 3D structures.
- **Automatic Alignment:** Supports automatically rotate to align with the direction of the connected power lines.
- **Lattice vs Solid Structures:** The plugin distinguishes between lattice structures (`structure=lattice` or default for `power=tower`) and solid/tubular structures (`structure=solid` or `structure=tubular`), applying the appropriate 3D model for each type.
- **Traverses (Cross-arms):** Towers are equipped with traverses of varying widths. Wires are precisely attached to the tips of these arms. On sharp turns, the traverses automatically reorient to prevent wire crossing.


## Natural Features

The plugin renders some natural features to provide more context to the 3D scene.

### Trees

-   Nodes tagged with `natural=tree` are rendered as 3D models.
-   The rendering uses a simple "billboard" or "cross-plane" technique with a tree texture.
![Trees](images/tree_tags.png)
-   The `height` tag can be used to specify the height of the tree. If not present, a default height is used.
-   The `diameter_crown` is respected and affects both folliage diameter and estimated height.
-   The `circumference` tag does not have direct effect on the trunk diameter, but is used to estimate tree height. 
-   The `leaf_type` tag can be used to select a specific "type" of tree. Supported values are `broadleaved`, `needleleaved` and `palm`.
![Trees](images/trees.png)
-   The plugin includes a built-in database of tree species. If the `species` or `genus` tag is present, the plugin automatically infers the `leaf_type` (`broadleaved`, `needleleaved` or `palm`). 
-   The tree species database contains approximately [2000 tree species names](tree_species.md) with their corresponding `leaf_type` value.  The data is collected from the OSM statistics, the [OSM Wiki: List of Species](https://wiki.openstreetmap.org/wiki/Tag:natural%3Dtree/List_of_Species) and verified against Kew's [WCVP](https://powo.science.kew.org/) (the checklist POWO shows). The species database is updated from time to time, when a new version of the plugin is released.
-   If there is nothing to infer from (no `leaf_type`, no `species`, no `genus`), the plugin falls back to geography: for every 5°×5° grid cell it knows the mix of leaf types of the trees actually mapped there, and each tree picks its type from that mix. A forest therefore stays mixed instead of every tree looking the same, and the defaults follow the real world — conifers in the taiga, palms in the tropics. These spatial defaults can be seen in the [world map of leaf types](map_leaf_types.png).
-   For [several dozens of species](seedthree_coverage.md) — including the most common European street trees and North American species — the `species` tag selects a dedicated texture with a species-specific silhouette (generated with [SeedThree](https://github.com/SkyeShark/SeedThree)). 
-   **Validation:** The JOSM validator alerts the user if an unknown or misspelled `species` or `genus` tag is used, helping to maintain data quality in OSM.

### Shrubs and Bushes

-   Nodes tagged with `natural=shrub` are rendered as 3D billboard models.
-   By default, they are rendered as flowering rose bushes.
-   The `height` tag can be used to specify the height. If not present, a default height of **1.5 meters** is used.

### Forests

-   Areas tagged with `natural=wood` or `landuse=forest` are automatically populated with 3D tree models.
-   **Density Control:** The density of trees can be adjusted in the plugin preferences using the "Forest density" slider.
-   Areas tagged with `natural=scrub` are populated the same way, but with **bushes** instead of trees. Bushes are placed closer to each other because they are much smaller; the same "Forest density" slider controls them.



## Ground Plane

The ground plane in the 3D window provides geographical context with "flat" objects: roads, rivers, grassland e.t.c. It supports two main modes:

- **Satellite Imagery:** Loads satellite tiles activated in the main JOSM window. Currently only TMS (Tile Map Service) tiles are supported.
- **UrbanEye3D own 2D style:** Renders a 2D map on-the-fly based on loaded OSM data using the plugin's built-in MapCSS styles .

### Controlling the Ground Plane

By default, the 3D window attempts to use the topmost visible satellite layer from the JOSM main window. If no satellite layers are visible, it falls back to own 2D rendering.

You can control this behavior independently:

- **Keyboard Shortcut `SHIFT+E`:** Toggles satellite imagery on and off in the 3D window.
- **Preferences:** A checkbox "Use satellite imagery for ground plane" is available in the plugin settings.

This feature is particularly useful if you want to see satellite imagery in the main JOSM window for editing while seing the end result in the 3D view.


### Sport Pitch Markings

The plugin renders certain objects directly on the ground texture that are difficult to represent with standard MapCSS, such as sport pitch markings.

For objects tagged with `leisure=pitch`, the plugin automatically renders characteristic professional markings based on the `sport` tag.

- `sport=soccer`: Renders FIFA-standard soccer pitch markings.
- `sport=tennis`: Renders professional tennis court markings.
- `sport=volleyball`: Renders FIVB-standard volleyball court markings.
- `sport=badminton`: Renders professional badminton court markings.
- `sport=futsal`: Renders professional futsal markings.


![pitches with markings](images/leisure_pitch.png)
![pitches with markings](images/leisure_pitch1.jpg)

**Automatic Scaling:**
- The markings are automatically aligned along the longest side of the pitch.
- For smaller training grounds or school pitches, the markings are proportionally scaled down to fit within the available space.

## Units of Mesure

Dimension tags that accept a number (`height`, `min_height`, `diameter`, `width` ...) may carry an explicit unit suffix:

- **Metric:** *m*, *meter*, *meters*, *cm*, *mm*.
- **Imperial:** *ft*, *foot*, *feet*, *'*, *in*, *inch*, *inches*, *"*.
- **Combined feet & inches:** *10' 5"* or *10ft 5in*.

All such values are converted to metres before rendering. 
A value **without** a unit keeps its traditional meaning: a bare `diameter` is interpreted as **millimetres** (the OSM convention), while every other dimension is assumed to be in metres.


---

The Urban Eye is watching you!  

<img src="images/pic2.jpg" alt="Urban Eye" width="250px" />
