// UrbanEye3D billboard bake driver (production successor of poc/run-poc.mjs).
//
//   node bake.mjs --jobs jobs.json --out OUT [--manifest FILE] [--flatten "#8a8a8a"]
//                 [--light flat|key=value...] [--quiet]
//   node bake.mjs --list-species FILE     # SeedThree's own species registry (key/name/latin/biome)
//
// jobs.json: { "dilate": 4, "jobs": [ { "id", "species", "seed", "leaves", "size", "views",
//              "controls", "lod", "dilate" } ] }   (views = azimuth degrees; 0 = front;
//              leaves=false → controls.showLeaves=false, the bare skeleton)
//
// For every job: bakes the albedo channel at the requested size in one long-lived
// headless Chrome page, crops the isotropic-frustum square RT to the tight
// aspect-correct box (sharp), writes <id>[-azN].png (transparent RGBA) and, with
// --flatten, <id>[-azN]-flat.png composited over the given background. A manifest
// (default OUT/bake-manifest.json, merged across runs by job id) records provenance:
// SeedThree git rev, seed, controls, real metres, crop box, alpha histogram.
//
// Requirements: SeedThree checkout (env SEEDTHREE_DIR, default D:/src/SeedThree) with
// `npm install` done (its sharp is reused), Chrome/Edge with working WebGPU
// (env CHROME_PATH to override). See docs/dev/SEEDTHREE_TREE_TEXTURES_PLAN.md.
import fs from 'node:fs';
import http from 'node:http';
import path from 'node:path';
import { spawn } from 'node:child_process';
import { fileURLToPath } from 'node:url';
import { createRequire } from 'node:module';

const HARNESS = path.dirname(fileURLToPath(import.meta.url)).replace(/\\/g, '/');
const SEEDTHREE = (process.env.SEEDTHREE_DIR || 'D:/src/SeedThree').replace(/\\/g, '/').replace(/\/$/, '');
const PORT = Number(process.env.PROBE_PORT || 9455);

const argOf = (name, dflt = null) => {
  const i = process.argv.indexOf(`--${name}`);
  return i >= 0 && process.argv[i + 1] !== undefined ? process.argv[i + 1] : dflt;
};
const jobsFile = argOf('jobs');
const listFile = argOf('list-species'); // dump SeedThree's own species registry and exit
const OUT = (argOf('out') || '').replace(/\\/g, '/'); // no default: the pipeline passes the stage dir
const MANIFEST = argOf('manifest', `${OUT}/bake-manifest.json`).replace(/\\/g, '/');
// --light: "flat" (or nothing) = SeedThree's flat white albedo bake; "preset" or
// "sunEl=70 sunInt=2.2" = bake lit under SeedThree's light rig with those overrides.
// --quiet: manifest with measurements, no PNG — how two lightings are A/B-compared.
const FLAT_BG = argOf('flatten', null); // hex color => also write flattened previews
const QUIET = process.argv.includes('--quiet');
const LIGHT_GIVEN = process.argv.includes('--light');
const LIGHT = (argOf('light', '') || '').trim();
const lightRig = (() => {
  if (!LIGHT || LIGHT === 'flat' || LIGHT === 'off') return null;
  const rig = {};
  const body = LIGHT.startsWith('preset') ? LIGHT.slice(6) : LIGHT;
  for (const tok of body.split(/[,\s]+/)) {
    if (!tok) continue;
    const at = tok.indexOf('=');
    if (at < 1) throw new Error('--light wants key=value pairs, got: ' + tok);
    const value = Number(tok.slice(at + 1));
    if (!Number.isFinite(value)) throw new Error('--light ' + tok + ': value must be a number');
    rig[tok.slice(0, at)] = value;
  }
  return rig;
})();
// --light on the command line wins over the lightRig in jobs.json, so an A/B run
// measures what it asks for and not what the pipeline wrote.
const rigOf = (job) => (LIGHT_GIVEN ? lightRig : job.lightRig ?? spec.lightRig ?? lightRig);
if (!jobsFile && !listFile) {
  console.error('usage: node bake.mjs --jobs jobs.json --out DIR [--manifest FILE] [--flatten "#8a8a8a"] [--light "preset sunEl=70"] [--quiet]');
  console.error('   or: node bake.mjs --list-species FILE  (writes SeedThree\'s species registry JSON, no baking)');
  process.exit(2);
}
if (jobsFile && !OUT) {
  console.error('--jobs requires --out DIR');
  process.exit(2);
}
if (OUT) fs.mkdirSync(OUT, { recursive: true });

