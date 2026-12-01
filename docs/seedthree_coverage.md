# OSM species vs SeedThree coverage

To generate tree textures, the plugin uses the [SeedThree](https://github.com/SkyeShark/SeedThree) library. This report shows how well (or poorly) the SeedThree presets cover the tree species found in OSM.

|  | OSM/UrbanEye | SeedThree
|---|---:|---:|
**Known species** | 2,025 | 33|
**Trees covered** | 100% | **42.6%**|

Trees getting species-specific model from a SeedThree preset: <br />
█████████████████░░░░░░░░░░░░░░░░░░░░░░░
**42.6%**

The share is counted over the **2,067,210** trees whose `species` value is [a species the plugin knows](tree_species.md). The other 69,236 trees carry a value that is not in that list — 6,927 more species names, mostly typos, one-worders and cultivars — and cannot get a species-specific model at all.

## Top 150 OSM species
These 150 are the most popular species among the ones the plugin knows. They cover 90% of the trees carrying a valid `species` tag. <br /> **23** of these species have a preset, so within them **47%** of the trees get a species-specific model.

| # | species (OSM) | occurrences | SeedThree coverage | texture |
|---:|---|---:|---|---|
| 1 | Platanus × hispanica | 138960 | yes, exact (`londonPlane`) | <img src="../src/main/resources/textures/trees/Platanus_hispanica_01.png" width="128" alt="Platanus_hispanica_01.png"> |
| 2 | Acer platanoides | 119889 | yes, exact (`norwayMaple`) | <img src="../src/main/resources/textures/trees/Acer_platanoides_01.png" width="128" alt="Acer_platanoides_01.png"> |
| 3 | Quercus robur | 87950 | yes, exact (`englishOak`) | <img src="../src/main/resources/textures/trees/Quercus_robur_01.png" width="128" alt="Quercus_robur_01.png"> |
| 4 | Tilia cordata | 79106 | yes, exact (`smallLeavedLime`) | <img src="../src/main/resources/textures/trees/Tilia_cordata_01.png" width="128" alt="Tilia_cordata_01.png"> |
| 5 | Tilia × europaea | 74567 | yes, exact (`commonLime`) | <img src="../src/main/resources/textures/trees/Tilia_europaea_01.png" width="128" alt="Tilia_europaea_01.png"> |
| 6 | Aesculus hippocastanum | 68544 | yes, exact (`horseChestnut`) | <img src="../src/main/resources/textures/trees/Aesculus_hippocastanum_01.png" width="128" alt="Aesculus_hippocastanum_01.png"> |
| 7 | Fraxinus excelsior | 53206 | yes, exact (`europeanAsh`) | <img src="../src/main/resources/textures/trees/Fraxinus_excelsior_01.png" width="128" alt="Fraxinus_excelsior_01.png"> |
| 8 | Acer pseudoplatanus | 47863 | yes, exact (`sycamoreMaple`) | <img src="../src/main/resources/textures/trees/Acer_pseudoplatanus_01.png" width="128" alt="Acer_pseudoplatanus_01.png"> |
| 9 | Carpinus betulus | 40456 | yes, exact (`commonHornbeam`) | <img src="../src/main/resources/textures/trees/Carpinus_betulus_01.png" width="128" alt="Carpinus_betulus_01.png"> |
| 10 | Juglans regia | 38400 | yes, exact (`walnut`) | <img src="../src/main/resources/textures/trees/Juglans_regia_01.png" width="128" alt="Juglans_regia_01.png"> |
| 11 | Olea europaea | 38296 | yes, exact (`olive`) | <img src="../src/main/resources/textures/trees/Olea_europaea_01.png" width="128" alt="Olea_europaea_01.png"> |
| 12 | Robinia pseudoacacia | 37860 | no |  |
| 13 | Celtis australis | 32891 | no |  |
| 14 | Betula pendula | 31707 | no |  |
| 15 | Acer campestre | 31680 | no |  |
| 16 | Tilia platyphyllos | 29127 | no |  |
| 17 | Gleditsia triacanthos | 26244 | no |  |
| 18 | Populus nigra | 26214 | no |  |
| 19 | Tilia tomentosa | 21728 | no |  |
| 20 | Quercus rubra | 20265 | no |  |
| 21 | Styphnolobium japonicum | 20015 | no |  |
| 22 | Acer saccharum | 19144 | no |  |
| 23 | Prunus cerasifera | 19137 | no |  |
| 24 | Cocos nucifera | 18768 | no |  |
| 25 | Acer saccharinum | 18034 | no |  |
| 26 | Acer rubrum | 17995 | yes, exact (`redMaple`) | <img src="../src/main/resources/textures/trees/Acer_rubrum_01.png" width="128" alt="Acer_rubrum_01.png"> |
| 27 | Pyrus calleryana | 17840 | no |  |
| 28 | Prunus avium | 17689 | yes, exact (`cherry`) | <img src="../src/main/resources/textures/trees/Prunus_avium_01.png" width="128" alt="Prunus_avium_01.png"> |
| 29 | Fagus sylvatica | 16686 | no |  |
| 30 | Pinus nigra | 15389 | no |  |
| 31 | Ginkgo biloba | 14606 | no |  |
| 32 | Prunus serrulata | 14531 | no |  |
| 33 | Liquidambar styraciflua | 14421 | yes, exact (`sweetgum`) | <img src="../src/main/resources/textures/trees/Liquidambar_styraciflua_01.png" width="128" alt="Liquidambar_styraciflua_01.png"> |
| 34 | Cupressus sempervirens | 14413 | no |  |
| 35 | Quercus ilex | 13404 | no |  |
| 36 | Acer negundo | 13376 | no |  |
| 37 | Corylus colurna | 12840 | no |  |
| 38 | Adansonia grandidieri | 12807 | no |  |
| 39 | Fraxinus americana | 12749 | no |  |
| 40 | Fraxinus pennsylvanica | 12502 | no |  |
| 41 | Pinus pinea | 12389 | no |  |
| 42 | Bertholletia excelsa | 11960 | no |  |
| 43 | Pinus sylvestris | 11551 | no |  |
| 44 | Picea pungens | 10271 | no |  |
| 45 | Fraxinus angustifolia | 9998 | no |  |
| 46 | Citrus × aurantium | 9669 | no |  |
| 47 | Phoenix canariensis | 9573 | no |  |
| 48 | Populus alba | 9382 | no |  |
| 49 | Malus domestica | 9137 | yes, exact (`apple`) | <img src="../src/main/resources/textures/trees/Malus_domestica_01.png" width="128" alt="Malus_domestica_01.png"> |
| 50 | Alnus glutinosa | 8715 | no |  |
| 51 | Castanea sativa | 8556 | no |  |
| 52 | Aesculus × carnea | 8429 | no |  |
| 53 | Platanus orientalis | 8330 | no |  |
| 54 | Hedlundia intermedia | 8032 | no |  |
| 55 | Taxus baccata | 7917 | no |  |
| 56 | Picea abies | 7757 | no |  |
| 57 | Salix alba | 7690 | no |  |
| 58 | Fraxinus ornus | 7177 | no |  |
| 59 | Sorbus aucuparia | 7147 | no |  |
| 60 | Phoenix dactylifera | 7116 | yes, exact (`datePalm`) | <img src="../src/main/resources/textures/trees/Phoenix_dactylifera_01.png" width="128" alt="Phoenix_dactylifera_01.png"> |
| 61 | Washingtonia filifera | 6979 | no |  |
| 62 | Syringa reticulata | 6957 | no |  |
| 63 | Liriodendron tulipifera | 6813 | yes, exact (`tulipPoplar`) | <img src="../src/main/resources/textures/trees/Liriodendron_tulipifera_01.png" width="128" alt="Liriodendron_tulipifera_01.png"> |
| 64 | Tilia × euchlora | 6660 | no |  |
| 65 | Quercus palustris | 6427 | no |  |
| 66 | Cercis siliquastrum | 6331 | no |  |
| 67 | Prunus × yedoensis | 6225 | no |  |
| 68 | Eucalyptus leucoxylon | 6065 | no |  |
| 69 | Picea glauca | 6000 | no |  |
| 70 | Aria edulis | 6000 | no |  |
| 71 | Ulmus americana | 5923 | no |  |
| 72 | Jubaea chilensis | 5904 | no |  |
| 73 | Quercus cerris | 5870 | no |  |
| 74 | Lagerstroemia indica | 5558 | no |  |
| 75 | Camphora officinarum | 5266 | no |  |
| 76 | Thuja occidentalis | 5258 | no |  |
| 77 | Cedrus atlantica | 5006 | no |  |
| 78 | Catalpa bignonioides | 4960 | no |  |
| 79 | Ailanthus altissima | 4874 | no |  |
| 80 | Magnolia grandiflora | 4853 | no |  |
| 81 | Koelreuteria paniculata | 4838 | no |  |
| 82 | Zelkova serrata | 4584 | no |  |
| 83 | Prunus domestica | 4544 | no |  |
| 84 | Crataegus monogyna | 4443 | no |  |
| 85 | Morus alba | 4427 | no |  |
| 86 | Acer × freemanii | 4366 | no |  |
| 87 | Ulmus pumila | 4168 | no |  |
| 88 | Acer tataricum | 4116 | no |  |
| 89 | Pyrus communis | 4092 | no |  |
| 90 | Trachycarpus fortunei | 3984 | no |  |
| 91 | Melia azedarach | 3940 | no |  |
| 92 | Eucalyptus camaldulensis | 3922 | no |  |
| 93 | Populus × canadensis | 3886 | no |  |
| 94 | Chamaecyparis lawsoniana | 3837 | no |  |
| 95 | Tilia americana | 3691 | no |  |
| 96 | Cedrus deodara | 3683 | no |  |
| 97 | Salix babylonica | 3610 | yes, exact (`weepingWillow`) | <img src="../src/main/resources/textures/trees/Salix_babylonica_01.png" width="128" alt="Salix_babylonica_01.png"> |
| 98 | Melaleuca armillaris | 3593 | no |  |
| 99 | Platanus occidentalis | 3511 | yes, exact (`americanSycamore`) | <img src="../src/main/resources/textures/trees/Platanus_occidentalis_01.png" width="128" alt="Platanus_occidentalis_01.png"> |
| 100 | Persea americana | 3495 | no |  |
| 101 | Ulmus glabra | 3471 | no |  |
| 102 | Roystonea regia | 3338 | no |  |
| 103 | Ulmus minor | 3329 | no |  |
| 104 | Quercus pubescens | 3323 | no |  |
| 105 | Quercus petraea | 3213 | no |  |
| 106 | Azadirachta indica | 3145 | no |  |
| 107 | Juglans nigra | 3118 | no |  |
| 108 | Cormus domestica | 3092 | no |  |
| 109 | Pinus strobus | 3059 | no |  |
| 110 | Melaleuca viminalis | 3004 | no |  |
| 111 | Quercus suber | 2997 | no |  |
| 112 | Mangifera indica | 2952 | no |  |
| 113 | Alnus cordata | 2941 | no |  |
| 114 | Crataegus laevigata | 2862 | no |  |
| 115 | Lophostemon confertus | 2820 | no |  |
| 116 | Celtis occidentalis | 2693 | no |  |
| 117 | Corymbia maculata | 2649 | no |  |
| 118 | Ilex aquifolium | 2643 | no |  |
| 119 | Jacaranda mimosifolia | 2632 | no |  |
| 120 | Populus tremula | 2598 | no |  |
| 121 | Populus × canescens | 2582 | no |  |
| 122 | Ostrya carpinifolia | 2578 | no |  |
| 123 | Betula pubescens | 2559 | no |  |
| 124 | Prunus padus | 2515 | no |  |
| 125 | Pseudotsuga menziesii | 2462 | yes, exact (`douglasFir`) | <img src="../src/main/resources/textures/trees/Pseudotsuga_menziesii_01.png" width="128" alt="Pseudotsuga_menziesii_01.png"> |
| 126 | Artocarpus altilis | 2405 | no |  |
| 127 | Vachellia tortilis | 2378 | no |  |
| 128 | Ilex rotunda | 2374 | no |  |
| 129 | Betula papyrifera | 2343 | yes, exact (`paperBirch`) | <img src="../src/main/resources/textures/trees/Betula_papyrifera_01.png" width="128" alt="Betula_papyrifera_01.png"> |
| 130 | Ligustrum japonicum | 2321 | no |  |
| 131 | Quercus macrocarpa | 2315 | no |  |
| 132 | Paulownia tomentosa | 2314 | no |  |
| 133 | Sequoiadendron giganteum | 2275 | no |  |
| 134 | Prunus virginiana | 2250 | no |  |
| 135 | Quercus alba | 2201 | yes, exact (`whiteOak`) | <img src="../src/main/resources/textures/trees/Quercus_alba_01.png" width="128" alt="Quercus_alba_01.png"> |
| 136 | Betula utilis | 2200 | no |  |
| 137 | Platycladus orientalis | 2180 | no |  |
| 138 | Quercus bicolor | 2144 | no |  |
| 139 | Prunus cerasus | 2120 | no |  |
| 140 | Livistona chinensis | 2074 | no |  |
| 141 | Morus nigra | 2041 | no |  |
| 142 | Eucalyptus cladocalyx | 2035 | no |  |
| 143 | Ligustrum lucidum | 2001 | no |  |
| 144 | Sabal palmetto | 1963 | no |  |
| 145 | Acacia implexa | 1960 | no |  |
| 146 | Ficus carica | 1939 | yes, exact (`fig`) | <img src="../src/main/resources/textures/trees/Ficus_carica_01.png" width="128" alt="Ficus_carica_01.png"> |
| 147 | Taxodium distichum | 1884 | no |  |
| 148 | Tipuana tipu | 1868 | no |  |
| 149 | Melaleuca styphelioides | 1839 | no |  |
| 150 | Allocasuarina verticillata | 1720 | no |  |

## All SeedThree presets, by OSM occurrences
Both the rank and the occurrences are counted over the known species, the very same set as in the table above, so the two tables cannot disagree.

| OSM rank | Latin | OSM occurrences | preset | biome / foliage | MapCSS rule | texture |
|---:|---|---:|---|---|---|---|
| 1 | Platanus × hispanica | 138960 | `londonPlane` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Platanus_hispanica_01.png" width="128" alt="Platanus_hispanica_01.png"> |
| 2 | Acer platanoides | 119889 | `norwayMaple` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Acer_platanoides_01.png" width="128" alt="Acer_platanoides_01.png"> |
| 3 | Quercus robur | 87950 | `englishOak` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Quercus_robur_01.png" width="128" alt="Quercus_robur_01.png"> |
| 4 | Tilia cordata | 79106 | `smallLeavedLime` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Tilia_cordata_01.png" width="128" alt="Tilia_cordata_01.png"> |
| 5 | Tilia × europaea | 74567 | `commonLime` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Tilia_europaea_01.png" width="128" alt="Tilia_europaea_01.png"> |
| 6 | Aesculus hippocastanum | 68544 | `horseChestnut` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Aesculus_hippocastanum_01.png" width="128" alt="Aesculus_hippocastanum_01.png"> |
| 7 | Fraxinus excelsior | 53206 | `europeanAsh` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Fraxinus_excelsior_01.png" width="128" alt="Fraxinus_excelsior_01.png"> |
| 8 | Acer pseudoplatanus | 47863 | `sycamoreMaple` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Acer_pseudoplatanus_01.png" width="128" alt="Acer_pseudoplatanus_01.png"> |
| 9 | Carpinus betulus | 40456 | `commonHornbeam` | temperate / sprayClusters | yes | <img src="../src/main/resources/textures/trees/Carpinus_betulus_01.png" width="128" alt="Carpinus_betulus_01.png"> |
| 10 | Juglans regia | 38400 | `walnut` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Juglans_regia_01.png" width="128" alt="Juglans_regia_01.png"> |
| 11 | Olea europaea | 38296 | `olive` | desert / leaves | yes | <img src="../src/main/resources/textures/trees/Olea_europaea_01.png" width="128" alt="Olea_europaea_01.png"> |
| 26 | Acer rubrum | 17995 | `redMaple` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Acer_rubrum_01.png" width="128" alt="Acer_rubrum_01.png"> |
| 28 | Prunus avium | 17689 | `cherry` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Prunus_avium_01.png" width="128" alt="Prunus_avium_01.png"> |
| 33 | Liquidambar styraciflua | 14421 | `sweetgum` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Liquidambar_styraciflua_01.png" width="128" alt="Liquidambar_styraciflua_01.png"> |
| 49 | Malus domestica | 9137 | `apple` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Malus_domestica_01.png" width="128" alt="Malus_domestica_01.png"> |
| 60 | Phoenix dactylifera | 7116 | `datePalm` | desert / fronds | yes | <img src="../src/main/resources/textures/trees/Phoenix_dactylifera_01.png" width="128" alt="Phoenix_dactylifera_01.png"> |
| 63 | Liriodendron tulipifera | 6813 | `tulipPoplar` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Liriodendron_tulipifera_01.png" width="128" alt="Liriodendron_tulipifera_01.png"> |
| 97 | Salix babylonica | 3610 | `weepingWillow` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Salix_babylonica_01.png" width="128" alt="Salix_babylonica_01.png"> |
| 99 | Platanus occidentalis | 3511 | `americanSycamore` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Platanus_occidentalis_01.png" width="128" alt="Platanus_occidentalis_01.png"> |
| 125 | Pseudotsuga menziesii | 2462 | `douglasFir` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Pseudotsuga_menziesii_01.png" width="128" alt="Pseudotsuga_menziesii_01.png"> |
| 129 | Betula papyrifera | 2343 | `paperBirch` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Betula_papyrifera_01.png" width="128" alt="Betula_papyrifera_01.png"> |
| 135 | Quercus alba | 2201 | `whiteOak` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Quercus_alba_01.png" width="128" alt="Quercus_alba_01.png"> |
| 146 | Ficus carica | 1939 | `fig` | desert / leaves | yes | <img src="../src/main/resources/textures/trees/Ficus_carica_01.png" width="128" alt="Ficus_carica_01.png"> |
| 186 | Populus tremuloides | 1178 | `quakingAspen` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Populus_tremuloides_01.png" width="128" alt="Populus_tremuloides_01.png"> |
| 241 | Cornus florida | 734 | `floweringDogwood` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Cornus_florida_01.png" width="128" alt="Cornus_florida_01.png"> |
| 278 | Pinus taeda | 488 | `loblolly` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Pinus_taeda_01.png" width="128" alt="Pinus_taeda_01.png"> |
| 319 | Punica granatum | 343 | `pomegranate` | desert / leaves | yes | <img src="../src/main/resources/textures/trees/Punica_granatum_01.png" width="128" alt="Punica_granatum_01.png"> |
| 339 | Juniperus communis | 298 | `commonJuniper` | temperate / sprayClusters | yes | <img src="../src/main/resources/textures/trees/Juniperus_communis_01.png" width="128" alt="Juniperus_communis_01.png"> |
| 388 | Fagus grandifolia | 197 | `americanBeech` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Fagus_grandifolia_01.png" width="128" alt="Fagus_grandifolia_01.png"> |
| 389 | Pinus ponderosa | 197 | `pine` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Pinus_ponderosa_01.png" width="128" alt="Pinus_ponderosa_01.png"> |
| 845 | Carnegiea gigantea | 24 | `saguaro` | desert / rosette | yes | <img src="../src/main/resources/textures/trees/Carnegiea_gigantea_01.png" width="128" alt="Carnegiea_gigantea_01.png"> |
| 990 | Yucca brevifolia | 14 | `joshuaTree` | desert / rosette | yes | <img src="../src/main/resources/textures/trees/Yucca_brevifolia_01.png" width="128" alt="Yucca_brevifolia_01.png"> |
| 1285 | Tamarix aphylla | 6 | `tamarisk` | desert / leaves | yes | <img src="../src/main/resources/textures/trees/Tamarix_aphylla_01.png" width="128" alt="Tamarix_aphylla_01.png"> |
| - | Vaccinium myrtillus | 0 | `bilberry` | temperate / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Vaccinium_myrtillus_01.png" width="128" alt="Vaccinium_myrtillus_01.png"> |
| - | Rubus idaeus | 0 | `raspberry` | temperate / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Rubus_idaeus_01.png" width="128" alt="Rubus_idaeus_01.png"> |
| - | Larrea tridentata | 0 | `creosote` | desert / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Larrea_tridentata_01.png" width="128" alt="Larrea_tridentata_01.png"> |
| - | Coleogyne ramosissima | 0 | `blackbrush` | desert / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Coleogyne_ramosissima_01.png" width="128" alt="Coleogyne_ramosissima_01.png"> |
| - | Artemisia tridentata | 0 | `sagebrush` | desert / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Artemisia_tridentata_01.png" width="128" alt="Artemisia_tridentata_01.png"> |

