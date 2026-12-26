# Development History

### Dec 26, 2026

* A water tap mapped as `man_made=water_tap` is now shown as a 3D water column, the same model already used for drinking water points and pumped wells.

### Dec 23, 2026

* A splash pad mapped as an area (`amenity=fountain` + `fountain=splash_pad`) is now shown as a grid of water jets filling the whole area. In the 2D ground style such an area is also painted with a pale blue fill to stand out from the surrounding ground.

### Dec 20, 2026

* Support for fountains (`amenity=fountain`) has been added. A fountain is drawn as a decorative one by default: a round two-tier
  stone basin with a jet of water rising from the centre. The stone can be recoloured with the `colour`
  or `material` tags, while the water jet keeps its own texture. <br />
  ![fountain](docs/images/model_previews/fountain.png) ![fountain jet](src/main/resources/models/fountain_jet.png)
* A fountain without a stone basin of its own is now drawn as a water jet only, about three metres high.
  This covers `amenity=fountain` tagged `fountain=jet_water` or `fountain=splash_pad`, and a fountain mapped
  as water itself (`natural=water`), where the pond and its surface already come from the ground style, so
  the bare spray is all such a fountain adds to the scene. <br />
  

### Dec 19, 2026

* Support for eternal flames (`memorial=eternal_flame`) has been added.  Such an object is drawn as a
  five-pointed star plate set into the ground with a flame rising out of its centre. The `colour` tag paints the star;
  the flame keeps its own colours, since it is drawn from a texture. The subtype also works for `historic=monument`. <br />
  ![eternal flame](docs/images/model_previews/memorial_eternal_flame.png)

## Version 2.11.1 (Dec 18, 2026)

### Dec 18, 2026

* Fixed a bug where a building (building part) with degenerate walls (`height` - `min_height` = `roof:height`) could,
  in certain cases, cause the scene to freeze. Now building parts standing on columns or above a passage always appear as expected.

### Dec 17, 2026

* The `support` tag now chooses whether a statue stands on a pedestal. A memorial statue is drawn on
  a pedestal by default, and `support=ground` takes the pedestal away; an artwork statue stands on the
  ground by default, and `support=pedestal` adds one. This works for both the human figure and the
  equestrian model, for `historic=memorial`, `historic=monument` and `tourism=artwork` alike, so the
  same two shapes serve statues mapped with or without a base.
* Busts and memorial stones can be recoloured now. The `colour` tag paints the bust itself and the
  stone body, while the pedestal under a bust and the plaque on a stone keep their usual colour.
  Before, both were always drawn in their model colours.

### Dec 16, 2026

* Rendering of `tourism=artwork` improved. A statue (`artwork_type=statue`) is now rendered as a human figure, and
  one tagged `statue=equestrian` as a rider on a horse — both without a pedestal, unlike the memorial
  models, which keep theirs. Sculptures and installations still use the abstract shape. Both new
  models follow the `direction` tag, and can be resized and recoloured. <br />
  ![statue_human.png](docs/images/model_previews/statue_human.png)
  ![statue_equestrian.png](docs/images/model_previews/statue_equestrian.png)
* Statues are recoloured correctly now. The `colour` tag paints the figure, the horse or the sculpture
  itself, while the pedestal stays stone-grey. Before, the tag was ignored for statues tagged
  `historic=memorial`, and where it did work it could paint the pedestal instead of the artwork.

### Dec 15, 2026

* Point gates (`barrier=gate`, `lift_gate`, `wicket_gate`) no longer stick out of a short piece of
  fence or wall. A gate now never reaches further than the neighbouring nodes of the barrier way it
  belongs to: on a densely mapped or heavily segmented barrier the gate is narrowed to fit, while its
  height stays as before. The gap cut in the fence matches the narrowed gate, so no wall fragment is
  left growing through the gate leaves.
* If a gate stands on a road and that road has a `width` tag, the gate becomes as wide as the road.
  Previously gates were always drawn at the width of the model. Height is unaffected.
* Scrub is scrub now: areas tagged `natural=scrub` are filled with 3D bushes instead of staying flat.
  Like forests, they follow the "Forest density" setting, but the bushes are placed closer to each
  other, because a bush is much smaller than a tree.
  
## Version 2.11.0 (Dec 13, 2026)   

### Dec 12, 2026

* As is well known, there is no such thing as a flying building. Nevertheless, the `building=roof` tag deserves special handling. 
Now, if such a building has no parts, a canopy consisting of a roof supported by pillars is created.

![building=roof](docs/images/building_roof.png)

### Dec 11, 2026

* Two new memorial models arrived. `memorial=statue` is now rendered as a full figure on a pedestal
  instead of reusing the bust, and a statue tagged `statue=equestrian` gets a dedicated model of a
  rider on a horse. Like the other memorials, both follow the `direction` tag and grow or shrink
  with the mapped `height`. Statues tagged `historic=monument` are rendered with these models too. <br /> ![equestrian_statue.png](docs/images/equestrian_statue.png)
* **Would you like to contribute?** The [equestrian statue](src/main/resources/models/memorial_equestrian_statue.obj) 
  could use some improvement — I don’t think  I quite got the rider’s legs right. 
  If you know Blender, your help would be very welcome.


### Dec 5, 2026

* Selecting objects in the 3D window now works the way it does in the JOSM map. A plain click still
  selects just the clicked object; **Shift+click adds** it to the selection instead of replacing the
  selection, and **Ctrl+click switches** the clicked object in or out while everything else stays
  selected. Several building parts can be selected together now.
* Each species-specific tree now comes in four baked textures instead of four unrelated individuals:
  two trees (seed 1 and seed 2), each of them both in leaf and **leafless**, so the bare winter
  silhouette of the very same tree is available. The 3D view still draws the first one; the other
  three, both leafless ones included, are baked, documented and shipped with their provenance, so
  the seasonal look and per-tree variety are one step away. All 38 species were re-baked with the
  current SeedThree generator.

### Dec 4, 2026

* Tree textures from SeedThree are baked now with realistic light: a low sun with shadows, so
  leaves shade each other: a crown is lit from above, in shade at the base and varied
  across its surface. 

### Dec 3, 2026

* The pipeline that builds the plugin's tree species database works again. Plants of the World Online, which
  was used to validate OSM species name, now refuses scripts behind a bot wall. So this stage of the pipeline 
  has been rewritten: the POWO species DB (**WCVP (World Checklist of Vascular Plants)**)
  is now downloaded and processed offline. 


### Dec 1, 2026