// Read the jobs file before anything expensive starts: a file written by PowerShell
// carries a BOM, which JSON.parse rejects, and failing after Chrome was launched
// wastes a browser start-up.
const readJson = (file) => JSON.parse(fs.readFileSync(file, 'utf8').replace(/^\uFEFF/, ''));
const spec = jobsFile ? readJson(jobsFile) : null;

const require = createRequire(`${SEEDTHREE}/package.json`);
const sharp = require('sharp');

// SeedThree git rev without spawning git (read .git HEAD/refs directly; "unknown" if odd).
const seedthreeRev = (() => {
  try {
    const head = fs.readFileSync(`${SEEDTHREE}/.git/HEAD`, 'utf8').trim();
    if (head.startsWith('ref: ')) {
      const ref = head.slice(5);
      try { return fs.readFileSync(`${SEEDTHREE}/.git/${ref.replace(/\//g, path.sep)}`, 'utf8').trim(); } catch { /* fall through */ }
      const packed = fs.readFileSync(`${SEEDTHREE}/.git/packed-refs`, 'utf8');
      for (const line of packed.split('\n')) {
        const [sha, name] = line.trim().split(' ');
        if (name === ref) return sha;
      }
    }
    return /^[0-9a-f]{40}$/.test(head) ? head : 'unknown';
  } catch { return 'unknown'; }
})();

// How the finished billboard reads, over the opaque texels of the crop; the manifest
// keeps these per job, which is the only objective way to compare two lightings.
//   spread — p90-p10 of luminance (how many tones the crown shows); vgrad — bottom third
//   minus top third (lit from above reads negative); share3 — share of the three
//   commonest colours, the simplest "one flat green" detector.
function measureOf(raw, bakeSize, crop) {
  const lum = [];
  const hist = new Map();
  let rSum = 0, gSum = 0, bSum = 0, n = 0;
  const third = Math.max(1, Math.floor(crop.height / 3));
  let topSum = 0, topN = 0, botSum = 0, botN = 0;
  for (let y = 0; y < crop.height; y++) {
    for (let x = 0; x < crop.width; x++) {
      const i = ((crop.top + y) * bakeSize + crop.left + x) * 4;
      if (raw[i + 3] < 16) continue; // fully transparent / edge-blend texels
      const r = raw[i], g = raw[i + 1], b = raw[i + 2];
      const l = 0.2126 * r + 0.7152 * g + 0.0722 * b;
      lum.push(l);
      rSum += r; gSum += g; bSum += b; n += 1;
      const key = ((r >> 4) << 8) | ((g >> 4) << 4) | (b >> 4);
      hist.set(key, (hist.get(key) || 0) + 1);
      if (y < third) { topSum += l; topN += 1; } else if (y >= crop.height - third) { botSum += l; botN += 1; }
    }
  }
  if (!n) return null;
  lum.sort((a, b) => a - b);
  const pct = (p) => Math.round(lum[Math.min(lum.length - 1, Math.floor(p * lum.length))] * 10) / 10;
  const top3 = [...hist.values()].sort((a, b) => b - a).slice(0, 3).reduce((a, b) => a + b, 0);
  const r1 = (v) => Math.round(v * 10) / 10;
  return {
    n, mean: [r1(rSum / n), r1(gSum / n), r1(bSum / n)],
    lumMean: r1(lum.reduce((a, b) => a + b, 0) / n),
    p10: pct(0.1), p90: pct(0.9), spread: r1(pct(0.9) - pct(0.1)),
    vgrad: r1(botSum / botN - topSum / topN),
    share3: Math.round(top3 / n * 1000) / 10, // percent
  };
}

