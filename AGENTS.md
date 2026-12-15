# Urban Eye 3D – JOSM 3D Viewer Plugin

## Operation instructions
*   **JAVA version:** use JAVA 11
*   **Definition of Done:** A task is considered DONE only when:
    * `mvn package` completes successfully without any errors.
    * Successful execution of manual test confirmed by the human.
    * Unit test is created or at least proposed.
    * DEVBLOG.md file is updated, including (but not limiting to) the following sections: *Recent Accomplishments*, *Architecture and Key Concepts*, and if necessary, *Next Steps*.  *Recent Accomplishments* should incude date, and be focused on value for end-user/product, but without marketing bullshit, not on technical details. 
    * [features.md](docs/features.md) is reviewed and updated if necessary.
*   **Do not suggest git commits**. Git commits in this project are allowed for protein-based developers only.
*   **JOSM source code** can be found in d:\UrbanEye3D\ext_sources\josm_source
*   Use UrbanEye3dPlugin.debugMsg() for debug messages instead of System.out.println().
*   The `GroundPlaneTest` autotest is not stable and should be run several times in case of failure. 

## Goals

* Create a JOSM plugin that displays loaded buildings (including `building:part=*`) and other objects in a separate 3D window, making creation and editing of 3d building in OSM easier.
* Make it possible to generate more realistic 3D buildings based on OSM data, including windows, cornices, doors, entrances and  building passages.

## Next Steps

### Musts for the Next Release 

* Currently, none??
    
#### JOSM patches to monitor

* [MUST BE FIXED] https://josm.openstreetmap.de/ticket/24699 
    
### Nice to have in the Next Release     

* None currently   

### Feature candidates