* The species-specific tree textures nearly doubled: from 20 to **38** species. The
  [SeedThree](https://github.com/SkyeShark/SeedThree) library grew a set of European street trees —
  Norway maple, English oak, small-leaved and common limes, horse-chestnut, ash, walnut and more —
  so now **all ten most-mapped tree species in OSM have their own texture**. 
  The coverage percentage [increased from 3.9% to 41.2%](docs/seedthree_coverage.md).
* Provenance and licensing of pipeline-generated textures became automatic: a `provenance.csv`
  shipped next to the textures records source, license and bake details of every file, and the asset
  audit reads it — adding a species no longer requires hand-maintained lists.
* Tree textures now stand on the ground properly: SeedThree's procedural models of some species
  (Douglas fir, juniper, walnut…) let branches and leaves hang below the ground line, which left the
  billboards floating or sprouting foliage under the ground. The pipeline now cuts every texture's
  bottom edge exactly at the ground line, so a tree's base always sits on the ground in the 3D view.

## Version 2.10.0 (Nov 28, 2026)  

## Nov 26, 2026

* After the successful proof of concept (see Nov 25), **SeedThree library** has been integrated into the data pipeline, and the
  plugin gained **twenty new tree textures**, each applied to the corresponding species via the `species=` tag. The number of 
  tree textures grows almost eightfold — from 3 to 23 — which should visibly increase the  diversity of trees rendered in the plugin.
* There is now a [coverage report](docs/seedthree_coverage.md) where one can see for which species specific textures
  exist and view their thumbnails. 
    *   **Unfortunately:** while the plugin knows about 2000 tree species, there are only these
        20 textures so far, and they are not the most popular species in OSM — all twenty SeedThree presets are North
        American species, the top-10 most-mapped European species are covered by nothing, and the first covered species
        sits at rank 26 by popularity.
    *   Growing that list is a contribution to [SeedThree](https://github.com/SkyeShark/SeedThree) itself: species presets
        are authored upstream, without touching any engine code. I very much hope the OSM community — which knows these
        trees better than anyone — can help with it.

  ![SeedThree_trees](docs/images/SeedThree_trees.png)

## Nov 25, 2026

* Started work on procedural tree textures. The generator we chose is [SeedThree](https://github.com/SkyeShark/SeedThree) —
  one of the few existing open-source libraries for procedural tree generation, and one of the few alive ones (last commit about two
  months ago, 121 stars on GitHub as of that date). It is MIT-licensed, which is compatible with the GNU GPL 3 under which
  this plugin is distributed. 
    * Its key advantage for us: it ships **twenty finished tree models matched to biological
  species** — real Latin binomials, exactly the names we have in the OSM `species=` tag — rather than yet another
  generic "an oak, roughly".
    * Its drawback: SeedThree is written in JavaScript, not Java. Embedding it into the plugin is out of the question, so
  generation of tree models on the fly is out of the question too — for now. Instead we will call it from our
  pre-release data pipeline to produce pre-baked tree textures, the same way that pipeline prepares flag textures and
  other data the plugin ships with.
    * The technical part turned out easy: SeedThree already offers a headless API and a render-to-texture bake that yields
  transparent, aspect-correct rasters of a chosen size — **no upstream patches are required**. The proof of concept
  happened, and the generated textures look attractive; the full design and decisions are in the
  [plan](docs/dev/SEEDTHREE_TREE_TEXTURES_PLAN.md).
  
  | redMaple, seed 7 — 463×512 | redMaple, seed 7, side view — 463×512 | douglasFir, seed 3 — 338×512 |
  |---|---|---|
  |![redMaple seed 7 front](docs/dev/tree_billboards_samples/redMaple-seed7-front.png) | ![redMaple seed 7 side](docs/dev/tree_billboards_samples/redMaple-seed7-side.png) | ![douglasFir seed 3 front](docs/dev/tree_billboards_samples/douglasFir-seed3-front.png) |

## Nov 23, 2026

* Passages through a building no longer all become the same height. Each one is now as tall as its own  tags say.
* Passages that cross one another inside a building, and a road mapped as several ways in a row, still share the tallest
  of their heights, so their ceilings stay one surface and the building stays watertight.

## Nov 22, 2026

* A way tagged `tunnel=building_passage` now cuts a  rectangular-shaped passage through the buildings it crosses, and real geometry is created.
    * The width follows the `width` tag or the kind of the way (a footway gets a narrow opening, and residental road gets a wider one),
    * The height follows `height`, `maxheight`, `maxheight:physical` and `tunnel:height` tags. By default the height of the first floor is used. 
  
  ![building passage](docs/images/building_passage.png)

## Version 2.9.3 (Nov 22, 2026)

## Nov 21, 2026

* The algorithm for the double-sloped roofs (`roof:shape=quadruple_saltbox` and `mansard`) has been corrected.
    * **The problem:** we want the lower tier of such a roof to be built with a fixed slope, and with a fixed slope not every roof height is attainable —
      the attainable height is limited by that very angle. If the height required by `roof:height` is greater than the attainable one,
      the upper tier — flat in the case of `quadruple_saltbox`, sloped in the case of `mansard` — cannot be built anymore.
      That is what happened on narrow outlines (roughly less than six meters across): the building was left with a flat roof instead of the requested one.
    * **The solution:** the attainable height is found first, with the very same straight skeleton algorithm, and if it is smaller than the required one,
      for roof contruction purposes we take exactly it. The result is that up to a certain roof height — which depends on the width of the base — the lower tier is built with a fixed 67.5° slope, and past that height the whole roof is scaled up instead: the roof gets steeper, but the height is not limited anymore,
      and the upper tier is always constructed.

## Nov 20, 2026

* Fixed a bug where a building outline was rendered as a massing model covering its own parts, when those parts (incorrectly, of course)
  are members of two `type=building` relations with different outlines. A building part cannot have more than one parent building,
  so in this case the relations are not taken into account at all and the geometric check is performed. The validator acts the same way.

## Nov 19, 2026

* The plugin now speaks Spanish: the 3D window dialogs, the settings panel, the actions with their keyboard shortcuts, and the messages of the built-in
  validator are shown in Spanish (`es`) for users whose JOSM works in Spanish.
    * The translation came from the community — many thanks to Pedro Flores ([PR #86](https://github.com/Zkir/UrbanEye3D/pull/86)) — and it is complete:
      52 of 52 messages.
    * As for every other language, its coverage is tracked in the [translation status](docs/translation-status.md) report and verified by an autotest,
      so a newly added message cannot silently stay untranslated in Spanish.

## Version 2.9.2 (Nov 16, 2026)

## Nov 15, 2026

* The report of this project on [taginfo](https://taginfo.openstreetmap.org/projects/urbaneye3d#tags) has been updated substantially.
  Such reports help OSM users and editors understand which tags a project uses, and roughly how it uses them.

    * The report grew from 248 to 384 entries, because the tags of the plugin's own map style for the ground plane are now reported as well.
  Nine new tag keys appeared (`aerialway`, `aeroway`, `bridge`, `disused`, `lock`, `parking`, `religion`, `service`, `waterway`),
  and 136 new tag values (`landuse=*`, `natural=*`, `railway=*`, `amenity=*`, `waterway=*`, `barrier=*` and others).

### Nov 14, 2026

* Buildings tagged `roof:shape=double_gabled` now get a pitched roof instead of a flat one: such a roof is rendered like an ordinary `gabled` roof. 
It's not a full support for the `roof:shape=double_gabled` tag, but better then nothing. The `roof:direction` tag does not influence it, because the meaning of that tag for such roof is not defined.


## Version 2.9.1 (Nov 10, 2026)

### Nov 8, 2026

* The plugin now supports **relations with type=building**. 
    * As [described in the OSM wiki](https://wiki.openstreetmap.org/wiki/Relation:building), 
they are used to match buildings with their parts. In the ordinary case, when building projections onto the ground do not overlap, a type=building
relation is not really necessary: part-to-building belonging is determined geometrically and works well.

    * Nevertheless, complex cases are theoretically possible—for example, when one building overhangs another, or when a building outline is drawn
along the footprint than as the building’s projection (mappers sometimes do this when a building has overhanging parts). In such cases, 
a `type=building` relation can help: it resolves the ambiguity of which building a given part belongs to.

    * [Issue #82](https://github.com/Zkir/UrbanEye3D/issues/82), which led us here, has now been fixed. 
When overlapping outlines are resolved only geometrically, parts may be assigned to the first
matching outline, while the other outline remains without parts and is rendered as a separate volume—which is incorrect.
A `type=building` relation removes this ambiguity by explicitly linking each part to its outline.

    * The plugin’s built-in validator follows the same rules. As a result,  it does not report false positives: parts that are explicitly linked to their outline
via a `type=building` relation are no longer reported as orphaned, and outlines are no longer reported as not fully covered by parts when the relation correctly assigns those parts.


### Nov 5, 2026
* Fixed a 3D view freeze related to roofs built on the straight skeleton: hipped, gabled, mansard, pyramidal
  roofs and their variants. 
  * **The bug:** huge outlines (e.g. 900+ vertices in the "Trading Rows" building on Red Square)
  made the roof algorithm compute essentially forever, and the 3D scene stopped reacting to edits at all - buildings stopped following vertex
  moves, although the ground plane kept repainting. 
  * **The fix:** before building the roof, the outline complexity is
  checked; only over-complex outlines are simplified, just enough for the algorithm to run fast (ordinary
  buildings keep their drawn geometry), and the skeleton computation always runs under a time limit and is
  interrupted if exceeded. A building that cannot be handled this way degrades to a flat roof. In every case
  the 3D scene keeps updating.
  
  ![market_hall.png](docs/images/market_hall.png)<br />
  *Left: original building with a flat roof. Right: the same building with simplified outline and the hipped roof.*

### Nov 1, 2026
* Drawing of ground plane imagery refactored: `GroundTile` and `GroundPlane` classes have been decoupled from OpenGL. The single owner of GL texture is `TextureManager`.
Hopefully it addresses the [Issue #72](https://github.com/Zkir/UrbanEye3D/issues/72). At least I cannot reproduce it so easily now.

### Oct 31, 2026
* Implemented offscreen 3D rendering test (`RendererTest`) using JOGL `GLOffscreenAutoDrawable` based on `city_center.osm`.
The test renders the scene offscreen, saves the result to `target/test-output/rendering/city_center_render.png`, 
and verifies that the output contains a rich 3D scene (asserting >100 unique colors). 
This provides reliable visual regression protection for the transition to modern OpenGL.

## Version 2.9.0 (Oct 30, 2026)

### Oct 27, 2026
* Implemented some support for `roof:shape=gambrel` and `roof:shape=double_saltbox` on outlines with holes.
Those roof shapes are rendered as a `mansard` and a `quadruple_saltbox` respectively. Since those shapes are related (have common vertical profile), results are pretty good, nobody will ever notice the difference.

### Oct 26, 2026
* Units of measure (both metric and imperial) are now respected in dimension tags (height, roof:height, diameter, width e.t.c.). 
The following units are supported: 
    * `m`, `cm`, `mm`
	*  `ft`, `foot`, `feet`, `'`, `in`, `inch`, `inches`, `"`

Examples:
* `height=18m`, `width=10 ft`, `roof:height=9'4"`

Values without a unit are interpreted exactly as before: as meters, with the single exception of a `diameter` tag, which stays in millimeters per OSM convention.

### Oct 25, 2026
* `roof:shape=mansard` is now supported for buildings with arbitrary outlines (even non-convex/with holes), not only quadrangular ones. <br />
![roof_mansard](docs/images/roof_mansard-nonconvex.png)

Two new saltbox variants are supported:
* `roof:shape=double_saltbox` — a symmetrical roof with two slopes on each side and a flat top. <br />
![double saltbox](docs/images/roof_double_saltbox.png)
* `roof:shape=quadruple_saltbox` — the same idea extended to all four sides (a flat-topped hipped roof); works for arbitrary building outlines. <br />
![quadruple saltbox](docs/images/roof_quadruple_saltbox.png)	

### Oct 19, 2026
* `roof:shape=side_hipped` is now supported for buildings with complex (non-convex) outlines, not only quadrangular ones.
Not very practical, but allows to model semin-detached houses like this: 
![roof_side_hipped-nonconvex](docs/images/roof_side_hipped-nonconvex.png)

### Oct 15, 2026
Two new enhancements: 
* Completely new algorithm for `roof:shape=gabbled`: gabled roof is created from hipped roof by 
verticalizing the triangular faces. This allows more natural roof shapes, which are not easily achivable with parts!
![roof_gabled-new-nonconvex](docs/images/roof_gabled-new-nonconvex.png)
![roof_gabled-new-nonconvex-2](docs/images/roof_gabled-new-nonconvex-2.png)

* `roof:shape=hipped` is now supported for building outlines with holes. 
![roof_hipped_with-holes](docs/images/roof_hipped_with-holes.png)

It was found out that the camp-skeleton lib is quite glitchy on non-convex polygons/polygons with holes.
Since we cannot change anything there, some post-factum corrections to geometry were implemented.

### Oct 13, 2026
* Fixed a minor bug in the data pipeline that was keeping some national and regional flags out of the plugin’s database, so they’re now available as new flag textures.

### Oct 7, 2026
* The `location=roof` tag is now supported for node objects. The objects standing on a roof (chimneys, flagpoles, trees, etc.) are now placed on the roof of the building below them. 
If the object has no `min_height`, the plugin takes the height of the roof surface at that point and uses it as `min_height`, so such objects no longer sink into the building.
For sloped roofs the object follows the roof surface, and for buildings with multiple building parts it stands on the highest surface.

## Version 2.8.1 (Oct 16, 2026)

### Oct 15, 2026
* New menu item is added to open the current scene in the Felis Editor on web

![FelisEditor](docs/images/FelisEditor.png)

### Oct 6, 2026
* The spatial vegetation statistics that the plugin uses to guess a tree's type where OSM has no `leaf_type`/`species` tags are now drawn as a world map: [map_leaf_types.png](docs/map_leaf_types.png). 
Every 5°×5° cell is coloured by the mix of broadleaved, needleleaved, palm and leafless trees actually mapped in that area — the same mix the plugin draws from when it renders a tree without tags. 
Wrong defaults, if any (palms in the taiga, say) become visible at a glance. 
* Documented the geographic fallback for tree types in [features.md](docs/features.md#trees).

![OpenStreetMap leaf_type by 5°×5° grid cells](docs/map_leaf_types.png)

## Version 2.8.0 (Oct 5, 2026)

### Oct 2, 2026
* Wind turbines now size themselves correctly even when only `manufacturer` and `model` are tagged. The plugin infers realistic `height` and `rotor:diameter` from a statistics database built from global OSM data (e.g. an Enercon E-101 renders at its real ~135 m hub height and ~101 m rotor), so turbines look right without extra tagging.
* The flag and wind-turbine inference now share one common statistical rule engine, and the two flag rules files were consolidated into a single one.

### Sep 29, 2026
* Wind turbines and communication masts described in the [features.md](docs/features.md#wind-generators-wind-turbines).

### Sep 28, 2026
* Support for additional tags for `man_made=flagpole`: `flag:width` and `flag:height`
* Proper aspect ratio for Switzerland, Nepal and Vatican flags
* Documentation ([features.md](docs/features.md#flagpoles)) for flagpoles updated

### Sep 23, 2026
* Fixed a bug with `roof:direction`  for `roof:shape=saltbox` (asymmetrical).

### Sep 17, 2026

* Added `man_made=mast` as a procedural object; antenna modeled with new `mast_antenna.mtl`/`.obj`.

### Sep 15, 2026
* Data-pipeline reorganization: analysis helpers moved/renamed for a clearer layout.
* Big refactoring: roof  meshers moved under `meshers/s3db`; street furniture  meshers consolidated into `meshers/custom`; 

### Sep 15, 2026
* Created documentation for assets.mapcss file, see [docs/asset_mapcss_manual.md](docs/asset_mapcss_manual.md)

### Sep 12, 2026
* Implemented procedural model for wind generators. 
* Statistics for wind generators is added to the data pipeline


## Version 2.7.1 (Sep 18, 2026)

* Translations were added back into the packaged jar  

## Version 2.7.0 (Sep 11, 2026)

* **Textured flags**
    * Textured flags are introduced. The `flag:wikidata` tag is mainly considered, but other popular tags, like `flag:name`, `subject`, `subject:wikidata`, `country`,  `brand` are also used to select texture.

    * For a flag to appear in the plugin, three things are required:
        * The flag must be represented by a Wikidata item (for example: https://www.wikidata.org/wiki/Q172446)
        * That wikidata item must contain an SVG image of the flag in the `P18 image` property.
        * The flag must be tagged with the `flag:wikidata` tag at least five times in OSM (in this example, `flag:wikidata=Q172446`).

*   **Advertising flags**
    *   For advertising flags (`man_made=flagpole` + `flag:type=advertising`), a vertical format is used, if no specific texture is found

* **New Objects**
    * **Street Cabinet:** The `man_made=street_cabinet` tag is supported via a procedural model. The `width`, `length` and `height` tags are respected.

    * **Wicket Gate:** The `barrier=wicket_gate` tag is rendered as a smaller gate or door for pedestrians. 

* The `diameter_crown` Tag for Trees. 
    * The `diameter_crown` key is quite popular ([730K occurences](https://taginfo.openstreetmap.org/keys/diameter_crown#chronology) in the OSM database), and has been gaining popularity in the recent months, so the plugin now supports it.  Tree models are scaled according to the tag value.

* Improved support of `colour` and `material` for pre-made models. If `colour` and `material` tags are specified, the main colour of the model is set accordingly, even if the model is specified by OBJ/MTL file. NOTE: implemented not for all models. 

* Support of `natural=shrubbery` in the 2D style. `natural=shrubbery` is considered to be a synonym of the `natural=scrub` tag.



## Version 2.6.0 (Aug 21, 2026)

1. Gates in linear barriers (nobody has done that yet!) 
2. Power lines and power towers!
3. Chimneys, frustum or truncated cone shape.
3. Various new street objects! Most popular tags supported!
4. Anti-aliasing! Everything looks much better!
	

### Gates in Walls and Fences	

Support for gates and entrances in linear barriers has been added. As far as I know, no one has done it yet! :)

Not only dedicated models have been created for `barrier=gate` and `barrier=lift_gate`, but, if they are part of linear barrier, like wall or fence, suitable physical gap is created, to give space for the gate model.

![barrier=gate](docs/images/barrier_gate_small.png)

*   **New 3D Models:** `barrier=gate` (swinging double-leaf gate) and `barrier=lift_gate` (boom barrier).
*   **Entrances**: `barrier=entrance` has no model, but just creates gap (entrance). The `width` and `maxwidth:physical` tags are respected for `barrier=entrance`.
*   **Correct orientation:** Gates are automatically oriented along parent barrier, or across the road (`barrier=lift_gate` very often free-standing)
	

### Power Lines and Power Towers	

Power lines (`power=line`, `power=minor_line`) and their supports are now rendered in 3D.

![power lines](docs/images/power_lines.png)

*   **Power Wires:** Wires are modeled with realistic parabolic sagging. Large towers now feature 5 parallel wires (including a lightning protection wire at the top), while standard poles have 2 parallel wires.
*   **Power Tower and Pole Models:**
    *    Introduced detailed 3D models for `power=tower` and `power=pole` equipped with traverses (cross-arms) of varying widths.
    *    Both solid/tubular and lattice power towers are supported (Yes, we distinguish between `structure=solid` and `structure=lattice`)
	*    Towers automatically rotate to align with the line direction. Wires are precisely attached to the tips of the cross-arms, maintaining correct geometry even on sharp turns.
*   **Visual Fidelity:** Wires dynamically adjust their thickness as the camera moves, remaining visible but proportional. Aerial perspective makes wires progressively transparent in the distance, blending into the horizon; the effect uses quadratic fading and an effective visibility range of 2000 m for a stronger sense of depth.



### Chimneys

*   **Chimney:** Added procedural 3D generation for `man_made=chimney`, for both nodes and polygons 
    *   Point chimneys feature a 12-sided circular base and an automatic 50% tapering at the top, providing a realistic industrial look.
    *   Both node and polygon chimneys respect the `shape` tag (`frustum`, `hyperboloid`, `prism`).
	
![chimneys](docs/images/man_made_chimney.png)	

### New Street Objects	

A lot of new street objects has been added, using both pre-made and procedurial models. 

![New street objects 2.6.0](docs/images/street_objects_260.png)
	
*   **Street lamp with bent mast:** `highway=street_lamp` + `lamp_mount=bent_mast`. The model is 6.5 meters high and follows modern urban lighting designs.
	
*   **Memorials:** Different types of `historic=memorial` (`memorial=bust`, `memorial=obelisk`, `memorial=stone` and `memorial=stele` even `memorial=stolperstein`) are supported. `memorial=statue` uses the same model as `memorial=bust`. It is not that easy to create a convincing low poly statue! 

*   **Artworks:** Different types of 'tourism=artwork' have been added. `artwork_type=statue`, `artwork_type=sculpture`, `artwork_type=installation` are rendered with the same abstract Sculpture model.

*   **Flagpole:** `man_made=flagpole`. **Procedural** generation for `man_made=flagpole` has beed added. The model features an 8-sided mast, a golden finial, and a waving flag with a natural 20-degree downward tilt.
    *   **Advantages over pre-made model:** 
        *   **Better Scaling:** Unlike static OBJ models, the procedural generator supports both `height` and `diameter` tags. It "grows" the mast to the exact height while maintaining proper proportions for the flag and finial—an impossible feat with simple uniform or axis-specific scaling of a 3D file.
        *   **Dynamic Styling:** The procedural approach enables seamless multi-material coloring, respecting `colour` for the mast and `flag:colour` for the fabric.
        *   **No Clones:** Randomized procedural generation ensures that each flagpole has a unique flutter phase, preventing repetitive "stamped" visuals and making groups of flags look dynamic and alive.
    *   **Data-Driven Color Inference:** Developed a **Maximum Likelihood inference** that predicts flag colors based on other tags (`flag:name`, `subject`, `country`, `wikidata`). It uses a pre-calculated statistical database (`flag_rules.json`) to provide highly accurate defaults when explicit color tags are missing.
    *   **Realistic Wind Flutter:** The flag geometry uses dual-axis sine-wave displacement with realistic damping at the mast. A uniform global wind direction ensures physical consistency across the scene, while individual phase offsets provide visual variety.
	
*   **Street Standpipe:** `amenity=drinking_water`. Actually, `amenity=drinking_water` could be of different designs. Currently, a blue standpipe model, type popular in former USSR, has been implemented.	
*   **Water Well:** `man_made=water_well`. Models for classic water well, featuring a wooden base, side posts, a winch, and a gable roof has been added. 
    *   Wells with pump (`pump=yes`) are rather rendered as a standpipe.
*   **Wayside Cross:** `historic=wayside_cross` and `man_made=cross`
    *   Added 3D models for : a classic Latin cross and an Orthodox cross (with titulus and slanted suppedaneum). The system automatically selects the Orthodox model when `denomination=orthodox` is present.	

*   **Traffic Calming:** `traffic_calming=bump` and `traffic_calming=hump`
    *   **Speed Bump & Hump:** Implemented 3D models for `traffic_calming=bump` and `traffic_calming=hump`, both featuring alternating black and white asphalt markings.
    *   **Automatic Alignment:** Configured both types to automatically align perpendicular to the parent road! 
	
*   **Block and bollard  Barriers:**  `barrier=block` (concrete rectangular blocks) and barrier=bollard` (red-white striped posts)
	
*   **Buffer Stop:** `railway=buffer_stop`. Oriented automatically to be aligned with parent railway.
*   **Picnic Table:** `leisure=picnic_table`. Just a very simple 3D model 
*   **Bicycle parking:** `amenity=bicycle_parking`. A single model, no variations.
	

### Anti-aliasing
*   **Enabled Anti-aliasing:** Implemented MSAA 4x support in the 3D renderer. This significantly improves visual quality by smoothing jagged edges on buildings, power towers, and other objects, providing a much cleaner look for the 3D scene.

	
### Ground plane (2D) Rendering Enhancements	
*   **Spring and manholes:**  `natural=spring` (blue circles) and `man_made=manhole` (small black dots) are now rendered.
*   **Turning Circle:** Added MapCSS support for `highway=turning_circle`. These are now rendered as filled asphalt-colored circles.
*   **Futsal Pitch Markings:** Added support for FIFA-standard futsal markings for `leisure=pitch` + `sport=futsal`.
	
### Miscellaneous Enhancements

*   **Automated Data Pipeline:**
    *   Updated the `misc` processing pipeline to automatically extract [**flag color statistics**](src/main/resources/data/flag_rules.json) from global OSM data and generate the inference rule-set used by the plugin to colorise flags.
	* Two new reports created for supported and missing (not yet supported) tags for node objects.
	    *  [Popular Missing Tags](docs/dev/popular_missing_tags.md)
	    *  [Popular Supported Tags](docs/dev/popular_supported_tags.md)
	
*   **Asset Configuration Validation:** Created `AssetMapCSSValidationTest.java` to automatically verify `assets.mapcss` syntax and resource paths, ensuring all referenced models and textures are present.
	

## Version 2.5.1 (Jul 31, 2026)
* Bbus/tram stops, marked via public_transport=platform added to the show.
* Underground fire hydrants are suppressed
*   **Integrated JOSM MapCSS Engine for Assets:**
    *   **Native Parser Adoption:** Replaced the custom regex-based `AssetRuleParser` and `Selector` implementations with JOSM's native `MapCSSStyleSource` and `Cascade` engine. This significantly reduces custom code and ensures 100% compatibility with standard MapCSS features (expressions, complex selectors, operators).
    *   **Support for CSS Cascading:** The asset configuration now supports standard CSS cascading and property inheritance. Common properties (like `rotatable` or `snap_to_roads`) can be defined in base rules and automatically inherited by more specific rules, reducing duplication in `assets.mapcss`.
    *   **Refactored Asset Configuration:** Simplified the `AssetRule` data model and updated `AssetConfigLoader` to utilize the JOSM style loading pipeline.
    *   **Updated Tooling:** Adjusted `TagInfoGeneratorTest` to maintain tag extraction capabilities using the new configuration structure.

## Version 2.5.0 (Jul 27, 2026)

### Street Furniture
*   **Added support for `amenity=bench`:**  `amenity=bench` is rendered using pre-generated 3D model.
*   **Implemented OBJ Material (.mtl) support:** the `ObjImporter` was significantly refactored to parse `.mtl` files and apply material *colors* to faces based on `usemtl` commands.
*   **Added support for `direction` tag for benches:** Models for `amenity=bench` can now be correctly rotated by reading the `direction` tag.
*   Support for `natural=shrub`. 
    * Rose bush texture	added
	* Refactoring for more general billboards done
	
* Support for street furniture via pre-made models:
    * **Recycling Container:** Added support for `amenity=recycling` using a new 3D model with a green body and grey lid.
    * Bus stop, both with shelter and just a post with sign.
 The plugin  distinguishes between sheltered stops (`shelter=yes`) and standard sign-on-a-pole stops.
	    *  Some support for transparency for glass panels. Enhanced the rendering pipeline and `ObjImporter` to support semi-transparent materials. The system now correctly parses the `d` (dissolve) parameter from `.mtl` files and applies alpha blending in OpenGL. This allows for realistic rendering of glass surfaces, such as those in the new 3D bus stop model.
    * Set of models for `tourism=information`.
        *   `information=board`: Large information stands with a sturdy wooden-post design.
        *   `information=post`: Smaller pillar with information plate.
        *   `information=guidepost`: Signposts with arrow-shaped indicators pointing in multiple directions.
    *   **Fire Hydrant Model:** Low-poly 3D model for `emergency=fire_hydrant`.	

### Technical Enhancements
*   **Universal Asset Configuration:** Replaced hardcoded object mappings and `textures.cfg` with a new, extensible `assets.mapcss` format. The new system cleanly separates configuration from code, uses MapCSS-like specificity rules (e.g., handling OSM taxonomy like `species` > `leaf_type`), and routes assets to their respective procedural, model, or billboard generators dynamically.

*   **Implemented Automatic Pixel-Based Culling:** Removed manual distance thresholds (`maxVisibleDistance`) in favor of a professional engine-like approach. The renderer now automatically calculates the projected screen area of each object in pixels based on its 3D bounding box and camera distance. Objects smaller than N pixels are automatically culled, significantly improving performance in dense scenes without any manual configuration.


## Version 2.4.2 (Jul 22, 2026)
* Fixed bug with gabled roof direction: opposite directions are considered equal.

## Version 2.4.1 (Jul 17, 2026)

*   **Fixed a crash in the JOSM validator:** The `OverlappingWallsCheck` validator no longer incorrectly processes primitives tagged with `building=no` or `building:part=no`. This prevents an invalid input `RuntimeException` when `RenderableElement.createBuildingOrPartRecipe` is strictly called to create a building recipe.

## Version 2.4.0 (Jul 15, 2026)

*   **Enhanced Botanical Support & Spatial Statistics:**
    *   Implemented full support for `leaf_type=palm`, including new textures and botanical database enrichment.
    *   Developed a spatial analysis engine (`spatial_tree_stats.py`) to calculate tree type probabilities per 5x5 degree grid cell.
    *   Integrated spatial statistics into the plugin, preventing unrealistic tree rendering (like palms in northern climates) by using geographic-based defaults.
    *   Enforced botanical family-based validation: species belonging to `Arecaceae` are automatically identified as palms, and conifers are correctly typed as `needleleaved`.
    *   Updated the data pipeline to automatically regenerate and sync spatial statistics with plugin resources.

*   **Object Selection in 3D View:**
    *   Implemented the ability to select OSM objects by clicking on them in the 3D window.
    *   Added `GeometryUtils` for precise ray-triangle and ray-AABB intersection calculations.
    *   Updated `Renderer3D` to perform "picking" by unprojecting mouse coordinates into a world-space ray.
    *   Enhanced `DialogWindow3D` to sync the selection with the main JOSM window.
    *   Verified the implementation with new unit tests and a full build.
	
## Version 2.3.3 (Jun 28, 2026)

* Validator check for building parts covering building outline has been improved.
    * Home-made code replaced with Java Topology Suite (JTS) calls.
	* False positive errors fixed [#64](https://github.com/Zkir/UrbanEye3D/issues/64)
	* Support for building outlines with mutiple outer rings added
	
* Forest multipolygons with several outer rings supported

## Version 2.3.2 (Jun 18, 2026)

*  More proper defaults for the `leaf_type` tag, based on taxonomic family. Species belonging to the families 'Araucariaceae', 'Cephalotaxaceae', 'Cupressaceae', 'Pinaceae', 'Podocarpaceae', 'Sciadopityaceae', 'Taxaceae' are considered needleleaved by default. 

## Version 2.3.1 (Jun 10, 2026)

* Support for `lane_markings=no` in MapCSS

## Version 2.3.0 (May 29, 2026)

* Species database: If `leaf_type` tag is missing but `species` or `genus` tags are present, `leaf_type` is now inferred, and appropriate tree texture is selected.

* Pipeline for collecting and analyzing tree statistics (misc subproject) is improved Significantly.

* Validation check for `species` and `genus` tags are added, so you may be sure that the entered values are correct.

* Added support for advertising columns (Morris columns). Nodes tagged with `advertising=column` will now be rendered as 3D street furniture.



## Version 2.2.2 (May 23, 2026)
* Error reporting improved a bit

## Version 2.2.1 (May 16, 2026)
* Cornish translation updated
* Support for `roof:material=grass`

## Version 2.2.0 (May 08, 2026)

*   **Finalized and cleaned up translations for version 2.2:**

* `roof:shape=saltbox` has been reimplemented according to the [wiki page](https://wiki.openstreetmap.org/wiki/Tag:roof:shape=saltbox), with asymmetrical sides, but symmetrical heights.

*   **Badminton court markings:**
    *   Added support for rendering badminton court markings on the ground texture.
    *   Professional 13.4m x 6.1m court layout is used, including service lines and singles/doubles boundaries.
    *   Features automatic alignment, 2-meter safety offset, and proportional scaling for smaller areas.

*   **Volleyball pitch markings:**
    *   Added support for rendering volleyball court markings on the ground texture.
    *   Standard 18m x 9m court layout is used, including the center line and attack (3-meter) lines.
    *   Follows the same logic as other sports: automatic alignment along the longest side, 2-meter safety offset, and proportional scaling for smaller areas.

*   **Documentation update:**
    *   Added a new section to [features.md](docs/features.md) documenting all supported sport pitch markings (soccer, tennis, volleyball, and badminton).

*   **Improved Ground Plane Control [#41](https://github.com/Zkir/UrbanEye3D/issues/41):**
    *   Added a new preference "Use satellite imagery for ground plane" to allow independent control of 3D ground imagery.
    *   Implemented a keyboard shortcut (`Shift+E`) to quickly toggle between satellite imagery and MapCSS-based imagery in the 3D window.
    *   This allows users to keep satellite imagery in the 2D window for editing while seeing own Urban Eye rendering style in 3D.
	
*   `roof:shape=many` is rendered as `hipped` (anyway better than just flat) for buildings, but not for building parts. 
*   A new check is added to validator to warn user that roof:shape=many does not make much sense for a building part. 
	
*   **Sports pitch markings:**
    *   Added rendering of lines for soccer pitches and tennis courts on the ground texture.
    *   Markings are automatically aligned along the longest side and fit inside the object with a 2-meter offset from the edge.
    *   For small pitches (school or training grounds), markings are proportionally scaled down to stay within boundaries.
    *   Supported both simple ways and multipolygons.


*   **Significantly improved the `OverlappingWallsCheck` validator accuracy.**
    *   Implemented a "visibility check" logic: the validator now ignores overlaps for walls that are completely hidden inside a building (e.g., when two building parts are joined "back-to-back"). This eliminates a large class of false positive warnings.
    *   Added protection against incomplete data: the validator now automatically skips buildings with missing geometry, preventing incorrect reports caused by partially loaded OSM data.
    *   Refined wall height calculations to account for non-flat roofs, ensuring that sloped roof edges do not trigger false Z-fighting errors.
    *   Verified the stability of the entire project with 54 automated tests, all of which passed successfully.

* **Implemented `OverlappingWallsCheck` validator.**
    * New validator detects coplanar 3D walls that cause Z-fighting (flickering).
    * The algorithm uses oriented segments and Z-height ranges to distinguish between actual overlaps and valid touching walls.


*   **Support for `side_half-hipped` Roof Shape:**
    *   Implemented the `side_half-hipped` roof shape in `MesherSideHalfHipped`, providing a transition between a half-hipped end and a vertical gabled end.
    *   Ensured correct slope alignment by calculating the ridge setback as `b/4` for the half-hipped side, maintaining geometric consistency with the eaves.
    *   Fully supported `roof:direction` to allow users to specify which side should be half-hipped.

*   **Graphics Pipeline Optimization - Frustum Culling:**
    *   Implemented **Frustum Culling** in `Renderer3D` to improve rendering performance.
    *   Added bounding box computation to the `Mesh` class to enable efficient culling checks.
    *   The renderer now extracts 6 frustum planes from the ModelView-Projection matrix and skips objects entirely outside the view, while still respecting the distance-based `visibleArea` culling.
    *   This reduces the number of draw calls and vertex data transfers for complex scenes.

*   **Scene Statistics Overlay:**
    *   Implemented a statistics overlay in the top-left corner of the 3D scene, displaying the number of objects, total face count, and average frame rendering time (moving average over the last 60 frames).
    *   Added a new preference setting "Show scene statistics" in the plugin settings to toggle this display.
    *   Ensured full internationalization (i18n) support for the new strings, including updated Russian translations.
    *   Calculated object and face counts efficiently during scene updates.

*   **Improved Forest Generation (Poisson Disk Sampling):**
    *   Replaced the uniform random tree placement with **Poisson Disk Sampling** using Robert Bridson's O(N) algorithm.
    *   This ensures a more natural and organic distribution of trees, preventing unnatural clusters and overlapping trunks.
    *   Implemented the new `PoissonDiskSampler` utility class.
    *   Configured the minimum distance between trees to be $R = \text{DEFAULT\_TREE\_HEIGHT} / 3.0$ at maximum density, with dynamic scaling based on the user's forest density setting.
    *   Integrated JTS `PreparedGeometry` for highly efficient point-in-polygon filtering during generation.

*   **Automatic Forest Generation:**
    *   Implemented automatic population of `natural=wood` and `landuse=forest` polygons with 3D tree models.
    *   Integrated JTS (Java Topology Suite) for robust polygon triangulation, handling complex forest footprints with holes.
    *   Added a "Forest density" slider to the plugin preferences, allowing users to control the tree density in real-time.
    *   Updated `FlatEarth` utility with inverse coordinate conversion and `toJTSPolygon` helper in `Contour`.
    *   Enhanced `SceneTest` with comprehensive unit tests for forest generation.
    *   Updated `TagInfoGeneratorTest` and `textures.cfg` to support and document the new forest tags.



## Version 2.1.3 (May 01, 2026)
* Fixed bug in tag validator with height value unit (see [gh issue 52](https://github.com/Zkir/UrbanEye3D/issues/52))

## Version 2.1.2 (April 23, 2026)
* French translation by **Lejun** has been added
* [Cornish](https://en.wikipedia.org/wiki/Cornish_language) translation by @linfindel has been added

## Version 2.1.1 (April 21, 2026)
* Added Indonesian translation 
* Indonesian translation added (by @FajrAlim)
* Slovak translation updated — (by @aceman444)
* Russian translation updated 
* A bug with `roof:shape=half-hipped` and `roof:direction` fixed (#49)

## Version 2.1.0 (April 18, 2026)
* Internationalization
	* **i18n** infrastructure
		* All strings in the Java code are wrapped in the `tr()` function to support translations.
		* To collect strings and create the translation template (`.pot`), JOSM uses external tools (xgettext and the `i18n.pl` Perl script). We support this process via [i18n.bat](i18n.bat).
		* In order to support a pure Java/Maven-compatible build and remove external dependencies, we implemented our own tooling: `ru.zkir.easytext`. It supports both sides of the process:
			* Collecting strings from the source code and creating the `.pot` file.
			* Compiling `.lang` files from `.po` files (Yes, JOSM uses its own format here).
		* An autotest was created to check `.pot`/`.po` files, verify the existence of generated `.lang` files, and produce a [translation status report](docs/translation-status.md).
	* Translations
		* Added Russian translation (AI-generated).
		* Added Slovak translation by @aceman444.
		* Added Italian translation (AI-generated).
		* Added German translation (AI-generated, reviewed by @fraggle-DE).
* Documentation	
	* [Contributing guide](CONTRIBUTING.md) added with instructions for potential contributors.
	* Created [documentation for the MapCSS style](src/main/resources/mapcss-styles/README.md). This document explains the design philosophy, file structure, and key technical considerations for the project's MapCSS stylesheets.


## Version 2.0.0 (April 01, 2026)

* Required JOSM version uplifted to 19555 (released on March 31)

* **Implemented partial update** for the ground plane tiles.
    * Unfortunately it does not solve all the problems, JOSM mapcss engine is really dumb and single-treaded.

*   **Improved UI Responsiveness with Background Processing.**
    *   Refactored the core scene generation logic to execute on a background thread, preventing the UI from freezing during data updates.
    *   Introduced a single-threaded `ExecutorService` in `DialogWindow3D` to manage a queue of scene update tasks. New requests cancel pending (non-running) tasks, ensuring the view reflects the latest data state without unnecessary calculations.
    *   The `Scene` class was updated to separate the heavy computational logic (`calculateUpdate`) from the lightweight state application (`applyUpdate`), which runs on the EDT.

*   **Fixed bug with active layer for ground plane rendering.**
    *   The 2D ground plane was incorrectly rendered using the `DataSet` from the top-most layer even when an active layer was changed.
    *   The `Layer2dInfo` class was enhanced to include `dataSetName` for MapCSS type layers. This allows `GroundPlane` to detect when the active `DataSet` changes and trigger a full refresh of tiles, clearing caches and forcing a redraw with current data.
	
*   **Fixed bug with image resources in MapCSS-styles.**
    * PNG images referenced in mapcss styles moved to `src/main/resources/images` folder, where JOSM can find them.   

*   **Conducted a major refactoring** to improve separation of duties and make mesh generation logic more understandable.
    *   The monolithic `RenderableElement` was split. A new `BuildingRecipe` class now acts as a parameter object for mesh generation for buildings/parts.
    *   `RenderableElement` was simplified into a lightweight data container, responsible only for holding the final mesh and origin.
    *   A new `OsmDataWasher` utility class was created to centralize all OSM tag parsing logic.

*   `TagInfoGeneratorTest` has been refactored to collect tags from the new source: /textures/textures.cfg

*   ** Best matching texture is applied to a tree.**
    *   `TextureManager` no longer uses hardcoded paths. It now parses a configuration file (`/textures/textures.cfg`) to load a list of available texture definitions, each with its own set of tags.
    *   Implemented a new method `findTextureName()` which selects the best texture for an object by scoring how well the object's OSM tags match the tags of each texture definition. 

*   **Successfully implemented `natural=tree` rendering.**
    *   Refactored `RenderableBuildingElement` into a universal `RenderableElement` class to handle various object types.
    *   Created `TextureManager` for centralized loading and caching of textures.
    *   `Renderer3D` now processes both colored (buildings) and textured (trees) objects from a single list.
    *   Fixed transparency issues for tree billboards by enabling `GL_ALPHA_TEST`.

*   **Completed a major refactoring** of the core geometry and rendering pipeline.
    *   The `Mesh` class now supports a universal data-driven structure with separate material (color) and texture coordinate (UV) attributes for each face.
    *   The `Renderer3D` has been updated with a universal `drawMesh()` method that can render both colored (buildings) and textured objects.
    *   `GroundTile` rendering has been successfully migrated to this new universal mechanism, removing special-case code from the renderer.
    *   This work lays a complete foundation for adding new textured objects. The immediate next step is to implement `natural=tree`.

* Creation of `taginfo.json` has been improved. It turned out that there is .hasTag(key, value) method in JOSM, so we can find exact tags (key=value) in the source code.

*   **Implemented a MapCSS validation autotest.** This test ensures:
    * All image resources (e.g., `.png` files referenced within the MapCSS files) exist in the project's resources.
	* It does NOT really check syntactical correctness of MapCSS files -- JOSM's internal MapCSS parser eats the exceptions!

* **Fixed a major lifecycle bug** that caused multiple "ghost" instances of the 3D dialog to be created. This resolves long-standing issues with event handlers firing multiple times and improves overall stability.
    * Implemented the canonical JOSM pattern for managing dialogs by correctly using `mapFrameInitialized` to destroy old dialog instances before creating new ones.
    * As a major benefit, this fix significantly reduces redundant calls to expensive operations like geometry recalculation (`updateData`), improving plugin responsiveness.

* The **automatic download of incomplete multipolygons** (and building relation members) has been implemented. Without this feature, the rendered 3D map can appear as if a natural disaster has struck, with buildings destroyed and water overflowing, due to missing geometric components.  The feature is controllable via a new "Automatically download incomplete multipolygons" checkbox in the plugin settings panel.

* Workaround has been found for crash: change future.cancel(true) --> future.cancel(false); // Prevents task from starting, but doesn't interrupt running tasks. Obviously it requires a proper fix in JOSM

        (2026-02-14 03:27:35.601 SEVERE: Exception raised in EDT: java.lang.InterruptedException
        at org.openstreetmap.josm.gui.util.GuiHelper.runInEDTAndWait(GuiHelper.java:228)
        at org.openstreetmap.josm.gui.NavigatableComponent.fireZoomChanged(NavigatableComponent.java:152))

* Initial implementation for "realistic" 2d road styles: [urbaneye2d.roads.mapcss](src/main/resources/mapcss-styles/urbaneye2d.roads.mapcss) has been created. Roads are rendered in gray asphalt colour. Lanes and width tags are ignored for now. Non-ugly implementation for lanes maybe impossible with current MapCSS capabilities.

* Own, self-rendered MapCSS-based 2D layer is displayed by default, if no satellite imagery is selected

### JOSM patches
*  [[PATCH] MapCSS style cache should be dependent on ElemStyles instance](https://josm.openstreetmap.de/ticket/24637). -- **DONE**	
*  [[PATCH] Possibility to specify custom MapPaintSettings](https://josm.openstreetmap.de/ticket/24678) -- **DONE**	



## Version 1.9.2 (March 16, 2026)
*   **Fixed a rendering bug for `man_made` objects.**
    *   Previously, if a `man_made` object (e.g., a `man_made=tower` polygon) contained `building:part` polygons, both the container object and its parts were rendered, causing visual duplication.
    *   The logic has been corrected to suppress the rendering of any `man_made` object that has building parts inside it, ensuring that only the parts are displayed. This resolves GitHub [issue #36]((https://github.com/Zkir/UrbanEye3D/issues/36)).

## Version 1.9.1 (March 11, 2026)

* Fixed bug with deleted man-made multipolyong, see [github issue #37](https://github.com/Zkir/UrbanEye3D/issues/37).
* Creation of `taginfo.json` is updated. It is now a part of the Maven build process and ensures tags from both Java source code and [features.md](docs/features.md) are synchronized and documented. Changes:
    * Code rewritten from Python to Java. 
    * The file is updated only if there are some changes in tags, not just file creation date. 

## Version 1.9.0 (February 19, 2026)
*   Implemented support for experimental `shape=hyperboloid` tag.
    *   Added `MesherHyperboloid` to generate 3D meshes for hyperboloid-shaped buildings and man_mades.
    *   Utilized precise mathematical parametric equations for hyperboloids of revolution, incorporating `hyperboloid:top_rate` and `hyperboloid:middle_rate` to define top and middle radii (scaling factors).
    *   Added specific topology tests for the new shape in `RoofGeneratorTopologyTest.java` to verify correctness under various parameter configurations.
*   Re-implemented highlighting of selected OSM primitives in the 3D view using a red, thick wireframe.

See the release notes: https://github.com/Zkir/UrbanEye3D/releases/tag/v1.9.0, they are nice!

## Version 1.8.1 (February 12, 2026)
* User defined TMS/BING layers (which do not have own ID) are now also supported. ([JOSM ticket #24630](https://josm.openstreetmap.de/ticket/24630))

## Version 1.8.0 (February 1, 2026)
* Implemented rendering of satellite imagery as a ground plane in the 3D viewer. Limited set of JOSM layers is supported: public TMS layers and BING. Other layers is not feasible to support now, due to comlpicated JOSM API.

## Version 1.7.0 (January 21, 2026)
* Building parts with building:part=roof tag are rendered in the same way as in F4: for building parts with building:part=roof and roof shapes gabled, round, gambrel , saltbox and skillion walls are not generated.

## Version 1.6.1 (December 06, 2025)
* Crash fixed: validator no longer fails on self-intersecting ways.

## Version 1.6.0 (October 25, 2025) 
* Added a keyboard shortcut (`Ctrl+Shift+N`) to reset the camera view to the default North-facing orientation.
* Added menu item and keyboard shortcut to open current view in F4

## Version 1.5.2 (October 11, 2025)
* Crash fixed: validator no longer fails on self-crossing ways.

## Version 1.5.1 (October 10, 2025)
* Implemented a "Fix" button for the `Missing tag: roof:shape=skillion without 'roof:direction'` validation error. The fix automatically calculates and applies a default direction based on the building's geometry.
* Support for min_height and default colour/materilas for barriers has been added.
* Underground buildings (with location=underground or layer<0) excluded from the rendering. 

## Version 1.5.0 ( September 27, 2025)
* Implemented a new validator that warns for case skillion and side_hipped roofs without roof:direction.
* Implemented a new validator that checks for roof:direction and roof:orientation valid values.
* Implemented rendering of `barrier=*` tags, including `barrier=wall`, `barrier=hedge`, `barrier=fence`, and `barrier=city_wall`. This includes using the JTS buffer operation to create 3D meshes from linear OSM ways.
* Implemented a new validator that compares the height of a building with the maximum height of its parts and warns if the difference is more than 10%.
* Implemented a new validator for buildings and building parts, that checks for height and coverage.


## Version 1.4.1 (September 15, 2025)
* **Bugfix**:  3D window is updated when the _collapsed_ docked window is undocked.

## Version 1.4.0 (September 2, 2025)
* Possibility to toggle "fake" Ambient Occlusion off and on.
* New parameter in Preferences UI to control Ambien Occlusion mode.
* Infer building:colour and roof:colour from materials, if specified.
* Support for roof:shape=side_hipped (for quadrangular bases only!)
* Support for `roof:shape=apse_gabled` added.
* Added support for `roof:shape=crosspitched` as a synonym for `cross_gabled`.


## Version 1.3.1 (August 28, 2025)
* Support for `roof:shape=equal_hipped` as a synonym for `roof:shape=hipped`
* The tag `roof:levels=0` defaults rather for 'half a level' for non-flat roofs. ([gh #22](https://github.com/Zkir/UrbanEye3D/issues/22))
* Version updated to 1.3.1

## Version 1.3.0 (August 27, 2025)
* Small "preferences" button added to the panel header ([gh #13](https://github.com/Zkir/UrbanEye3D/issues/13))
* Bug with roof:levels=0 fixed ([gh #22](https://github.com/Zkir/UrbanEye3D/issues/22))
* Inheritance of height from building to parts turned off, buildings and parts are now processed uniformly. ([gh #14](https://github.com/Zkir/UrbanEye3D/issues/14))
* Support of `building:part=steps` for non-convex bases.   
* More or less proper implementation of `building:part=steps` for quadrangular bases.
* Implemented support for `roof:shape=hipped` on buildings with complex (non-rectangular) footprints using the `campskeleton` library (based on Straight Skeleton algorithm).
* More traditional folder structure for resources
* Minimize button in the 3D panel fixed.
* Performance optimization: when the 3D window is closed or minimized, there is no need to update data.

## Version 1.2.0 (August 13, 2025)
* Support of roof:shape=cone added, as the synonym to pyramidal ([#15](https://github.com/Zkir/UrbanEye3D/issues/15))
* Support of arbitrary (quasi-quadrangle) bases for Linear Profile roofs: gabled, gambrel, round and saltbox. (completed)
* More proper algorithm for building outline simplification (related to [github issue #12](https://github.com/Zkir/UrbanEye3D/issues/12))
* More proper spatial containment check for multipolygons with holes (related to [github issue #12](https://github.com/Zkir/UrbanEye3D/issues/12))
* primitiveId  added to RenderableBuildingElement
* Serious autotest fix: more accurate normals check, which work properly even for non-convex meshes.
* Small refactorings
* [pythonic script](collect_tags.py) to collect actually used tags has been created. taginfo.json has been submited to taginfo projects.
* Support of skillion roof for multipolygons with holes.

## Version 1.1.0 (August 7, 2025)

* Building part now inherits height from parent building as a default value. Also it solves the problem with disappearing buildings (see gh. issue [#1](https://github.com/Zkir/UrbanEye3D/issues/1))
* In case  height<min_height, height is set to min_height, to avoid upside-down buildings.
* Support of missed tags `roof:levels` and `building:min_level`. Related to [issue #5](https://github.com/Zkir/UrbanEye3D/issues/5) and [issue #1](https://github.com/Zkir/UrbanEye3D/issues/1)
* Refactoring: `Contour` class is now located in the `utils` package
* Autotest for Scene.updateData() -- proved to be very usefull
* Tags related to color and material (`building:colour`, `building:material`, `roof:colour`, `roof:material`) are inherited from building to parts. This improves colors significantly.
* Check whether building part belongs to a building imporved. Actual contour is tested, not only bbox.
* [enh] Support of **roof:shape=cross_gabled:** New mesher implemented.
* [bugfix] Handling of defaults for height improved.

## Version 1.0.0 (July 29, 2025)
* Name has been decided: we will go with **"Urban Eye 3D"**
* License has been decided: **GNU GPL v3**
* Both buildings and building parts are rendered. The most simple algorithm is used to decide what to display is used: comparison by bbox.
* Some last minute refactoring: Scene class introduced.
* Version **1.0.0** has been **released**!

### July 28, 2025
* **Support of "linear profile" roof shapes:** `round`, `gambrel`, `saltbox` roofs are supported. Obviously, for quadrangle bases only. 
* **Stub icons for dialog, preferences and plugin itself**
* **Return of fake AO.**  Even this simple type of shading make picture much better.
* **Proper registration of Wireframe mode shortcut.** Pressing "Z" now works also when 3d window is docked.
* **Debugging**: More informative message for "Tesselation error, combine callback needed"  
* **Support of `half-hipped` roofs:** one of the popular shapes for buildings, maybe not so usefull for building parts. 
* **Wireframe mode improved:** original edges are displayed, before tesselation. With the exception of building with holes, but this case seems to be unfixible.


### July 27, 2025
* **Huge refactoring:**  class RoofGeometryGenerator split into several classes (meshers). Autotests' structure also improved
* **Zero-Length Edge Validation:** Added a new unit test assertion, `assertNoZeroLengthEdges`, to prevent the creation of degenerate edges in meshes. This test was integrated into the main test suite, improving the geometric integrity of all generated roof shapes.
* **No-Wall Case Validation:** Refactored the `MesherFlat`,  `MesherSkillion`, `MesherGabled`, and `MesherHipped` classes to correctly generate roof geometry when no walls are present (`roof:height = height - min_height`). 
* **Height/MinHeight Validation:** New autotests to check that generated mesh vertices match initial height/min_height.
* **Masard roof support**. Thank to autotests, success from the first try.


### July 26, 2025 (testing)
* **Unit Testing Framework:** Established a robust unit testing environment using JUnit 5.
* **Geometry Validation Tests:** Created a suite of unit tests for the `RoofGeometryGenerator` class. These tests automatically validate two critical properties of the generated 3D meshes:
    *   **Watertightness:** Ensures that the mesh is a closed, solid object with no holes by verifying that every edge is shared by exactly two faces.
    *   **Normal Direction:** Confirms that all face normals point outwards, which is essential for correct lighting and rendering.
* **Test-Driven Development for Roofs:** The test suite now covers `pyramidal`, `gabled`, `skillion`, `dome`, and `onion` roof shapes, solidifying their implementation and providing a clear framework for developing new roof types. 

### July 26, 2025                                                            
* **Gabled Roof Support:** Implemented support for `roof:shape=gabled` on quadrilateral buildings. 
The implementation correctly identifies gable ends based on the shortest or longest sides of the building footprint, controlled by the
`roof:orientation=along/across` tag. The gable walls are generated  as single pentagonal faces, ensuring correct geometry and appearance.
* **Сonsistent naming** : Plugin file is called z3dviewer 
* **Split multipolygons**. If a building contour has several outer rings, but no inner ones, it is separated into several RenderableBuildingElements. Not precisely correct, because origin is not moved, but at least such objects rendered.
* **Hipped Roof Support:** Implemented support for `roof:shape=hipped` on quadrilateral buildings. 
* **Mesh generation for FLAT/multipolygon**. However, FAKE AO suffered. Should be returned ASAP.


### July 25, 2025
* **Dome, half-dome and onion roofs:** support added for "conical" roofs.
* **Skillion roof support:** Implemented support for `roof:shape=skillion`, including `roof:direction`. The implementation correctly generates trapezoidal walls and handles non-convex polygons using tessellation.
* **Complex Multipolygon Support:** Implemented robust support for multipolygon relations, including those with multiple outer rings and inner holes. The logic now correctly assembles complex geometries and uses OpenGL tessellation for proper rendering. Buildings with multiple rings now correctly default to a flat roof, regardless of `roof:shape` tags.
* **Local coords for buildings.** Objects are created in local coordinate system, with origin at building centroid. This should allow some performance improvement.

### July 24, 2025
* **Initial roof support:** Implemented support for `roof:shape=pyramidal`, as the most simple one. Pyramids are created with correct centroid, even better then in blosm!
* **Flat roof support:** Yes! If a flat roof has a defined height (roof:shape=flat+roof:heigh=*), we create fascia (vertical side faces) in the roof color. No one has done this before. We did it!
* **Wireframe rendering mode:** A new preference setting allows users to toggle between solid and wireframe rendering for buildings.
* **Removing of redundant nodes:** A lot of nodes, which belong to building parts, are not really needed for rendering. Removing them is a huge optimization!


### July 23, 2025
* **Initial support for relations/multipolygons.** At least they work somehow. Several bugs expected.
* **Bug with xy/z proportions fixed**. xy coordinates are calculated in proper meters, in the same scale as height.
* **Rendering of non-convex polygons.**  It turned out that  gl.glBegin(GL2.GL_POLYGON) properly renders CONVEX polygons only, which is not always the case for building contours. We use tessellation to handle that.
* **Rendering made more interesting.**  Parallel light (sun) has been introduced along with curent Fake AO  shading. 
* **Panning in 3D Window.** Pan is now supported in 3D window. Map window is panned accordingly
* **Cursor icons.** When user presses the left mouse button in the plugin window, the cursor changes to hand (thus expressing the Orbiting mode), and when user presses the 
right mouse button, it changes to crossed arrows (expressing the movement of the map), as it is in JOSM.

###  July 22, 2025

*   **Map Movement Sync:** The 3D viewer now correctly responds to panning and zooming events on the main JOSM map, redrawing the scene as the viewport changes.
*   **Z-Up Coordinate System:** The rendering engine was refactored to use a Z-up coordinate system, which is more conventional for 3D architectural visualization. The Z-axis is now vertical.
*   **Lifecycle and Bug Fixes:**
    *   Resolved critical `NullPointerException` and `IllegalArgumentException` crashes related to improper listener management when layers were removed or the application was closed.
    *   Removed the redundant, manually-created "Windows" menu item, relying on JOSM's native handling for toggle dialogs. This also fixed a startup crash when no data was loaded.

###  July 21, 2025
* **Start of the project** : plugin is working and building parts are rendered as extruded bodies via OpenGL (JOGL library) 