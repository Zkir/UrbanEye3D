# GNU Makefile for the tree analysis project

# Python scripts print Latin names with '×': keep their output encoding fixed,
# independent of the console codepage (otherwise cp850/cp1251 shells crash them).
export PYTHONIOENCODING := utf-8

.PHONY: all clean

# Define the different analysis groupings we want to perform
ANALYSIS_TYPES := species genus leaf_type

# Generate the list of target CSV files from the analysis types
TREE_STATS_FILES := $(patsubst %,data/10_trees/tree_stats_%.csv,$(ANALYSIS_TYPES))

# Default goal, executed when 'make' is run without arguments
#all: $(TREE_STATS_FILES) data/building_analysis_full.csv 
all: data/15_trees_output/tree_species.csv data/15_trees_output/tree_species_invalid.md data/15_trees_output/leaf_type_family_violations.csv data/10_trees/correlations.txt \
         data/15_trees_output/spatial_stats_5x5.json  data/15_trees_output/map_leaf_types.png\
         data/17_seedthree_textures/assets_trees.mapcss data/17_seedthree_textures/coverage.md \
         data/17_seedthree_textures/top_genera.md \
         data/07_tags/popular_missing_tags.md  \
		 data\30_flags\flag_rules.json data\30_flags\images-png.milestone \
		 data/40_wind_generators/turbine_rules.json

# Define the columns to be extracted for the trees CSV
TREE_COLUMNS = id lat lon height circumference age start_date \
               species genus species:wikidata leaf_type leaf_cycle diameter_crown

BUILDING_COLUMNS = id building height building:levels roof:shape roof:height roof:levels 

WING_GEN_COLUMNS = id lat lon generator:type height height:hub rotor:diameter start_date wikidata manufacturer model manufacturer:type generator:output:electricity

FLAG_COLUMNS = id lat lon flag:name subject subject:wikidata country operator brand flag:wikidata flag:colour

data/00_planet/planet-latest.osm.pbf: 
	if not exist data\00_planet mkdir data\00_planet
	cd data\00_planet && aria2c https://planet.openstreetmap.org/pbf/planet-latest.osm.pbf.torrent --seed-time=0
	cd data\00_planet && ren planet-*.osm.pbf planet-latest.osm.pbf
	
data/00_planet/planet-latest-updated.osm.pbf:  data/00_planet/planet-latest.osm.pbf	
	osmupdate data\00_planet\planet-latest.osm.pbf data\00_planet\planet-latest-updated.osm.pbf -v --base-url=https://planet.maps.mail.ru/replication/

data/05_extracts/trees.osm: data/00_planet/planet-latest-updated.osm.pbf |  data/05_extracts ## Rule extract tree nodes
	osmosis --rbf data/00_planet/planet-latest-updated.osm.pbf --tf accept-nodes natural=tree --tf reject-ways --tf reject-relations --wx data/05_extracts/trees.osm
	
data/05_extracts/buildings.osm: data/00_planet/planet-latest-updated.osm.pbf | data/05_extracts ## Rule extract buildings
	osmosis --rbf data/00_planet/planet-latest-updated.osm.pbf --tf reject-nodes --tf accept-ways building=* --tf accept-ways  building:levels=*  height=* --tf reject-ways building=yes building=no --tf reject-relations --wx data/05_extracts/buildings.osm	
	
data/05_extracts/flags.osm: data/00_planet/planet-latest-updated.osm.pbf |  data/05_extracts ## Rule extract flags
	osmosis --rbf data/00_planet/planet-latest-updated.osm.pbf --tf accept-nodes man_made=flagpole --tf reject-ways --tf reject-relations --wx data/05_extracts/flags.osm	

data/05_extracts/wind_generators.osm: data/00_planet/planet-latest-updated.osm.pbf |  data/05_extracts ## Rule extract flags
	osmosis --rbf data/00_planet/planet-latest-updated.osm.pbf --tf accept-nodes generator:source=wind --tf reject-ways --tf reject-relations --wx data/05_extracts/wind_generators.osm		

