# Subproject: OSM data processing pipeline

The purpose of this pipeline is to extract and aggregate botanical, building and other statistical data from OSM and prepare it for the UrbanEye3D plugin.

## Operation instructions

- **CRITICAL:** Never run `make clean` or delete any files from the `data` folder. Most files are very expensive to generate.
- If you need to test something, run python scripts directly. 
- Always run `pylint -E ` before reporting readiness of python scripts creation/adjustment
- Resulting artefacts should be promoted to the plugin resources/documentation folders via copy command in the makefile, never created directly.

## Artefacts

The main artefacts created by the pipeline are the following:

| Stage                 | Artefact  |  Description  | 
| :---                  | :---      | :---          | 
| 07_tags               | [popular_supported_tags.md](../docs/dev/popular_supported_tags.md) | A report presenting popular tags for point features, as used by the plugin. |
| 07_tags               | [popular_missing_tags.md](../docs/dev/popular_missing_tags.md) | A report presenting popular tags for point features that the plugin does not currently use, but for which support could potentially be added.|
| 15_trees_output       | [tree_species.csv](../src/main/resources/data/tree_species.csv) | List of species the plugin considers to be valid and uses to infer `leaf_type`. |
| 15_trees_output       | [spatial_stats_5x5.json](../src/main/resources/data/spatial_stats_5x5.json )|Geospatial statistics of `leaf_type` aggregated by 5°×5° cells. Also includes most popular species for each grid cell. |
| 15_trees_output       | [map_leaf_types.png](../docs/map_leaf_types.png)  | Visual representation of the above-mentioned json file|
| 17_seedthree_textures | [*.png](../src/main/resources/textures/trees/) | Tree textures, produced via SeedThree library  |
| 17_seedthree_textures | [provenance.csv](../src/main/resources/textures/trees/provenance.csv) | This file contains information about tree textures license and attribution |
| 17_seedthree_textures | [assets_trees.mapcss](../src/main/resources/assets_trees.mapcss) | MapCSS rules for generated tree textures, to map textures with species names |
|17_seedthree_textures | [seedthree_coverage.md](../docs/seedthree_coverage.md) |A report showing what proportion of trees in OSM are covered by SeedThree presets.|
|30_flags |[*.png](../src/main/resources/textures/flags/)| Rasterised textures for flags, obtained from wikidata|
|30_flags |[flag_rules.json](../src/main/resources/data/flag_rules.json)| Inference rules for flags|
|40_wind_generators |[turbine_rules.json](../src/main/resources/data/turbine_rules.json)|Inference rules for wind turbines|
|40_wind_generators |[turbine_models.md](../docs/turbine_models.md) | A report containing data on wind turbine models. |

## Notes

*    This pipeline starts with downloading and updating of the global `planet-latest.osm.pbf` file.

*   **Tree Species Data Sourcing:**
    *    The master botanical list is primarily formed by scraping the [OSM Wiki List of Species](https://wiki.openstreetmap.org/wiki/Tag:natural%3Dtree/List_of_Species) using the `misc/fetch_tree_species.py` script. 
	* After scraping, it is enriched from the species values occurring in the actual OpenStreetMap data. Species names from OSM are validated against **WCVP**, Kew's checklist (the data behind [POWO](https://powo.science.kew.org/)).
	* Suggestions for corrections in OSM are made, and osm-xml files for corrections are created (split into 5000-element chunks). However, those corrections are not uploaded to OSM automatically, but should be uploaded manually via JOSM (we do not want to create an automated OSM corrector, just fix problems which bother us).
	* The final species list is placed in the plugin's resources ('src/main/resources/data/tree_species.csv') to drive the 3D rendering engine.
	* The geographic vegetation statistics ('spatial_stats_5x5.json') are visualized as a world map by `make_tree_map.py` and published to `docs/map_leaf_types.png`. The map is a quick sanity check of the statistics: a wrong dominant leaf type in a cell means either bad OSM data or a bug in the analysis.
	
*   **Tree Billboard Texture Generation (`misc/tree_billboards/`):**
    *   Bakes transparent tree textures from the external [SeedThree](https://github.com/SkyeShark/SeedThree) generator; 
	    * Luckily, SeedThree is biologically grounded and respects Latin species names. A report is generated to check species coverage.
    *   SeedThree is not vendored. If missing, initialize:
        `git clone https://github.com/SkyeShark/SeedThree D:\src\SeedThree` then `npm install` inside it
        (or point `SEEDTHREE_DIR` at an existing checkout; `CHROME_PATH` overrides the browser).
        Without them the bake target fails.
    *   **The bake needs a local patch in the SeedThree checkout**: apply
        `misc/tree_billboards/seedthree-bake-light-rig.patch` (pinned to rev `fd3c5782`) with
        `git -C D:\src\SeedThree apply <patch>`, and leave it uncommitted; `git apply -R` undoes.
        Without it the bake stops with a clear message (only `--light flat` runs unpatched) —
        we never ship flat, unlit crowns. Re-apply after every `git pull` in SeedThree and
        re-bake: textures and generator rev must match.
        SeedThree bakes a flat white albedo because its own engine re-lights it; our plugin
        draws the PNG with no lighting at all, so an unpatched bake is a flat-colour crown.
        The patch adds `opts.lightRig` (sky/ground gradient + shadow-casting sun) to
        `bakeGroupToTextures()`. Upstream PR text:
        [docs/dev/SEEDTHREE_BAKE_LIGHT_RIG_PR.md](../docs/dev/SEEDTHREE_BAKE_LIGHT_RIG_PR.md).

   
*   **Buildings** are processed in order to create a file with "smart defaults" values. This part (`20_buildings`) is highly experimental and not yet used by the plugin itself.

---
The Urban Eye is watching you!