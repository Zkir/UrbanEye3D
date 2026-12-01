# OSM species vs SeedThree coverage

To generate tree textures, the plugin uses the [SeedThree](https://github.com/SkyeShark/SeedThree) library. This report shows how well (or poorly) the SeedThree presets cover the tree species found in OSM.

|  | OSM/UrbanEye | SeedThree
|---|---:|---:|
**Known species** | 1,956 | 17|
**Trees covered** | 100% | **3.9%**|

Trees getting species-specific model from a SeedThree preset: <br />
██░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░
**3.9%**


## Top 150 OSM species
The 150 most popular species covers 88% of all the trees carrying a `species` tag. <br /> **10** of these species have a preset, so within them **4%** of the trees get a species-specific model.

| # | species (OSM) | occurrences | SeedThree coverage | texture |
|---:|---|---:|---|---|
| 1 | Platanus × hispanica | 138960 | no |  |
| 2 | Acer platanoides | 119889 | no |  |
| 3 | Quercus robur | 87950 | no |  |
| 4 | Tilia cordata | 79106 | no |  |
| 5 | Tilia × europaea | 74567 | no |  |
| 6 | Aesculus hippocastanum | 68544 | no |  |
| 7 | Fraxinus excelsior | 53206 | no |  |
| 8 | Acer pseudoplatanus | 47863 | no |  |
| 9 | Carpinus betulus | 40456 | no |  |
| 10 | Juglans regia | 38400 | no |  |
| 11 | Olea europaea | 38296 | no |  |
| 12 | Robinia pseudoacacia | 37860 | no |  |
| 13 | Celtis australis | 32891 | no |  |
| 14 | Betula pendula | 31707 | no |  |
| 15 | Acer campestre | 31680 | no |  |
| 16 | Tilia platyphyllos | 28562 | no |  |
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
| 28 | Prunus avium | 17051 | yes, exact (`cherry`) | <img src="../src/main/resources/textures/trees/Prunus_avium_01.png" width="128" alt="Prunus_avium_01.png"> |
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
| 49 | Malus domestica | 9130 | yes, exact (`apple`) | <img src="../src/main/resources/textures/trees/Malus_domestica_01.png" width="128" alt="Malus_domestica_01.png"> |
| 50 | Alnus glutinosa | 8715 | no |  |
| 51 | Castanea sativa | 8556 | no |  |
| 52 | Aesculus × carnea | 8429 | no |  |
| 53 | Platanus orientalis | 8330 | no |  |
| 54 | Taxus baccata | 7917 | no |  |
| 55 | Sorbus intermedia | 7745 | no |  |
| 56 | Picea abies | 7742 | no |  |
| 57 | Salix alba | 7690 | no |  |
| 58 | Fraxinus ornus | 7177 | no |  |
| 59 | Sorbus aucuparia | 7147 | no |  |
| 60 | Phoenix dactylifera | 7116 | no |  |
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
| 77 | Platanus acerifolia × | 5210 | no |  |
| 78 | Crataegus monogyna | 5055 | no |  |
| 79 | Cedrus atlantica | 5006 | no |  |
| 80 | Catalpa bignonioides | 4960 | no |  |
| 81 | Ailanthus altissima | 4874 | no |  |
| 82 | Magnolia grandiflora | 4853 | no |  |
| 83 | Koelreuteria paniculata | 4838 | no |  |
| 84 | Zelkova serrata | 4584 | no |  |
| 85 | Prunus domestica | 4544 | no |  |
| 86 | Morus alba | 4427 | no |  |
| 87 | Acer × freemanii | 4366 | no |  |
| 88 | Ulmus pumila | 4168 | no |  |
| 89 | Acer tataricum | 4116 | no |  |
| 90 | Pyrus communis | 4099 | no |  |
| 91 | Trachycarpus fortunei | 3984 | no |  |
| 92 | Melia azedarach | 3940 | no |  |
| 93 | Eucalyptus camaldulensis | 3922 | no |  |
| 94 | Populus × canadensis | 3886 | no |  |
| 95 | Chamaecyparis lawsoniana | 3837 | no |  |
| 96 | Melaleuca armillaris | 3812 | no |  |
| 97 | Tilia americana | 3691 | no |  |
| 98 | Cedrus deodara | 3683 | no |  |
| 99 | Tilia euchlora × | 3682 | no |  |
| 100 | Salix babylonica | 3610 | yes, exact (`weepingWillow`) | <img src="../src/main/resources/textures/trees/Salix_babylonica_01.png" width="128" alt="Salix_babylonica_01.png"> |
| 101 | Platanus occidentalis | 3511 | yes, exact (`americanSycamore`) | <img src="../src/main/resources/textures/trees/Platanus_occidentalis_01.png" width="128" alt="Platanus_occidentalis_01.png"> |
| 102 | Persea americana | 3495 | no |  |
| 103 | Ulmus glabra | 3471 | no |  |
| 104 | Roystonea regia | 3338 | no |  |
| 105 | Ulmus minor | 3329 | no |  |
| 106 | Quercus pubescens | 3323 | no |  |
| 107 | Quercus petraea | 3213 | no |  |
| 108 | Azadirachta indica | 3145 | no |  |
| 109 | Juglans nigra | 3118 | no |  |
| 110 | Cormus domestica | 3092 | no |  |
| 111 | Pinus strobus | 3059 | no |  |
| 112 | Melaleuca viminalis | 3004 | no |  |
| 113 | Quercus suber | 2997 | no |  |
| 114 | Mangifera indica | 2952 | no |  |
| 115 | Alnus cordata | 2941 | no |  |
| 116 | Crataegus laevigata | 2862 | no |  |
| 117 | Lophostemon confertus | 2820 | no |  |
| 118 | Celtis occidentalis | 2693 | no |  |
| 119 | Corymbia maculata | 2649 | no |  |
| 120 | Ilex aquifolium | 2643 | no |  |
| 121 | Jacaranda mimosifolia | 2632 | no |  |
| 122 | Populus tremula | 2598 | no |  |
| 123 | Populus × canescens | 2582 | no |  |
| 124 | Ostrya carpinifolia | 2578 | no |  |
| 125 | Betula pubescens | 2559 | no |  |
| 126 | Prunus padus | 2515 | no |  |
| 127 | Pseudotsuga menziesii | 2462 | yes, exact (`douglasFir`) | <img src="../src/main/resources/textures/trees/Pseudotsuga_menziesii_01.png" width="128" alt="Pseudotsuga_menziesii_01.png"> |
| 128 | Artocarpus altilis | 2405 | no |  |
| 129 | Vachellia tortilis | 2378 | no |  |
| 130 | Ilex rotunda | 2374 | no |  |
| 131 | Betula papyrifera | 2343 | yes, exact (`paperBirch`) | <img src="../src/main/resources/textures/trees/Betula_papyrifera_01.png" width="128" alt="Betula_papyrifera_01.png"> |
| 132 | Ligustrum japonicum | 2321 | no |  |
| 133 | Quercus macrocarpa | 2315 | no |  |
| 134 | Paulownia tomentosa | 2314 | no |  |
| 135 | Sequoiadendron giganteum | 2297 | no |  |
| 136 | Prunus virginiana | 2250 | no |  |
| 137 | Quercus alba | 2201 | yes, exact (`whiteOak`) | <img src="../src/main/resources/textures/trees/Quercus_alba_01.png" width="128" alt="Quercus_alba_01.png"> |
| 138 | Betula utilis | 2200 | no |  |
| 139 | Platycladus orientalis | 2180 | no |  |
| 140 | Quercus bicolor | 2144 | no |  |
| 141 | Prunus cerasus | 2120 | no |  |
| 142 | Livistona chinensis | 2074 | no |  |
| 143 | Morus nigra | 2041 | no |  |
| 144 | Eucalyptus cladocalyx | 2035 | no |  |
| 145 | Ligustrum lucidum | 2001 | no |  |
| 146 | Sabal palmetto | 1963 | no |  |
| 147 | Acacia implexa | 1960 | no |  |
| 148 | Ficus carica | 1939 | no |  |
| 149 | Prunus sp. | 1909 | no |  |
| 150 | Taxodium distichum | 1884 | no |  |

## All SeedThree presets, by OSM occurrences

| OSM rank | Latin | OSM occurrences | preset | biome / foliage | MapCSS rule | texture |
|---:|---|---:|---|---|---|---|
| 26 | Acer rubrum | 17995 | `redMaple` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Acer_rubrum_01.png" width="128" alt="Acer_rubrum_01.png"> |
| 28 | Prunus avium | 17051 | `cherry` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Prunus_avium_01.png" width="128" alt="Prunus_avium_01.png"> |
| 33 | Liquidambar styraciflua | 14421 | `sweetgum` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Liquidambar_styraciflua_01.png" width="128" alt="Liquidambar_styraciflua_01.png"> |
| 49 | Malus domestica | 9130 | `apple` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Malus_domestica_01.png" width="128" alt="Malus_domestica_01.png"> |
| 63 | Liriodendron tulipifera | 6813 | `tulipPoplar` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Liriodendron_tulipifera_01.png" width="128" alt="Liriodendron_tulipifera_01.png"> |
| 100 | Salix babylonica | 3610 | `weepingWillow` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Salix_babylonica_01.png" width="128" alt="Salix_babylonica_01.png"> |
| 101 | Platanus occidentalis | 3511 | `americanSycamore` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Platanus_occidentalis_01.png" width="128" alt="Platanus_occidentalis_01.png"> |
| 127 | Pseudotsuga menziesii | 2462 | `douglasFir` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Pseudotsuga_menziesii_01.png" width="128" alt="Pseudotsuga_menziesii_01.png"> |
| 131 | Betula papyrifera | 2343 | `paperBirch` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Betula_papyrifera_01.png" width="128" alt="Betula_papyrifera_01.png"> |
| 137 | Quercus alba | 2201 | `whiteOak` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Quercus_alba_01.png" width="128" alt="Quercus_alba_01.png"> |
| 191 | Populus tremuloides | 1178 | `quakingAspen` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Populus_tremuloides_01.png" width="128" alt="Populus_tremuloides_01.png"> |
| 250 | Cornus florida | 734 | `floweringDogwood` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Cornus_florida_01.png" width="128" alt="Cornus_florida_01.png"> |
| 295 | Pinus taeda | 488 | `loblolly` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Pinus_taeda_01.png" width="128" alt="Pinus_taeda_01.png"> |
| 433 | Fagus grandifolia | 197 | `americanBeech` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Fagus_grandifolia_01.png" width="128" alt="Fagus_grandifolia_01.png"> |
| 434 | Pinus ponderosa | 197 | `pine` | temperate / leaves | yes | <img src="../src/main/resources/textures/trees/Pinus_ponderosa_01.png" width="128" alt="Pinus_ponderosa_01.png"> |
| 1249 | Carnegiea gigantea | 24 | `saguaro` | desert / rosette | yes | <img src="../src/main/resources/textures/trees/Carnegiea_gigantea_01.png" width="128" alt="Carnegiea_gigantea_01.png"> |
| 1471 | Yucca brevifolia | 17 | `joshuaTree` | desert / rosette | yes | <img src="../src/main/resources/textures/trees/Yucca_brevifolia_01.png" width="128" alt="Yucca_brevifolia_01.png"> |
| - | Larrea tridentata | 0 | `creosote` | desert / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Larrea_tridentata_01.png" width="128" alt="Larrea_tridentata_01.png"> |
| - | Coleogyne ramosissima | 0 | `blackbrush` | desert / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Coleogyne_ramosissima_01.png" width="128" alt="Coleogyne_ramosissima_01.png"> |
| - | Artemisia tridentata | 0 | `sagebrush` | desert / sprayClusters | no (not in tree_species.csv) | <img src="../src/main/resources/textures/trees/Artemisia_tridentata_01.png" width="128" alt="Artemisia_tridentata_01.png"> |

