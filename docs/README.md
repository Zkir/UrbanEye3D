# Project Documentation and Reports

The project keeps a number of generated reports and data inventories in `docs/`. Most of them are produced automatically by `mvn test` or by the [`misc` data pipeline](misc/AGENTS.md), so please regenerate them rather than editing them by hand.

| Report | Description | Generated / maintained by |
| :--- | :--- | :--- |
| [Supported features](features.md) | OSM tags, roof shapes and rendering rules supported by the plugin. | Maintained manually; validated against `taginfo.json` by `TagInfoGeneratorTest`. |
| [Asset list](ASSET-LIST.md) | Inventory of all 3D models and textures, with previews, face counts, authors and licenses. | `AssetListTest` (previews by `ModelPreviewTest`). |
| [Translation status](translation-status.md) | Translation coverage for each language and presence of compiled `.lang` files. | `I18nStatusTest`. |
| [taginfo project file](taginfo.json) | Machine-readable list of supported OSM tags for [taginfo.openstreetmap.org](https://taginfo.openstreetmap.org/projects/urbaneye3d). | `TagInfoGeneratorTest`. |
| [Tree species database](tree_species.md) | All tree species known to the plugin, with `leaf_type`, `leaf_cycle` and Wikidata links. | `TreeSpeciesReportTest` from `src/main/resources/data/tree_species.csv`. |
| [OSM species vs SeedThree coverage](seedthree_coverage.md) | Which popular OSM tree species have species-specific textures and which are still missing. | `misc` pipeline (`misc/tree_billboards/make_coverage_report.py`). |
| [Wind turbine models](turbine_models.md) | Turbine models with typical height, rotor diameter and power, used to infer missing tags. | `misc/analyze_wind_turbines.py`. |
| [Popular supported tags](dev/popular_supported_tags.md) | Most frequent OSM node tags already supported by the plugin, with usage counts. | `misc/find_missing_tags.py`. |
| [Popular missing tags](dev/popular_missing_tags.md) | Most frequent OSM node tags not yet supported — candidates for future features. | `misc/find_missing_tags.py`. |
| [Leaf type world map](map_leaf_types.png) | Visual check of `spatial_stats_5x5.json`: dominant leaf type per 5°×5° cell. | `misc/make_tree_map.py`. |

---

The Urban Eye is watching you!  

<img src="images/pic2.jpg" alt="Urban Eye" width="250px" />