const findChrome = () => {
  const candidates = [
    process.env.CHROME_PATH,
    'C:/Program Files/Google/Chrome/Application/chrome.exe',
    'C:/Program Files (x86)/Google/Chrome/Application/chrome.exe',
    'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
    'C:/Program Files/Microsoft/Edge/Application/msedge.exe',
  ].filter(Boolean);
  for (const c of candidates) if (fs.existsSync(c)) return c;
  throw new Error('no Chrome/Edge found — set CHROME_PATH');
};

// ---- static server: SeedThree at /, harness at /harness/ --------------------
const MIME = {
  '.html': 'text/html', '.js': 'text/javascript', '.mjs': 'text/javascript',
  '.json': 'application/json', '.png': 'image/png', '.css': 'text/css', '.glb': 'model/gltf-binary',
};
const server = http.createServer((req, res) => {
  const url = decodeURIComponent((req.url || '/').split('?')[0]);
  let root = SEEDTHREE, rel = url;
  if (url.startsWith('/harness/')) { root = HARNESS; rel = url.slice(8); }
  const file = path.posix.normalize(path.posix.join(root, rel));
  if (!file.startsWith(root)) { res.writeHead(403).end('nope'); return; }
  fs.readFile(file, (err, buf) => {
    if (err) { res.writeHead(404).end(`404 ${file}`); return; }
    res.writeHead(200, { 'content-type': MIME[path.extname(file)] || 'application/octet-stream' });
    res.end(buf);
  });
});
await new Promise((r) => server.listen(PORT, '127.0.0.1', r));

// ---- headless Chrome over raw CDP (same transport the POC validated) --------
const profile = path.resolve(`${OUT}/intermediates/chrome-profile`);
fs.rmSync(profile, { recursive: true, force: true });
const chromeExe = findChrome();
const chromeHint = 'browser: ' + chromeExe + ', profile: ' + profile + ', debug port: ' + (PORT + 1);
const chrome = spawn(chromeExe, [
  '--headless=new', `--remote-debugging-port=${PORT + 1}`, `--user-data-dir=${profile}`,
  '--enable-unsafe-webgpu', '--hide-scrollbars', '--disable-extensions', '--no-first-run',
], { stdio: 'ignore' });
// Chrome dies with a bare exit code when the profile path or the flags are refused
// (a relative --user-data-dir does exactly that), which otherwise looks like a hang.
chrome.on('error', (err) => { console.error('chrome could not start (' + chromeHint + '): ' + err.message); cleanup(2); });
let chromeExit = null;
chrome.on('exit', (code) => { chromeExit = code; });

const cleanup = (code) => {
  try { chrome.kill(); } catch { /* already gone */ }
  server.close();
  process.exit(code);
};

const cdpPort = PORT + 1;
let pages = null;
for (let i = 0; i < 40 && !pages; i++) {
  if (chromeExit !== null) {
    console.error('chrome exited early, code=' + chromeExit + ' (' + chromeHint + ')');
    cleanup(2);
  }
  await new Promise((r) => setTimeout(r, 500));
  try { pages = await (await fetch(`http://127.0.0.1:${cdpPort}/json/list`)).json(); } catch { /* not up yet */ }
}
if (!pages) { console.error('chrome debug port never came up (' + chromeHint + ')'); cleanup(2); }

const target = pages.find((e) => e.type === 'page') || pages.find((e) => e.type === 'browser');
const socket = new WebSocket(target.webSocketDebuggerUrl);
await new Promise((res, rej) => { socket.addEventListener('open', res, { once: true }); socket.addEventListener('error', rej, { once: true }); });
let nextId = 0;
const pending = new Map();
socket.addEventListener('message', ({ data }) => {
  const m = JSON.parse(data);
  if (!m.id || !pending.has(m.id)) return;
  const { resolve, reject } = pending.get(m.id);
  pending.delete(m.id);
  if (m.error) reject(new Error(m.error.message)); else resolve(m.result);
});
const command = (method, params = {}) => {
  const id = ++nextId;
  socket.send(JSON.stringify({ id, method, params }));
  return new Promise((resolve, reject) => pending.set(id, { resolve, reject }));
};
let sessionId = null;
const send = (method, params = {}) => command(method, sessionId ? { ...params, sessionId } : params);
const evaluate = async (expression) => {
  const r = await send('Runtime.evaluate', { expression, awaitPromise: true, returnByValue: true });
  if (r.exceptionDetails) throw new Error(r.exceptionDetails.exception?.description || r.exceptionDetails.text);
  return r.result.value;
};

