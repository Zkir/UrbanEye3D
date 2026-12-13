<!--
  Reddit post draft for UrbanEye3D v2.11.0.
  Image paths below are relative to the repository. Before posting, upload them to
  Reddit (gallery post) or any image host and replace the links. Files to upload:
  - docs/images/pic1.png
  - docs/images/pic3_how_to_activate.png
  - src/main/resources/textures/trees/Tilia_cordata_01.png
  - src/main/resources/textures/trees/Salix_babylonica_01.png
  - src/main/resources/textures/trees/Phoenix_dactylifera_01.png
  - src/main/resources/textures/trees/Yucca_brevifolia_01.png
  - docs/images/flags_un.png
-->

# UrbanEye3D v2.11.0 is out — a real-time 3D viewer inside JOSM 


Friends, a new version of the **UrbanEye3D** plugin is out! If you missed what it is: it is a [JOSM](https://josm.openstreetmap.de/) plugin that shows the objects you have loaded — buildings, roads, trees, gates, monuments and many more — in a **3D window** right inside JOSM.

![3D window docked in JOSM](../../images/pic1.png)

The main strengths of the plugin right now are these:

* **Quality S3DB support.**
It looks like we have the most complete, and, more importantly, the highest-quality support of the Simple 3D Buildings standard. Both complex roof shapes and complex base contours are supported, while errors and artifacts are kept to a minimum. The principle chosen at the very beginning has paid off: every generated mesh of a building or a building:part must have correct topology and be "watertight".

* **Building passages.**
There is a "2D" tag for passages through buildings, `tunnel=building_passage`, and I managed to support it, albeit in a relatively primitive form (with a horizontal "ceiling"). I hope that in the future it will be possible to support real arches as well.

* **Intelligent rendering of the ground surface:**
Flat objects — such as lawns, roads and parking lots — are drawn directly on the texture of the ground surface. This approach avoids "Z-fighting" (flickering) and simply looks neat. The MapCSS engine built into JOSM is used for this, so it was possible to do it without spending much time and without reinventing the wheel.

* **Realistic trees and the `species` tag:**
We have realistic and diverse trees, whose textures are created by the [SeedThree](https://github.com/SkyeShark/SeedThree) library.
The plugin currently has 38 tree textures matching specific species, so specifying the `species` tag finally makes practical sense. 38 species-specific textures against ~2000 species is not very much, but these 38 species cover 42% of the trees that have a species tag.

	A few examples:

	| *Tilia cordata* | *Salix_babylonica* | *Phoenix dactylifera* | *Yucca brevifolia* |
	|---|---|---|---|
	| ![Tilia cordata](../../../src/main/resources/textures/trees/Tilia_cordata_01.png) | ![Salix_babylonica](../../../src/main/resources/textures/trees/Salix_babylonica_01.png) | ![Phoenix dactylifera](../../../src/main/resources/textures/trees/Phoenix_dactylifera_01.png) | ![Yucca brevifolia](../../../src/main/resources/textures/trees/Yucca_brevifolia_01.png) |


* **Street furniture:** With a variety of street objects — street lights, benches, litter bins and even bus stops — the virtual world becomes much more alive. Micro-mapping enthusiasts should be pleased.

* **Proper flags:** Flags on flagpoles get their real designs, not single-colored sheets of cloth. The plugin knows the images of 535 flags: all national ones and quite a few regional, corporate and commercial ones. The suitable flag texture is selected by the `flag:wikidata`, `flag:name`, `subject`, `country` tags and others. It is a simple feature, but nobody else has it!

![flags_un.png](../../images/flags_un.png)

## What's new in 2.11.0

We now have a model for equestrian statues! To my surprise, there are [quite a lot](https://taginfo.openstreetmap.org/tags/statue=equestrian) of equestrian statues mapped in OSM. 

![equestrian_statue.png](../../images/equestrian_statue.png)



This model appears for objects tagged with `historic=memorial` + `memorial=statue` + `statue=equestrian`. Like the other memorials, this model follows the `direction` tag and grow or shrink  with the mapped `height`. 

Additionally, there is a [MapRoulette challenge for mapping equestrian statues](https://maproulette.org/challenge/50834) that has just been updated—thanks to ***ivanbranco***! If you’re a fan of monuments, feel free to check it out.


## How to install

It is a standard JOSM plugin, so installing it is exactly like installing any other:

![how to activate](../../images/pic3_how_to_activate.png)

1. In JOSM, open **Edit → Preferences**, go to the **Plugins** tab.
2. Press **"Download list"** if your plugin list is outdated.
3. Select **"Available"**, type **"urba"** in the search field.
4. **Check the box** next to UrbanEye3D, press OK, restart JOSM if asked.

Works on **Windows, macOS and Linux** — it is pure Java (JOSM's Java, nothing to install separately).


## Links

- Plugin source & releases: <https://github.com/Zkir/UrbanEye3D>
- Supported features: [docs/features.md](https://github.com/Zkir/UrbanEye3D/blob/master/docs/features.md)
- Project TagInfo page: <https://taginfo.openstreetmap.org/projects/urbaneye3d#tags>

The plugin is GPL v3, like JOSM itself. A star on GitHub helps more than you'd think. :)

*The Urban Eye is watching you!*
