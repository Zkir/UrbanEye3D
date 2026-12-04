# Subproject: OSM dataprocessing pipeline

## Operation instructions

- **CRITICAL:** Never run `make clean` or delete any files from  `data`. folder. The most files are very expensive to generate.
- If need to test something, run python scripts directly. 
- Always run `pylint -E ` before reporting readiness of python scripts creation/adjustment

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
    *   The rig parameters live in `LIGHT_RIG` in `make_tree_billboards.py` (tuned by
        visual review; `--light flat` reverts to SeedThree's flat albedo bake). Each baked
        entry of `intermediates/manifest.json` records the rig it used and its measurements
        (`lumMean`, `p10`/`p90`, `spread`, `vgrad`, `share3`), printed per job by `bake.mjs`;
        that is how a re-tune is compared against the shipped textures. An explicit
        `--light` on the command line wins over the rig written into `jobs.json`.
   
*   **Buildings** are processed in order to create a file with "smart defaults" values. This part is highly experimental and not yet used by the plugin itself.

*   **Tag Popularity Analysis:**
    *   `misc/popular_tags.py`: Fetches the most popular tags for nodes from Taginfo API, filters out metadata, and saves them to `misc/data/popular_tags.json`.
    *   `misc/find_missing_tags.py`: Compares popular tags with `docs/taginfo.json` and generates a report (`docs/dev/popular_missing_tags.md`) of popular tags not yet supported by the plugin.
