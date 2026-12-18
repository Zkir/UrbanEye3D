# v2.11.1 Round and round his pedestal!

_This release improves support for memorials and artworks and also includes several random bug fixes._

## Memorials and artworks

Statues of memorials (`historic=memorial`) and decorative statues (`tourism=artwork`) are now handled similarly and share the same 3D models.
By default, memorials are placed on a pedestal, but this can also be controlled manually using the tags
`support=pedestal` and `support=ground`.

![human figure without a pedestal](../../images/model_previews/statue_human.png) ![human figure on a pedestal](../../images/model_previews/statue_human_pedestal.png)

The `support=ground` tag can be useful when the pedestal the statue stands on is modelled separately,
e.g. as a building (part) or a `man_made` feature.

## Small fixes

* The `colour` (and `material`) tag is now processed properly for more objects, so you can finally
  create your own golden statues :)
* Gates (`barrier=gate`, `barrier=lift_gate`, `barrier=wicket_gate`) get more proper sizes and always
  fit into a fence section.
* Areas tagged `natural=scrub` are filled with 3D bushes instead of staying flat. They follow the
  "Forest density" setting.
* Fixed a bug where a building (building part) with degenerate walls (`height` - `min_height` = `roof:height`) could,
  in certain cases, cause the scene to freeze. Now building parts standing on columns or above a passage, always appear as expected.

## Under the hood

Every 3D model in the plugin now has a rendered preview image, and the whole collection is listed in
the [asset report](https://github.com/Zkir/UrbanEye3D/blob/master/docs/ASSET-LIST.md) — with the face
count, the author and the license of each model. The report is generated automatically,
so it always matches what is actually shipped.

---
The Urban Eye is watching you!