# Generic pattern rule to generate any analysis file.
# The stem (%) will be 'species', 'genus', or 'leaf_type'.
data/10_trees/tree_stats_%.csv: data/10_trees/trees.csv 
	python analyze_trees.py --group-by $*

data/03_powo_db/wcvp_dwca.zip: | data/03_powo_db
	cd data\03_powo_db && aria2c https://sftp.kew.org/pub/data-repositories/WCVP/wcvp_dwca.zip

data/03_powo_db/wcvp_index.sqlite: data/03_powo_db/wcvp_dwca.zip
	python wcvpdb.py --build

data/10_trees/trees.csv: data/05_extracts/trees.osm | data/10_trees ## Generate trees CSV from the source OSM file
	python osm_to_csv.py --input $< --output $@ --columns $(TREE_COLUMNS)

data/10_trees/tree_species_curated.csv: data/00_planet/planet-latest-updated.osm.pbf ##fetches 'curated' list of tree species from osm-wiki
	python fetch_tree_species.py
	
data/10_trees/tree_species_all.csv: data/10_trees/trees.csv
	python aggregate_species.py	
	
data/10_trees/correlations.txt: data/10_trees/trees_cleaned.csv
	python cor1.py > $@		
	
data/15_trees_output/tree_synonyms.csv : data/10_trees/tree_species_curated.csv  data/10_trees/tree_stats_species.csv data/03_powo_db/wcvp_index.sqlite | data/15_trees_output	 ## Creates additions to curated list based on actual osm data
	python compare_tree_stats.py
	
data/15_trees_output/tree_species.csv: data/10_trees/tree_species_curated.csv data/15_trees_output/tree_synonyms.csv data/03_powo_db/wcvp_index.sqlite
	python merge_tree_data.py
	copy /b/v/y data\15_trees_output\tree_species.csv ..\src\main\resources\data\

data/15_trees_output/spatial_stats_5x5.json: data/10_trees/trees.csv data/15_trees_output/tree_species.csv
	python spatial_tree_stats.py --grid-size 5.0
	copy /b/v/y data\15_trees_output\spatial_stats_5x5.json ..\src\main\resources\data\
	
data/15_trees_output/map_leaf_types.png: data/15_trees_output/spatial_stats_5x5.json
	python make_tree_map.py data\15_trees_output\spatial_stats_5x5.json  --png $@
	copy /b/v/y data\15_trees_output\map_leaf_types.png ..\docs\

data/15_trees_output/tree_species_invalid.md: data/10_trees/tree_species_all.csv  data/15_trees_output/tree_species.csv data/03_powo_db/wcvp_index.sqlite
	python report_invalid_species.py	

data/15_trees_output/leaf_type_family_violations.csv: data/15_trees_output/tree_species.csv data/03_powo_db/wcvp_index.sqlite
	python verify_leaf_types.py

# Stage 17: SeedThree tree billboard textures (see misc/AGENTS.md, stage 17 section).
# Needs an external SeedThree dependency (default D:\src\SeedThree, `npm install` done,
# seedthree-bake-light-rig.patch applied) and Chrome/Edge with working WebGPU
data/17_seedthree_textures/bake.milestone: data/15_trees_output/tree_species.csv | data/17_seedthree_textures
	python tree_billboards\make_tree_billboards.py --size 512
	touch data\17_seedthree_textures\bake.milestone

data/17_seedthree_textures/assets_trees.mapcss: data/17_seedthree_textures/bake.milestone data/15_trees_output/tree_species.csv data/15_trees_output/tree_synonyms.csv
	python tree_billboards\make_tree_assets.py
	cmd /c "copy /b /v /y data\17_seedthree_textures\assets_trees.mapcss ..\src\main\resources\"
	cmd /c "copy /b /v /y data\17_seedthree_textures\*_01.png ..\src\main\resources\textures\trees\"
	cmd /c "copy /b /v /y data\17_seedthree_textures\provenance.csv ..\src\main\resources\textures\trees\"