let page = pages.find((e) => e.type === 'page');
if (!page) {
  const t = await command('Target.createTarget', { url: 'about:blank' });
  sessionId = (await command('Target.attachToTarget', { targetId: t.targetId, flatten: true })).sessionId;
}
await send('Runtime.enable');
await send('Page.enable');
await send('Page.navigate', { url: `http://127.0.0.1:${PORT}/harness/bake-page.html` });
let ready = false;
for (let i = 0; i < 120 && !ready; i++) {
  ready = (await evaluate('document.title')) === 'ready';
  if (!ready) await new Promise((r) => setTimeout(r, 250));
}
if (!ready) {
  const diag = await evaluate('JSON.stringify({title: document.title, errors: window.__errors})');
  console.error('bake page never became ready:', diag);
  cleanup(2);
}

if (listFile) {
  const list = await evaluate('JSON.stringify(window.__speciesList(), null, 2)');
  fs.writeFileSync(listFile, `${list}\n`);
  console.log(`species registry: ${listFile} (${JSON.parse(list).length} presets, rev ${seedthreeRev.slice(0, 8)})`);
  cleanup(0);
}

// ---- run the jobs (the jobs file was read before Chrome was started) ---------
const jobs = spec.jobs || [];
let manifest = { format: 'urbaney3d-tree-billboards-manifest/1', entries: {} };
if (fs.existsSync(MANIFEST)) {
  try { manifest = JSON.parse(fs.readFileSync(MANIFEST, 'utf8')); } catch { /* rewrite */ }
}
manifest.rev = seedthreeRev;
manifest.runAt = new Date().toISOString();

