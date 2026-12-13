# OSM species vs SeedThree coverage

To generate tree textures, the plugin uses the [SeedThree](https://github.com/SkyeShark/SeedThree) library. This report shows how well (or poorly) the SeedThree presets cover the tree species found in OSM.

|  | OSM/UrbanEye | SeedThree
|---|---:|---:|
**Known species** | 2,105 | 33|
**Trees covered** | 100% | **42.5%**|

Trees getting species-specific model from a SeedThree preset: <br />
█████████████████░░░░░░░░░░░░░░░░░░░░░░░
**42.5%**

The share is counted over the **2,071,784** trees whose `species` value is [a species the plugin knows](tree_species.md). The other 67,640 trees carry a value that is not in that list — 6,822 more species names, mostly typos, one-worders and cultivars — and cannot get a species-specific model at all.

## Top 150 OSM species
These 150 are the most popular species among the ones the plugin knows. They cover 90% of the trees carrying a valid `species` tag. <br /> **23** of these species have a preset, so within them **47%** of the trees get a species-specific model.

| # | species (OSM) | occurrences | SeedThree coverage | texture |
|---:|---|---:|---|---|
| 1 | Platanus × hispanica | 139304 | yes, exact (`londonPlane`) | <img src="../src/main/resources/textures/trees/Platanus_hispanica_01.png" width="128" alt="Platanus_hispanica_01.png"> |
| 2 | Acer platanoides | 119925 | yes, exact (`norwayMaple`) | <img src="../src/main/resources/textures/trees/Acer_platanoides_01.png" width="128" alt="Acer_platanoides_01.png"> |
| 3 | Quercus robur | 88264 | yes, exact (`englishOak`) | <img src="../src/main/resources/textures/trees/Quercus_robur_01.png" width="128" alt="Quercus_robur_01.png"> |
| 4 | Tilia cordata | 79176 | yes, exact (`smallLeavedLime`) | <img src="../src/main/resources/textures/trees/Tilia_cordata_01.png" width="128" alt="Tilia_cordata_01.png"> |
| 5 | Tilia × europaea | 74680 | yes, exact (`commonLime`) | <img src="../src/main/resources/textures/trees/Tilia_europaea_01.png" width="128" alt="Tilia_europaea_01.png"> |
| 6 | Aesculus hippocastanum | 68587 | yes, exact (`horseChestnut`) | <img src="../src/main/resources/textures/trees/Aesculus_hippocastanum_01.png" width="128" alt="Aesculus_hippocastanum_01.png"> |
| 7 | Fraxinus excelsior | 53219 | yes, exact (`europeanAsh`) | <img src="../src/main/resources/textures/trees/Fraxinus_excelsior_01.png" width="128" alt="Fraxinus_excelsior_01.png"> |
| 8 | Acer pseudoplatanus | 47874 | yes, exact (`sycamoreMaple`) | <img src="../src/main/resources/textures/trees/Acer_pseudoplatanus_01.png" width="128" alt="Acer_pseudoplatanus_01.png"> |
| 9 | Carpinus betulus | 40486 | yes, exact (`commonHornbeam`) | <img src="../src/main/resources/textures/trees/Carpinus_betulus_01.png" width="128" alt="Carpinus_betulus_01.png"> |
| 10 | Juglans regia | 38416 | yes, exact (`walnut`) | <img src="../src/main/resources/textures/trees/Juglans_regia_01.png" width="128" alt="Juglans_regia_01.png"> |
| 11 | Olea europaea | 38308 | yes, exact (`olive`) | <img src="../src/main/resources/textures/trees/Olea_europaea_01.png" width="128" alt="Olea_europaea_01.png"> |
| 12 | Robinia pseudoacacia | 37929 | no |  |
| 13 | Celtis australis | 33007 | no |  |
| 14 | Betula pendula | 31761 | no |  |
| 15 | Acer campestre | 31676 | no |  |
| 16 | Tilia platyphyllos | 29186 | no |  |
| 17 | Populus nigra | 26254 | no |  |
| 18 | Gleditsia triacanthos | 26246 | no |  |
| 19 | Tilia tomentosa | 21726 | no |  |
| 20 | Quercus rubra | 20350 | no |  |
| 21 | Styphnolobium japonicum | 20024 | no |  |
| 22 | Prunus cerasifera | 19159 | no |  |
| 23 | Acer saccharum | 19144 | no |  |
| 24 | Cocos nucifera | 18773 | no |  |
| 25 | Acer saccharinum | 18038 | no |  |
| 26 | Acer rubrum | 17990 | yes, exact (`redMaple`) | <img src="../src/main/resources/textures/trees/Acer_rubrum_01.png" width="128" alt="Acer_rubrum_01.png"> |
| 27 | Pyrus calleryana | 17845 | no |  |
| 28 | Prunus avium | 17704 | yes, exact (`cherry`) | <img src="../src/main/resources/textures/trees/Prunus_avium_01.png" width="128" alt="Prunus_avium_01.png"> |
| 29 | Fagus sylvatica | 16705 | no |  |
| 30 | Pinus nigra | 15395 | no |  |
| 31 | Ginkgo biloba | 14652 | no |  |
| 32 | Prunus serrulata | 14532 | no |  |
| 33 | Cupressus sempervirens | 14439 | no |  |
| 34 | Liquidambar styraciflua | 14434 | yes, exact (`sweetgum`) | <img src="../src/main/resources/textures/trees/Liquidambar_styraciflua_01.png" width="128" alt="Liquidambar_styraciflua_01.png"> |
| 35 | Quercus ilex | 13466 | no |  |
| 36 | Acer negundo | 13375 | no |  |
| 37 | Corylus colurna | 12846 | no |  |
| 38 | Adansonia grandidieri | 12807 | no |  |
| 39 | Fraxinus americana | 12747 | no |  |
| 40 | Fraxinus pennsylvanica | 12504 | no |  |
| 41 | Pinus pinea | 12392 | no |  |
| 42 | Bertholletia excelsa | 11960 | no |  |
| 43 | Pinus sylvestris | 11603 | no |  |
| 44 | Picea pungens | 10277 | no |  |
| 45 | Fraxinus angustifolia | 10001 | no |  |
| 46 | Citrus × aurantium | 9678 | no |  |
| 47 | Phoenix canariensis | 9618 | no |  |
| 48 | Populus alba | 9353 | no |  |
| 49 | Malus domestica | 9210 | yes, exact (`apple`) | <img src="../src/main/resources/textures/trees/Malus_domestica_01.png" width="128" alt="Malus_domestica_01.png"> |
| 50 | Alnus glutinosa | 8719 | no |  |
| 51 | Castanea sativa | 8578 | no |  |
| 52 | Aesculus × carnea | 8451 | no |  |
| 53 | Platanus orientalis | 8334 | no |  |
| 54 | Hedlundia intermedia | 8032 | no |  |
| 55 | Taxus baccata | 7938 | no |  |
| 56 | Picea abies | 7759 | no |  |
| 57 | Salix alba | 7718 | no |  |
| 58 | Fraxinus ornus | 7177 | no |  |
| 59 | Washingtonia filifera | 7166 | no |  |
| 60 | Sorbus aucuparia | 7153 | no |  |
| 61 | Phoenix dactylifera | 7125 | yes, exact (`datePalm`) | <img src="../src/main/resources/textures/trees/Phoenix_dactylifera_01.png" width="128" alt="Phoenix_dactylifera_01.png"> |
| 62 | Syringa reticulata | 6957 | no |  |
| 63 | Tilia × euchlora | 6868 | no |  |
| 64 | Liriodendron tulipifera | 6819 | yes, exact (`tulipPoplar`) | <img src="../src/main/resources/textures/trees/Liriodendron_tulipifera_01.png" width="128" alt="Liriodendron_tulipifera_01.png"> |
| 65 | Quercus palustris | 6429 | no |  |
| 66 | Cercis siliquastrum | 6404 | no |  |
| 67 | Prunus × yedoensis | 6281 | no |  |
| 68 | Eucalyptus leucoxylon | 6065 | no |  |
| 69 | Picea glauca | 6000 | no |  |
| 70 | Aria edulis | 6000 | no |  |
| 71 | Ulmus americana | 5922 | no |  |
| 72 | Jubaea chilensis | 5910 | no |  |
| 73 | Quercus cerris | 5873 | no |  |
| 74 | Lagerstroemia indica | 5605 | no |  |
| 75 | Thuja occidentalis | 5282 | no |  |
| 76 | Camphora officinarum | 5266 | no |  |
| 77 | Cedrus atlantica | 5010 | no |  |
| 78 | Catalpa bignonioides | 4965 | no |  |
| 79 | Magnolia grandiflora | 4879 | no |  |
| 80 | Ailanthus altissima | 4873 | no |  |
| 81 | Koelreuteria paniculata | 4840 | no |  |
| 82 | Zelkova serrata | 4633 | no |  |
| 83 | Prunus domestica | 4544 | no |  |
| 84 | Morus alba | 4494 | no |  |
| 85 | Crataegus monogyna | 4442 | no |  |
| 86 | Acer × freemanii | 4365 | no |  |
| 87 | Ulmus pumila | 4183 | no |  |
| 88 | Acer tataricum | 4116 | no |  |
| 89 | Pyrus communis | 4102 | no |  |
| 90 | Trachycarpus fortunei | 3985 | no |  |
| 91 | Melia azedarach | 3973 | no |  |
| 92 | Eucalyptus camaldulensis | 3922 | no |  |
| 93 | Populus × canadensis | 3889 | no |  |
| 94 | Chamaecyparis lawsoniana | 3848 | no |  |
| 95 | Tilia americana | 3691 | no |  |
| 96 | Cedrus deodara | 3687 | no |  |
| 97 | Ulmus glabra | 3664 | no |  |
| 98 | Salix babylonica | 3618 | yes, exact (`weepingWillow`) | <img src="../src/main/resources/textures/trees/Salix_babylonica_01.png" width="128" alt="Salix_babylonica_01.png"> |
| 99 | Melaleuca armillaris | 3593 | no |  |
| 100 | Platanus occidentalis | 3511 | yes, exact (`americanSycamore`) | <img src="../src/main/resources/textures/trees/Platanus_occidentalis_01.png" width="128" alt="Platanus_occidentalis_01.png"> |
| 101 | Persea americana | 3496 | no |  |
| 102 | Roystonea regia | 3338 | no |  |
| 103 | Ulmus minor | 3332 | no |  |
| 104 | Quercus pubescens | 3323 | no |  |
| 105 | Quercus petraea | 3227 | no |  |
| 106 | Azadirachta indica | 3133 | no |  |
| 107 | Juglans nigra | 3116 | no |  |
| 108 | Cormus domestica | 3063 | no |  |
| 109 | Pinus strobus | 3059 | no |  |
| 110 | Melaleuca viminalis | 3004 | no |  |
| 111 | Quercus suber | 3002 | no |  |
| 112 | Mangifera indica | 2955 | no |  |
| 113 | Alnus cordata | 2941 | no |  |
| 114 | Crataegus laevigata | 2863 | no |  |
| 115 | Lophostemon confertus | 2820 | no |  |
| 116 | Celtis occidentalis | 2693 | no |  |
| 117 | Jacaranda mimosifolia | 2652 | no |  |
| 118 | Ilex aquifolium | 2652 | no |  |
| 119 | Corymbia maculata | 2649 | no |  |
| 120 | Populus tremula | 2605 | no |  |
| 121 | Populus × canescens | 2582 | no |  |
| 122 | Ostrya carpinifolia | 2580 | no |  |
| 123 | Betula pubescens | 2559 | no |  |
| 124 | Prunus padus | 2515 | no |  |
| 125 | Pseudotsuga menziesii | 2473 | yes, exact (`douglasFir`) | <img src="../src/main/resources/textures/trees/Pseudotsuga_menziesii_01.png" width="128" alt="Pseudotsuga_menziesii_01.png"> |
| 126 | Artocarpus altilis | 2405 | no |  |
| 127 | Vachellia tortilis | 2378 | no |  |
| 128 | Ilex rotunda | 2374 | no |  |
| 129 | Betula papyrifera | 2343 | yes, exact (`paperBirch`) | <img src="../src/main/resources/textures/trees/Betula_papyrifera_01.png" width="128" alt="Betula_papyrifera_01.png"> |
| 130 | Ligustrum japonicum | 2321 | no |  |
| 131 | Paulownia tomentosa | 2314 | no |  |
| 132 | Quercus macrocarpa | 2311 | no |  |
| 133 | Sequoiadendron giganteum | 2293 | no |  |
| 134 | Prunus virginiana | 2250 | no |  |
| 135 | Quercus alba | 2201 | yes, exact (`whiteOak`) | <img src="../src/main/resources/textures/trees/Quercus_alba_01.png" width="128" alt="Quercus_alba_01.png"> |
| 136 | Betula utilis | 2200 | no |  |
| 137 | Platycladus orientalis | 2180 | no |  |
| 138 | Quercus bicolor | 2144 | no |  |
| 139 | Prunus cerasus | 2121 | no |  |
| 140 | Ligustrum lucidum | 2078 | no |  |
| 141 | Livistona chinensis | 2074 | no |  |
| 142 | Morus nigra | 2042 | no |  |
| 143 | Eucalyptus cladocalyx | 2035 | no |  |
| 144 | Sabal palmetto | 1963 | no |  |
| 145 | Acacia implexa | 1960 | no |  |
| 146 | Ficus carica | 1941 | yes, exact (`fig`) | <img src="../src/main/resources/textures/trees/Ficus_carica_01.png" width="128" alt="Ficus_carica_01.png"> |
| 147 | Tipuana tipu | 1900 | no |  |
| 148 | Taxodium distichum | 1883 | no |  |
| 149 | Melaleuca styphelioides | 1839 | no |  |
| 150 | Araucaria heterophylla | 1729 | no |  |

## All SeedThree presets, by OSM occurrences
Both the rank and the occurrences are counted over the known species, the very same set as in the table above, so the two tables cannot disagree.

| OSM rank | Latin | OSM occurrences | preset | biome / foliage | MapCSS rule | texture |
|---:|---|---:|---|---|---|---|
| 1 | Platanus × hispanica | 139304 | `londonPlane` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Platanus_hispanica_01.png" width="128" alt="Platanus_hispanica_01.png"> |
| 2 | Acer platanoides | 119925 | `norwayMaple` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Acer_platanoides_01.png" width="128" alt="Acer_platanoides_01.png"> |
| 3 | Quercus robur | 88264 | `englishOak` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Quercus_robur_01.png" width="128" alt="Quercus_robur_01.png"> |
| 4 | Tilia cordata | 79176 | `smallLeavedLime` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Tilia_cordata_01.png" width="128" alt="Tilia_cordata_01.png"> |
| 5 | Tilia × europaea | 74680 | `commonLime` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Tilia_europaea_01.png" width="128" alt="Tilia_europaea_01.png"> |
| 6 | Aesculus hippocastanum | 68587 | `horseChestnut` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Aesculus_hippocastanum_01.png" width="128" alt="Aesculus_hippocastanum_01.png"> |
| 7 | Fraxinus excelsior | 53219 | `europeanAsh` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Fraxinus_excelsior_01.png" width="128" alt="Fraxinus_excelsior_01.png"> |
| 8 | Acer pseudoplatanus | 47874 | `sycamoreMaple` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Acer_pseudoplatanus_01.png" width="128" alt="Acer_pseudoplatanus_01.png"> |
| 9 | Carpinus betulus | 40486 | `commonHornbeam` | temperate / sprayClusters | yes | <img src="../src/main/resources/textures/trees/Carpinus_betulus_01.png" width="128" alt="Carpinus_betulus_01.png"> |
| 10 | Juglans regia | 38416 | `walnut` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Juglans_regia_01.png" width="128" alt="Juglans_regia_01.png"> |
| 11 | Olea europaea | 38308 | `olive` | desert / leaves | yes | <img src="../src/main/resources/textures/trees/Olea_europaea_01.png" width="128" alt="Olea_europaea_01.png"> |
| 26 | Acer rubrum | 17990 | `redMaple` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Acer_rubrum_01.png" width="128" alt="Acer_rubrum_01.png"> |
| 28 | Prunus avium | 17704 | `cherry` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Prunus_avium_01.png" width="128" alt="Prunus_avium_01.png"> |
| 34 | Liquidambar styraciflua | 14434 | `sweetgum` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Liquidambar_styraciflua_01.png" width="128" alt="Liquidambar_styraciflua_01.png"> |
| 49 | Malus domestica | 9210 | `apple` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Malus_domestica_01.png" width="128" alt="Malus_domestica_01.png"> |
| 61 | Phoenix dactylifera | 7125 | `datePalm` | desert / fronds | yes | <img src="../src/main/resources/textures/trees/Phoenix_dactylifera_01.png" width="128" alt="Phoenix_dactylifera_01.png"> |
| 64 | Liriodendron tulipifera | 6819 | `tulipPoplar` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Liriodendron_tulipifera_01.png" width="128" alt="Liriodendron_tulipifera_01.png"> |
| 98 | Salix babylonica | 3618 | `weepingWillow` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Salix_babylonica_01.png" width="128" alt="Salix_babylonica_01.png"> |
| 100 | Platanus occidentalis | 3511 | `americanSycamore` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Platanus_occidentalis_01.png" width="128" alt="Platanus_occidentalis_01.png"> |
| 125 | Pseudotsuga menziesii | 2473 | `douglasFir` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Pseudotsuga_menziesii_01.png" width="128" alt="Pseudotsuga_menziesii_01.png"> |
| 129 | Betula papyrifera | 2343 | `paperBirch` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Betula_papyrifera_01.png" width="128" alt="Betula_papyrifera_01.png"> |
| 135 | Quercus alba | 2201 | `whiteOak` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Quercus_alba_01.png" width="128" alt="Quercus_alba_01.png"> |
| 146 | Ficus carica | 1941 | `fig` | desert / leaves | yes | <img src="../src/main/resources/textures/trees/Ficus_carica_01.png" width="128" alt="Ficus_carica_01.png"> |
| 186 | Populus tremuloides | 1178 | `quakingAspen` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Populus_tremuloides_01.png" width="128" alt="Populus_tremuloides_01.png"> |
| 241 | Cornus florida | 734 | `floweringDogwood` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Cornus_florida_01.png" width="128" alt="Cornus_florida_01.png"> |
| 279 | Pinus taeda | 488 | `loblolly` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Pinus_taeda_01.png" width="128" alt="Pinus_taeda_01.png"> |
| 321 | Punica granatum | 343 | `pomegranate` | desert / leaves | yes | <img src="../src/main/resources/textures/trees/Punica_granatum_01.png" width="128" alt="Punica_granatum_01.png"> |
| 340 | Juniperus communis | 298 | `commonJuniper` | temperate / sprayClusters | yes | <img src="../src/main/resources/textures/trees/Juniperus_communis_01.png" width="128" alt="Juniperus_communis_01.png"> |
| 390 | Pinus ponderosa | 197 | `pine` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Pinus_ponderosa_01.png" width="128" alt="Pinus_ponderosa_01.png"> |
| 391 | Fagus grandifolia | 196 | `americanBeech` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Fagus_grandifolia_01.png" width="128" alt="Fagus_grandifolia_01.png"> |
| 402 | Carnegiea gigantea | 187 | `saguaro` | desert / rosette | yes | <img src="../src/main/resources/textures/trees/Carnegiea_gigantea_01.png" width="128" alt="Carnegiea_gigantea_01.png"> |
| 993 | Yucca brevifolia | 14 | `joshuaTree` | desert / rosette | yes | <img src="../src/main/resources/textures/trees/Yucca_brevifolia_01.png" width="128" alt="Yucca_brevifolia_01.png"> |
| 1290 | Tamarix aphylla | 6 | `tamarisk` | desert / leaves | yes | <img src="../src/main/resources/textures/trees/Tamarix_aphylla_01.png" width="128" alt="Tamarix_aphylla_01.png"> |
| - | Vaccinium myrtillus | 0 | `bilberry` | temperate / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Vaccinium_myrtillus_01.png" width="128" alt="Vaccinium_myrtillus_01.png"> |
| - | Rubus idaeus | 0 | `raspberry` | temperate / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Rubus_idaeus_01.png" width="128" alt="Rubus_idaeus_01.png"> |
| - | Larrea tridentata | 0 | `creosote` | desert / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Larrea_tridentata_01.png" width="128" alt="Larrea_tridentata_01.png"> |
| - | Coleogyne ramosissima | 0 | `blackbrush` | desert / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Coleogyne_ramosissima_01.png" width="128" alt="Coleogyne_ramosissima_01.png"> |
| - | Artemisia tridentata | 0 | `sagebrush` | desert / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Artemisia_tridentata_01.png" width="128" alt="Artemisia_tridentata_01.png"> |