data/17_seedthree_textures/coverage.md: data/17_seedthree_textures/assets_trees.mapcss data/10_trees/tree_species_all.csv
	python tree_billboards\make_coverage_report.py
	cmd /c "copy /b /v /y data\17_seedthree_textures\coverage.md ..\docs\seedthree_coverage.md"

data/17_seedthree_textures/top_genera.md: data/17_seedthree_textures/assets_trees.mapcss data/10_trees/tree_species_all.csv
	python tree_billboards\top_genera.py

data/20_buildings/buildings.csv: data/05_extracts/buildings.osm | data/20_buildings
	python osm_to_csv.py --input $< --output $@ --columns $(BUILDING_COLUMNS)

data/20_buildings/building_analysis_full.csv: data/20_buildings/buildings.csv
	python analyze_buildings.py
	
data/30_flags/flags.csv: data/05_extracts/flags.osm | data/30_flags ## Generate wind generator CSV from the source OSM file
	python osm_to_csv.py --input $< --output $@ --columns $(FLAG_COLUMNS)		

data\30_flags\flag_rules_pre.json: data/30_flags/flags.csv
	python analyze_flags.py

data\30_flags\wd_national_flags.csv: | data/30_flags	
	python fetch_wikidata_countries.py
	
data\30_flags\flag_rules.json: data\30_flags\wd_national_flags.csv data\30_flags\flag_rules_pre.json | data/04_wikidata
	python analyze_flags2.py
	cmd /c "copy /b /v /y data\30_flags\flag_rules.json ..\src\main\resources\data\"
	
	
data\30_flags\images-png.milestone:	data\30_flags\flag_rules.json | data/30_flags/images-png
	for %%f in (data\30_flags\images\*.svg) do "C:\Program Files\Inkscape\bin\inkscape.com" "%%f" --export-type=png --export-filename=data\30_flags\images-png\%%~nf.png --export-height=128	
	cmd /c "copy /b /v /y data\30_flags\images-png\*.png ..\src\main\resources\textures\flags\"
	touch data\30_flags\images-png.milestone


data/07_tags/popular_tags.json: data/00_planet/planet-latest.osm.pbf ##it does not really depends on planet.osm, but we want to update it, when we get new planet.
	python get_popular_tags.py	

data/07_tags/popular_missing_tags.md: data/07_tags/popular_tags.json
	python find_missing_tags.py	
	cmd /c "copy /b /v /y data\07_tags\popular_missing_tags.md ..\docs\dev\"
	cmd /c "copy /b /v /y data\07_tags\popular_supported_tags.md ..\docs\dev\"	
	
	
data/40_wind_generators/generators.csv: data/05_extracts/wind_generators.osm | data/40_wind_generators ## Generate wind generator CSV from the source OSM file
	python osm_to_csv.py --input $< --output $@ --columns $(WING_GEN_COLUMNS)	
	
data/40_wind_generators/turbine_rules.json: data/40_wind_generators/generators.csv ## collect statistics for wind generators
	python analyze_wind_turbines.py
	cmd /c "copy /b /v /y data\40_wind_generators\turbine_rules.json ..\src\main\resources\data\"
	cmd /c "copy /b /v /y data\40_wind_generators\turbine_models.md ..\docs\"
	
data:
	@mkdir data
	
data/03_powo_db: | data
	@mkdir data\03_powo_db

data/04_wikidata: | data	
	@mkdir data\04_wikidata
	
data/05_extracts: | data
	@mkdir data\05_extracts
	
data/10_trees :	| data
	@mkdir data\10_trees
	
data/15_trees_output: | data	
	@mkdir data\15_trees_output
	
data/17_seedthree_textures: | data	
	@mkdir data\17_seedthree_textures
	
data/20_buildings: | data	
	@mkdir data\20_buildings
	
data/30_flags: | data
	@mkdir data\30_flags

data/30_flags/images-png: | data/30_flags
	@mkdir data\30_flags\images-png

data/40_wind_generators: | data	
	@mkdir data\40_wind_generators


# Rule to clean up all generated files.
# The '-' prefix ignores errors if files do not exist.
clean:
	rm -f data/*.csv data/*.json data/*.cfg data/*.osm
