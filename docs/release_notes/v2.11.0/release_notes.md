# v2.11.0 Equestrian statue of Marcus Aurelius

_This release includes small but highly anticipated improvements._

## Equestrian monuments
**Two new memorial models** arrived. `memorial=statue` is now rendered as a full figure on a pedestal  instead of reusing the bust, and a statue tagged `statue=equestrian` gets a dedicated model of a   rider on a horse.  To my surprise, there are [quite a lot](https://taginfo.openstreetmap.org/tags/statue=equestrian) of equestrian statues marked in osm. <br /> 
<img width="387" height="256" alt="equestrian_statue" src="https://github.com/user-attachments/assets/5cfd92ed-e534-4798-af44-4bef0cd3fd09" /> <img width="342" height="256" alt="humanoid statue" src="https://github.com/user-attachments/assets/50f2bde3-1d57-4923-b574-a9e1baaef91a" /> 

Like the other memorials, both follow the `direction` tag and grow or shrink   with the mapped `height`. Statues tagged `historic=monument` are rendered with these models too.

## `building=roof`,  finally! 
As we all know, there is no such thing as a flying building. So `building=roof` cannot be processed in the same way as `building:part=roof`.  However the `building=roof` tag deserves special handling.  Now, if such a building has no parts, a canopy consisting of a roof supported by pillars is created.

<img width="484" height="256" alt="building=roof" src="https://github.com/user-attachments/assets/bf804e3f-27c6-4f1e-9ded-60274145e4cd" />

## Even more tree species
**SkyeShark**, the creator of **SeedThree** (the library we use to generate tree textures), was kind enough to add *10 new tree presets*. And not just any presets, but the most popular ones in OSM. Thanks to this, the percentage of OSM trees that get a species-specific model in the plugin [has risen to 42%](/docs/seedthree_coverage.md) — nearly half!

|  | OSM/UrbanEye | SeedThree
|---|---:|---:|
**Known species** | 2,025 | 33|
**Trees covered** |  | █████████████████░░░░░░░░░░░░░░░░░░░░░░░ **42.6%** |

<img width="378" height="256" alt="image" src="https://github.com/user-attachments/assets/2249a429-4944-4845-a9a7-c5b93652f3ec" />

Just a reminder: you can also help out by creating a tree model in SeedThree (it’s not difficult!), or at the very least, by visiting [that repository](https://github.com/SkyeShark/SeedThree) and giving it a star.

## Select by click
Selecting objects in the 3D window now works the way it does in the JOSM map.  Several building parts can be selected together now. A plain click still selects just the clicked object; `Shift+click` adds it to the selection instead of replacing the selection, and `Ctrl+click` switches the clicked object in or out while everything else stays selected.  You can unselect everything by pressing `Esc`.

---
The Urban Eye is watching you!