1. **Support windows/facades**
    * Buildings with windows are nice.  This feature is present in osm2world, so we also want it. 
    * There is a tag in osm for windows: [window=*](https://wiki.openstreetmap.org/wiki/Key:window).
    * We want to implement "facade" feature similar to X-plane one. https://developer.x-plane.com/article/facade-creation
    * We already have some sample facades: https://github.com/Zkir/VFR_LANDMARKS_3D_RU/blob/master/Facades

2. **Increase resolution for GroundTile/MapCSS style**.
    * Some kind of smart scaling is required, for the nearest tiles only, because it will create huge performance impact otherwise.
    * Watch out for system memory: after the "single texture owner" refactoring, a MapCSS ground tile keeps its raster in system memory (repainting from OSM data is expensive), so raising the tile resolution multiplies the RAM footprint as well. A possible direction is an explicit LRU eviction of the rasters of non-visible tiles, which would also make the smart scaling affordable.


### Ideas for the Further Development

* See [IDEAS.md](docs/dev/IDEAS.md)

## Recent Accomplishments

* See [Devblog](DEVBLOG.md) for the full development history and recent changes.


## Architecture and Key Concepts

This section combines high-level architectural overview with key lessons learned during development.

### Code Structure

```
src
├── main
│   └── java
│       └── ru
│           └── zkir
│               ├── customtms              // Module for working with satellite imagery (TMS).
│               │   └── ...                // Contains the implementation for tile loading and caching,
│               │                          // as well as the definition of imagery providers. 
│               │                           
│               ├── easytext               // Internationalization (i18n) module, implemented purely in Java.
│               │   └── ...                // Replaces external utilities for parsing PO/POT files
│               │                          // and compiling binary LANG files for JOSM.
│               │
│               └── urbaneye3d                   // Main module for the "UrbanEye3D" JOSM plugin.
│                   ├── UrbanEye3dPlugin.java    // Main plugin class, entry point.
│                   ├── DialogWindow3D.java      // Dockable window for displaying the 3D scene.
│                   └── ...                      // All other files :) 
│
└── test
    └── java
        └── ru
            └── zkir
                ├── customtms              // Tests for the TMS engine. 
                │   └── ...                //More or less independent from main plugin funtionality 
                │
                └── urbaneye3d
                    ├── RoofGeneratorTopologyTest.java     // Tests the topology of generated 3D roof models.
                    └── ...                                // Other important tests :)  
           
```

### JOSM Framework Integration
*   **Entry Point & UI:** The plugin is initiated by `UrbanEye3dPlugin.java`, which launches the main dockable window, `DialogWindow3D.java`. This dialog manages the `Renderer3D` canvas, which handles all OpenGL rendering.
*   **Text Rendering in OpenGL:** To display 2D text over a 3D scene in JOGL, `com.jogamp.opengl.util.awt.TextRenderer` is a powerful tool. It requires initialization with a Font and follows a lifecycle: `beginRendering(width, height)`, followed by `draw(text, x, y)` calls, and finally `endRendering()`.
*   **Internationalization with Placeholders:** For localizing strings that contain dynamic data (like counts or times), the JOSM `tr()` function supports positional placeholders (e.g., `{0}`, `{1}`). This is much more robust than manual string concatenation, as it allows translators to reorder the data as needed for their language's grammar.
*   **Extensibility:** The plugin extends the JOSM environment in several ways:
    *   **Validation:** Custom tests are added to the JOSM validator by extending `org.openstreetmap.josm.data.validation.Test`.
    *   **Actions & Shortcuts:** New keyboard shortcuts are created by extending `JosmAction`.
    *   **Preferences:** A settings panel is added to the `ToggleDialog` by providing a preference class to its constructor.
*   **Threading Quirk (macOS OpenGL init):** Never trigger JOGL's first initialization (`GLProfile.get()`, or creating a `GLJPanel` before `GLInitializer` has finished) on the Swing event thread. On macOS it waits for the AppKit main thread, which may itself be waiting for the event thread (accessibility clients ask for the focus owner): JOSM then deadlocks at "Rendering data set...". `GLInitializer` owns the initialization and runs it on a background thread when the first map frame appears (not at JOSM startup, so a broken GL driver cannot affect sessions without a map); a stuck initialization is reported as a failure after 60 s; `DialogWindow3D` (and thus `Renderer3D`) is created only from `GLInitializer.whenReady`, so it usually appears after the first layer exists. Known remaining risk (unverified): if CGL has no surfaceless-context support, `GLJPanel` creates its offscreen backend through a dummy NSWindow (`OSXUtil.RunOnMainThread`) on the event thread at first paint and after collapse/undock; the same deadlock could then still happen in that much narrower window.
*   **Documenting Quirks:** Experience has shown it is vital to document non-obvious framework behaviors. For example, JOSM's MapCSS engine resolves image paths relative to the global `resources/images/` directory, not the CSS file's location. Documenting these discoveries saves significant time for future development.

### Internationalization
*    JOSM uses a non-trivial internationalization (i18n) system that compiles text-based `.po` files into binary `.lang` files using a specific Perl script. `.po` files are created via xgettext utility, which is a living classics of the industry, but is still an external dependency.  
*    We have rewritten everything into pure Java (see `ru.zkir.easytext` package), both collecting string for pot creation and compling `po` intoto `lang`. Both functions are integrated into Maven build (pom.xml) using the `exec-maven-plugin`.
*    There is an autotest that enforces that all po files are converted to lang files and print [report of translation completeness](docs/translation-status.md). 
*    There is still `I18n.bat`, which include calls to traditional josm toolchain. It should not be used in normal process, only in case of bugs in `ru.zkir.easytext` java solution. Note that you are on your own regarding  the installation of gettext and JOSM I18n. 


### 3D Geometry Generation
*   **Core Principle: Watertight Meshes:** All 3D models, especially roofs, must be generated as **watertight** (fully enclosed) meshes with consistent, **outward-facing normals**. This is fundamental for correct rendering and future features like ambient occlusion. This is enforced by unit tests (`RoofGeneratorTopologyTest`). Those autotests have helped greatly during development of  geometry generation code.
*   **Non-triangulated Meshes:** The plugin deliberately maintains meshes in their original, non-triangulated form (using polygons and quads where possible). This is essential for the **wireframe mode**, as triangulated meshes would appear cluttered and confusing with unnecessary diagonal lines. Keeping the original polygons also makes it immediately obvious what kind of geometry is being generated by the plugin's algorithms.
*   **Coordinate System:** The plugin deliberately avoids using JOSM's projected `EastNorth` coordinates. Instead, it uses geographic `LatLon` coordinates and performs its own projection to a local 3D Cartesian system. This is crucial because `EastNorth` coordinates are distorted by map projection and are not directly comparable to height values, which would lead to malformed 3D shapes.
*   **Building Passages (`tunnel=building_passage`):** A way going through a building is cut out of the mesh by `PassageCutter` (`meshers/buildingpassage`) as a "2.5D" boolean operation: the strip of the passage (the axis buffered by half of its width) intersected with the footprint gives the plan of the opening, which is clipped out of the wall faces in their own plane, out of the floor in the XY plane, and reused as the ceiling of the arch. This works only while every new edge is shared by exactly two faces, so the cutter refuses a cut (`apply` returns a negative count) rather than leaving half an opening; the watertightness of the result is checked by `RoofGeneratorTopologyTest`. Each group of passages gets its own arch height: passages whose strips touch or cross in plan, and the ways of one corridor joined by `BuildingPassage.joinChains`, share the tallest of their `maxheight`s (their ceilings would otherwise meet at a step and tear the envelope), while passages that do not touch one another are roofed independently.
*   **Roof Generation Factory:** The `roofgenerators` package uses a factory pattern. The `RoofShapes` enum maps OSM `roof:shape` tags to specific `Mesher` implementations (e.g., `MesherHipped`), making the system easily extensible for new roof types.
*   **Straight Skeleton Roofs (campskeleton):** hipped, gabled, mansard roofs and their variants (`MesherHipped` and its sibling meshers) are built on the straight skeleton algorithm, implemented by the `campskeleton` library (org.twak). The algorithm has inherent limitations: for example, it simply hangs on too-complex contours. Therefore the plugin uses a patched fork (`Zkir/campskeleton`, symlinked as `ext_sources/campskeleton`, published as a GitHub Packages artifact, dependency `0.0.1-PATCH-1`) which at least knows how to react to `Thread.interrupt()` properly when run in a separate thread with a time budget. Besides that, the plugin may simplify a building contour (Douglas-Peucker) before feeding it to campskeleton, if the contour is predicted too complex; ordinary buildings keep their drawn geometry, and a roof that still cannot be built degrades to flat (`MesherFlat`) instead of freezing the scene update thread. 


### Rendering Pipeline
*   **Technology:** The scene is rendered using JOGL (OpenGL for Java). The current implementation uses an immediate-mode-style pipeline, with plans to modernize it with shaders.
*   **Ground Plane Imagery:** 
    *  We have two modes for ground plane: **satellite imagery** (loaded from TMS) and **live data** based imagery (rendered from the loaded osm data on-the-fly using MapCSS). Both modes faced significant challenges.
    *  Josm has a lot of different satellite layers, but it tightly coupled with the main map window. I failed to reuse existing josm code in the plugin and had to create own(!) simple TMS rendering library, [ru.zkir.customtms](src/main/java/ru/zkir/customtms). It works fine, but probably should be eventually replaced with 'standard' josm calls, because some layers, e.g. MapBox, cannot be used without API key.
    *  JOSM MapCSS engine is also quite strange. I've managed to decouple it from JOSM main window, so we have now [own MapCSS styles](src/main/resources/mapcss-styles) for 3D window. However, JOSM MapCSS engine has some single-threaded bottlenechs and some bugs (rendering cannot be properly interrupted). So it's a big area for [performance] improvement. 
*   **Texture Ownership (single GL owner):** `TextureManager` is the only class that creates and destroys OpenGL textures. `RenderableElement` textures come from plugin resources by path, while `GroundTile` textures are created from the `BufferedImage` the tile paints (TMS or MapCSS). The tile reports a new image version, and the manager re-uploads the texture when the version changes; the key of a ground texture includes the imagery layer, so tiles of different layers never share a texture. Note that a TMS tile frees its raster after the upload, while a MapCSS tile keeps it: repainting from OSM data is expensive.

### Data-Driven Inference
In 3D rendering, many objects require specific attributes that are often missing in OSM for particular objects. For instance, the engine cannot render a "generic" tree; it must choose between broadleaved, needleleaved, or palm models. Usually, this choice could be made according to the `leaf_type` tag, but if it is missing, it  can be inferred from other tags (like `species`) or even from geographic location (e.g., palms are appropriate in Greece but impossible in Siberia). 

To keep the JOSM plugin lightweight and maintainable, UrbanEye3D avoids the two extremes: either fragile hardcoded heuristics or heavy machine learning libraries. Instead, it utilizes a **Maximum Likelihood inference** powered by pre-calculated global OSM statistics:
*   **Spatial Grid for Vegetation:** When explicit tags are missing, the engine uses a weighted spatial grid (`spatial_stats_5x5.json`) to predict the most likely `leaf_type` based on coordinates.
*   **Statistical Rules for Flags:** The `FlagColorInference` system uses `flag_rules.json` to predict flag colors based on metadata like `subject`, `country`, or `wikidata`.
The heavy statistical lifting is done offline in the Python data pipeline (See [some documentation](misc/AGENTS.md) in the `misc` folder), while the Java plugin remains simple, fast, and data-driven.

### Botanical Engine
As mentioned in the inference section, the plugin needs to know the `leaf_type` of a tree to select the correct 3D model or texture. Since this data is often missing in OSM, the plugin employs two specialized botanical databases:

1.  **Tree Species Database:** Contains approximately 2000 tree species names with their corresponding `leaf_type` and `leaf_cycle`. It is used to automatically determine the leaf type when `species` or `genus` tags are present. The full list is available in [tree_species.csv](src/main/resources/data/tree_species.csv), and a human-readable report can be found in [docs/tree_species.md](docs/tree_species.md).
2.  **Spatial Database ([spatial_stats_5x5.json](src/main/resources/data/spatial_stats_5x5.json)):** Contains the most likely leaf types (and, for the future use, most likely species) for each 5x5 degree grid cell. It is used when no additional tags are available, relying on the well-known principle of forest zoning (e.g., defaulting to needleleaved trees in the taiga or palms in the tropics). The data pipeline renders this database as a [world map of vegetation types](docs/map_leaf_types.png) (see `misc/make_tree_map.py`), which is the quickest way to check that the inferred defaults are geographically sane.

**Data Pipeline:**
Both databases are generated based on global OSM statistics using the [pipeline in the misc folder](misc/AGENTS.md). This pipeline should be executed before every release to ensure the data is up-to-date. In addition to OSM data, it validates names against **WCVP** — Kew's checklist that POWO is built on — downloaded once and queried offline, so the species list contains *Accepted* scientific names and valid synonyms rather than arbitrary entries.

**Species Normalization:**
Before performing a database lookup, species names undergo mandatory normalization. This allows the grouping of statistics for synonyms (e.g., *Quercus pedunculata* and *Quercus robur* are recognized as the same species) and ensures that cultivars or variations that do not affect the leaf type are ignored.

*Normalization Examples:*
*   `Tilia cordata green spire` → `Tilia cordata`
*   `Platanus x acerifolia` → `Platanus × acerifolia`
*   `Tilia × europaea 'Pallida'` → `Tilia × europaea`


### Testing Strategy / Test driven development
*   A unit testing suite has been set up using JUnit 5. To run the tests, execute `mvn test` from the project root.
*   A Test-Driven Development (TDD) approach proved highly effective in this project. Since it's a JOSM plugin, you cannot debug it directly. However, autotests can be run and debugged separately, without JOSM. So it make sence to develop some feature test it in isolation.
*   Automated checks for mesh validity do not let AI/LLM produce crap and report success.
*   There are several autotests for different things, both "functional" (to test functionality) and "pseudo tests" to collect statistics. 
   

|Test name | Details | 
|---|---|
| BuildingPassageTest.java | Verifies that a way tagged `tunnel=building_passage` cuts a real opening through the building: holes in the walls, the walls of the passage and the ceiling of the arch, all of them sharing vertices so the body stays watertight and untriangulated. Covers straight, bent and crossing passages, a road mapped as several ways, passages across a corner and through a courtyard, raised parts, the lintel limit, and passages of different `maxheight` roofed separately or together. |
| AssetListTest.java   |  Test for verifying and documenting project assets (textures, models). Scans the src/main/resources directory, compares found assets with a master list, and generates ASSET-LIST.md. |
| GroundPlaneTest.java | Verifies the correct creation, loading, and rendering of Ground Plane tiles for satellite imagery or MapCSS data. Includes tests for cache clearing and behavior during rapid panning. |
| GLInitializerTest.java | Verifies that OpenGL initialization runs once, on a background daemon thread, never on the event thread; that success and failure are reported on the event thread; that a stuck initialization is reported after a timeout and later requests still succeed once it finishes; and, as a regression test for the macOS hang, that requesting the 3D window from the event thread neither blocks it nor deadlocks when the initialization itself needs the event thread. Runs without a GL context. |
| GroundTileTextureContractTest.java | Verifies the contract between a GroundTile (which only paints a BufferedImage) and TextureManager (the single owner of GL textures): no OpenGL in the tile class, texture key depends on the imagery layer, image version marks a texture stale, and the tile reports how expensive its repaint is. Runs without a GL context. |
| I18nStatusTest.java |  Test for checking internationalization status. Reads `.po` and `.pot` files, calculates translation coverage, and verifies the existence of compiled `.lang` files. Generates [translation-status](docs/translation-status.md) report.|
| MapCSSTest.java |  Verifies the syntax of project MapCSS files, the existence of referenced resources (e.g., images), and the rendering of OSM data using MapCSS. |
| RoofGeneratorGoldenMasterTest.java| Compares the output of 3D geometry generators (in OBJ format)against a verified "golden" result to ensure regression stability.  Tests various roof shapes on different bases. |
| RoofGeneratorTopologyTest.java | Tests the topology of generated 3D roof models. Verifies watertightness, correct normals, absence of zero-length edges, self-intersections, and duplicate vertices. Includes tests  for all roof shapes and special cases (with holes, different orientations). |
| SkeletonFreezeTest.java | Regression test for the straight-skeleton freeze, two probes on the `market_hall.osm` fixture (relation 452031, 943-vertex outline): `testCampSkeletonFreeze` fails if a full scene update does not complete within the watchdog timeout (the scene must still contain objects; flat-roof degradation is acceptable, a frozen update thread is not), and `testCampSkeletonInterrupt` calls `calculateStraightSkeleton()` directly and requires the patched campskeleton fork to die within seconds of `Thread.interrupt()` - it fails if the plugin resolves an unpatched campskeleton jar. |
| SceneTest.java| Integration tests for the Scene component. Verifies the correct construction of the 3D scene from various OSM data (buildings with parts, multipolygons, barriers, trees).  Analyzes how Scene interprets data and forms RenderableElement objects. |
| TagInfoGeneratorTest.java | Does not really test anything, but collects used tags from the source code and produces `taginfo.json`, so we can [take a look at used tags](https://taginfo.openstreetmap.org/projects/urbaneye3d#tags).  |
| TreeSpeciesReportTest.java | Generates a Markdown report (`docs/tree_species.md`) listing all supported tree species from the internal database. |
| ValidatorTest.java |  Tests for custom JOSM validators (SpatialConsistencyChecks, TagChecks). Verifies that validators correctly identify expected errors and do not produce false positives on valid data. |


### OSM Data Processing Pipeline (misc subproject)
The `misc` folder contains a specialized subproject for large-scale processing of OpenStreetMap data. This pipeline starts with the global `planet-latest.osm.pbf` file and serves to extract, analyze, and enrich botanical, building and other statistical data for the main plugin.
*   See [misc/AGENTS.md](misc/AGENTS.md) for details.

---
The Urban Eye is watching you!
