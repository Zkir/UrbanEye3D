# Let `bakeGroupToTextures()` light its colour pass (opt-in `opts.lightRig`)

Sent upstream as [SeedThree PR #24](https://github.com/SkyeShark/SeedThree/pull/24) on 2026-12-04
(branch `lighting-rig` of our fork, head `8911619`, one commit on `fd3c5782`); this file is that PR's
description text. The same change is carried locally as
`misc/tree_billboards/seedthree-bake-light-rig.patch` (`+98 −2` in `src/core/impostor.js`, plus
`test/bake-light-rig.test.js`), for a fresh upstream clone. Also checked against upstream `0b23e30`:
the patch applies, `node --test` 103/103.

## Why

Urban Eye 3D — a JOSM plugin that renders OpenStreetMap data in a 3D window — bakes
SeedThree trees to billboard PNGs (headless Chrome over
`createTree()` + `bakeGroupToTextures()`, 38 species × 4 seeds) and draws them with no
lighting stage at all, so the bake output *is* the picture, and the shading has to be
inside it. The current colour light is

```js
scene.add(new HemisphereLight(0xffffff, 0xffffff, 3.0)); // flat white → ~albedo bake
```

right for SeedThree's own impostors, which the live scene re-lights. For us it means a
broadleaf crown built from single-leaf cards is one flat green sticker.

## What the patch does

`bakeGroupToTextures(renderer, root, cams, { size, dilate, rawPixels, lightRig })`:

* `lightRig` absent → current behaviour, unchanged.
* `lightRig: {}` (or a partial spec) → sky/ground `HemisphereLight` (vertical gradient),
  one `DirectionalLight` sun with a shadow map fitted to the plant's bounds — the only
  light here that varies with depth, so stacked leaves shade each other — and a weak fill
  from the sun's antipode.
* Colour only: alpha/coverage and the normal/rough/trans channels are produced as before.
* `renderer.shadowMap.enabled`/`type` are set for the pass and restored in `finally`;
  `shadowMap: 0` disables shadows.
* New exports: `BAKE_LIGHT_PRESET`, `makeBakeLights()`, `bakeShadowType()`. `exposure`
  scales the three lights together; `budget` reports the light sum relative to the flat
  bake's (one hemisphere of intensity π), as a starting point, not a substitute for
  comparing against a flat bake of the same plant.

Preset: sky `0x9fbcd6`@1.2, ground `0x4a4238`, sun `0xffefcf`@1.7 at azimuth 25° /
elevation 55°, fill `0xbcd0e8`@0.24, `shadowMap: 2048`, `shadowBias: -0.0004`,
`shadowNormalBias: 0.02`, `PCFSoftShadowMap`, `exposure: 1`. Thin `DoubleSide` leaf cards
need the normal bias; without it cards self-shadow into noise.

## Before / after

One plant (*Liriodendron tulipifera*), same seed, camera and 512 px bake; only the light
changed. Alpha and the silhouette are untouched — the rig is colour only.

![flat albedo bake vs bake under the light rig](seedthree_bake_light_before_after.png)

## Tests

`test/bake-light-rig.test.js` (node:test, no GPU): the preset's light sum is π, so
exposure does not jump against the flat bake; `sunAz`/`sunEl` follow the demo sun's
convention; the fill shines from the sun's antipode; the shadow frustum is fitted to the
plant and aimed at it; `shadowMap: 0` leaves shadows off; the rig touches neither the
plant nor the wind. `node --test` on the patched tree: 103 pass (97 upstream + these 6).

## Out of scope

The rig reveals existing variation, it does not create it. Broadleaf presets still stamp
thousands of identically tinted leaves, while scrub and ground cover jitter colour per
instance (`aTint` in `src/core/scrub.js`, `src/core/ground-cover.js`). The same jitter in
`buildFoliage()` would fix that class of canopies for every use, lit bakes included; kept
out of this patch to keep it one concern.