let okCount = 0; let failCount = 0;
for (const job of jobs) {
  const size = job.size ?? spec.size ?? 512; // final texture long side, px
  // Bake into a somewhat larger square raster so that after the silhouette crop the long
  // side is >= size and only ever needs DOWN-scaling (never upscale, never blurry).
  const bakeSize = Math.max(size, (Math.round(size * 1.25) + 1) & ~1);
  const views = job.views ?? [0];
  const baseMargin = job.margin ?? spec.margin ?? 1.03;
  const entry = {
    id: job.id, species: job.species, seed: job.seed,
    // The canopy state: SeedThree's showLeaves=false grows the bare branch skeleton.
    // Recorded explicitly so the manifest/report/provenance do not have to re-read
    // the controls; job.leaves is what the pipeline writes.
    leaves: job.leaves ?? (job.controls?.showLeaves !== false),
    controls: job.controls ?? {}, lod: job.lod ?? {}, size, views,
    lightRig: rigOf(job) ?? 'flat',
    rev: seedthreeRev, bakedAt: new Date().toISOString(),
  };
  // Attempt 0: standard framing. If the silhouette comes out smaller than the final
  // target, one retry rebakes the SAME job with a zoomed-in frustum (margin shrunk in
  // proportion) so the raster resolves the tree at full target size — no upscaling.
  let jobMargin = baseMargin;
  let expanded = false, didZoom = false;
  let res;
  for (;;) {
    const bakeJob = {
      species: job.species, seed: job.seed, size: bakeSize, views,
      controls: entry.controls, lod: entry.lod,
      dilate: job.dilate ?? spec.dilate ?? 4, margin: jobMargin,
      lightRig: entry.lightRig === 'flat' ? null : entry.lightRig,
    };
    try {
      res = await evaluate(`window.__bake(${JSON.stringify(bakeJob)})`);
    } catch (err) {
      res = { ok: false, error: String(err).slice(0, 800) };
    }
    if (!res?.ok) {
      entry.error = res?.error ?? 'bake returned no result';
      failCount += 1;
      console.error(`FAIL ${job.id}: ${entry.error.split('\n')[0]}`);
      manifest.entries[job.id] = entry;
      break;
    }
    const shots = [];
    let minLong = Infinity;
    let maxOff = 0;
    let errText = null;
    for (const view of res.views) {
      const b64 = await evaluate(`window.__pixTake(${JSON.stringify(view)})`);
      if (!b64) { errText = `missing pixels for view ${view}`; break; }
      const raw = Buffer.from(b64, 'base64');
      // Crop: measure the baked frame's nonzero-alpha extent. Vertical: crop to the
      // silhouette, so the bottom opaque row is the trunk base — the plugin puts the
      // PNG's bottom edge on the ground, and the old geometry-bbox crop (+margin) left
      // transparent bands and floating trees. Horizontal: do NOT follow the silhouette —
      // keep the crop symmetric about the trunk axis (x = bakeSize/2): the two crossed
      // billboard quads share one texture, and an off-centre trunk draws two trunks.
      let top = bakeSize, bottom = -1, left = bakeSize, right = -1;
      for (let y = 0; y < bakeSize; y++) {
        for (let x = 0; x < bakeSize; x++) {
          if (raw[(y * bakeSize + x) * 4 + 3] > 0) {
            if (y < top) top = y;
            if (y > bottom) bottom = y;
            if (x < left) left = x;
            if (x > right) right = x;
          }
        }
      }
      if (bottom < 0) { errText = 'fully transparent bake'; break; }
      const edge = left === 0 || right === bakeSize - 1 || top === 0 || bottom === bakeSize - 1;
      // Upstream quirk: some presets (Douglas fir, blackbrush, juniper...) hang branch /
      // leaf cards below the world y=0 ground line. The plugin pins the texture's bottom
      // edge to the ground, so crop at the GROUND LINE, not at the silhouette bottom -
      // the dangling tips get trimmed and the trunk base lands exactly on the bottom row.
      // (If nothing actually crosses the ground line - e.g. the frame bottom already sits
      // above it - keep the silhouette bottom as before.)
      const gp = Math.floor(res.meta.groundPx);
      if (gp > top + 7 && gp < bottom && gp <= bakeSize - 1) {
        for (let x = left; x <= right; x++) {
          if (raw[(gp * bakeSize + x) * 4 + 3] > 0) { bottom = gp; break; }
        }
      }
      const axis = bakeSize / 2;
      const half = Math.max(right - axis + 1, axis - left);
      const crop = { left: axis - half, top, width: half * 2, height: bottom - top + 1 };
      // Zoom scales content about the frame centre, so the binding limit is the
      // silhouette's biggest offset from that centre, not its own extent: the tree
      // base sits at the bottom of the geometry box, well below centre.
      const off = Math.max(bottom - axis + 1, axis - top, half);
      minLong = Math.min(minLong, crop.width, crop.height);
      maxOff = Math.max(maxOff, off);
      shots.push({ view, raw, crop, edge });
    }
    if (errText) {
      entry.error = errText;
      failCount += 1;
      console.error(`FAIL ${job.id}: ${errText}`);
      manifest.entries[job.id] = entry;
      break;
    }
    // The page-side 3D bbox underestimates leaf-card instances (their bounding spheres
    // are computed inside bakeGroupToTextures itself), so at the standard margin the
    // silhouette can still be clipped at the frame edge. If it touches an edge: widen
    // the frustum and rebake the job.
    if (shots.some((s) => s.edge) && !expanded) {
      expanded = true;
      jobMargin = +(jobMargin * 1.3).toFixed(3);
      //console.log(`EXPAND ${job.id}: silhouette touches frame edge, margin -> ${jobMargin}`);
      continue;
    }
    // Zoom in for short silhouettes (derived from the MEASURED silhouette; the offset
    // cap keeps every silhouette point inside the frame): the final PNG then has its
    // long side exactly `size`, with no upscaling ever.
    if (minLong < size && !didZoom) {
      const scale = Math.min((size + 8) / minLong, (bakeSize / 2 - 8) / maxOff);
      if (scale > 1.001) {
        const target = +(jobMargin / scale).toFixed(3);
        if (target < jobMargin) {
          didZoom = true;
          jobMargin = target;
          //console.log(`ZOOM ${job.id}: silhouette ${minLong}px < ${size}, margin -> ${jobMargin}`);
          continue;
        }
      }
    }
    if (shots.some((s) => s.edge)) console.warn(`NOTE ${job.id}: silhouette still touches frame edge`);
    entry.ms = res.ms;
    entry.stats = res.stats;
    entry.margin = jobMargin;
    Object.assign(entry, res.meta);
    const alpha = { transparent: 0, mid: 0, high: 0, opaque: 0 };
    const mpp = res.meta.iso * 2 / bakeSize; // metres per raster pixel
    for (const { view, raw, crop } of shots) {
      const name = res.views.length > 1 ? `${job.id}-${view}` : job.id;
      // Downscale only when needed so the final long side equals `size` exactly.
      const long = Math.max(crop.width, crop.height);
      let pxW = crop.width, pxH = crop.height;
      if (long > size) {
        if (crop.width >= crop.height) { pxW = size; pxH = Math.round((crop.height * size) / crop.width); }
        else { pxH = size; pxW = Math.round((crop.width * size) / crop.height); }
      } else if (long < size) {
        console.warn(`NOTE ${job.id}: silhouette ${long}px < target ${size}px (kept, no upscale)`);
      }
      Object.assign(entry, {
        cropX: crop.left, cropY: crop.top, cropW: crop.width, cropH: crop.height, pxW, pxH,
        realHeightMeters: +(crop.height * mpp).toFixed(3),
        realWidthMeters: +(crop.width * mpp).toFixed(3),
      });
      for (let y = crop.top; y < crop.top + crop.height; y++) {
        for (let x = crop.left; x < crop.left + crop.width; x++) {
          const a = raw[(y * bakeSize + x) * 4 + 3];
          if (a === 0) alpha.transparent += 1;
          else if (a <= 128) alpha.mid += 1;
          else if (a < 255) alpha.high += 1;
          else alpha.opaque += 1;
        }
      }
      entry.meas = measureOf(raw, bakeSize, crop);
      entry.png = `${name}.png`;
      const shopped = () => sharp(raw, { raw: { width: bakeSize, height: bakeSize, channels: 4 } })
        .extract(crop)
        .resize({ width: pxW, height: pxH });
      if (QUIET) continue; // A/B run: the manifest carries the numbers, no PNG on disk
      await shopped().png().toFile(`${OUT}/${name}.png`);
      if (FLAT_BG) {
        entry.flatPng = `${name}-flat.png`;
        await shopped().flatten({ background: FLAT_BG })
          .png()
          .toFile(`${OUT}/${name}-flat.png`);
      }
    }
    entry.size = size; // final spec (res.meta.size carries the bake raster size)
    entry.alpha = alpha;
    okCount += 1;
    const m = entry.meas;
    const measText = m
      ? 'lum=' + m.lumMean + ' p10..p90=' + m.p10 + '..' + m.p90 + ' spread=' + m.spread
        + ' vgrad=' + m.vgrad + ' share3=' + m.share3 + '%'
      : 'lum=n/a';
    //console.log(`OK ${job.id} ${entry.realWidthMeters}x${entry.realHeightMeters}m `
    //  + `${entry.pxW}x${entry.pxH}px (bake ${bakeSize}, crop ${entry.cropW}x${entry.cropH}) `
    //  + `${res.ms}ms leaves=${entry.leaves} light=${JSON.stringify(entry.lightRig)} ${measText} `
    //  + `alpha=${JSON.stringify(alpha)}`);
	console.log(`OK ${job.id}`);
    manifest.entries[job.id] = entry;
    break;
  }
}

fs.writeFileSync(MANIFEST, `${JSON.stringify(manifest, null, 2)}\n`);
console.log(`manifest: ${MANIFEST} (${okCount} ok, ${failCount} failed, rev ${seedthreeRev.slice(0, 8)})`);
cleanup(failCount === jobs.length && jobs.length > 0 ? 1 : 0);
