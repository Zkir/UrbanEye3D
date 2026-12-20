package ru.zkir.urbaneye3d;

import org.junit.jupiter.api.Test;
import ru.zkir.urbaneye3d.utils.Mesh;
import ru.zkir.urbaneye3d.utils.ObjImporter;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class AssetListTest {

    private static class AssetInfo {
        final String source;
        final String attribution;
        final String license;

        AssetInfo(String source, String attribution, String license) {
            this.source = source;
            this.attribution = attribution;
            this.license = license;
        }
    }

    private static final Map<String, AssetInfo> MASTER_ASSET_LIST = new HashMap<>();
    static {
        MASTER_ASSET_LIST.put("/models/bench.obj",                  new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/bench_002.obj",              new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/basket.obj",                 new AssetInfo("https://github.com/tordanik/OSM2World", "OSM2World", "MIT license"));
        MASTER_ASSET_LIST.put("/models/street_lamp.obj",            new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/street_lamp_bent.obj",       new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/bus_stop_001.obj",           new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/bus_stop_002.obj",           new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/bus_stop_sign.obj",          new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/guidepost.obj",              new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/info_board.obj",             new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/info_post.obj",              new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/fire_hydrant.obj",           new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/water_column.obj",           new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/recycling_container.obj",    new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/power_tower.obj",            new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/power_tower_solid.obj",      new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/power_pole.obj",             new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/barrier_block.obj",          new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/barrier_bollard.obj",        new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/barrier_gate.obj",           new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/barrier_lift_gate.obj",      new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/barrier_wicket_gate.obj",    new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/bicycle_parking.obj",        new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/picnic_table.obj",           new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/memorial_obelisk.obj",       new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/memorial_bust.obj",          new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/statue_human_pedestal.obj",  new AssetInfo("UrbanEye3D own work", "Zkir/Deepseek", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/statue_equestrian_pedestal.obj", new AssetInfo("UrbanEye3D own work", "Zkir/Deepseek", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/statue_human.obj",           new AssetInfo("UrbanEye3D own work", "Zkir/Deepseek", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/statue_equestrian.obj",      new AssetInfo("UrbanEye3D own work", "Zkir/Deepseek", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/memorial_stone.obj",         new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/memorial_stele.obj",         new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/memorial_stele_star.obj",    new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/sculpture_abstract_spiral.obj", new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/memorial_stolperstein.obj",  new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/memorial_eternal_flame.obj",  new AssetInfo("UrbanEye3D own work", "Zkir/Claude", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/fountain.obj",                new AssetInfo("UrbanEye3D own work", "Zkir/Deepseek", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/railway_buffer_stop.obj",    new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/traffic_bump.obj",           new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/traffic_hump.obj",           new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/water_well.obj",             new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/wayside_cross_latin.obj",    new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/wayside_cross_orthodox.obj", new AssetInfo("UrbanEye3D own work", "Zkir/Gemini", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/wind_turbine_rotor.obj",     new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/mast_antenna.obj",           new AssetInfo("UrbanEye3D own work", "Zkir", "CC0 1.0"));


        // Textures
        MASTER_ASSET_LIST.put("/textures/trees/tree_000.png",
                new AssetInfo("https://github.com/tordanik/OSM2World-default-style", "OSM2World-default-style", "CC0 1.0"));

        MASTER_ASSET_LIST.put("/textures/trees/tree_001.png",
                new AssetInfo("https://github.com/tordanik/OSM2World-default-style", "OSM2World-default-style", "CC0 1.0"));

        MASTER_ASSET_LIST.put("/textures/trees/tree_002.png",
                new AssetInfo("https://www.magnific.com/free-psd/majestic-palm-tree-isolated-transparent-background_408655328.htm", "Designed by Magnific", "Magnific Free"));

        // Species-specific billboards baked by misc/tree_billboards (SeedThree presets)
        // get their provenance from /textures/trees/provenance.csv, generated by
        // make_tree_assets.py; see loadTreeProvenance() below.

        MASTER_ASSET_LIST.put("/textures/bushes/rose_bush.png",
                new AssetInfo("https://pngtree.com/freepng/blooming-red-rose-bush_19859191.html?sol=downref&id=bef", "Pngtree", "Pngtree Free"));
        MASTER_ASSET_LIST.put("/models/memorial_eternal_flame.png",
                new AssetInfo("UrbanEye3D own work", "Zkir/Claude", "CC0 1.0"));
        MASTER_ASSET_LIST.put("/models/fountain_jet.png",
                new AssetInfo("UrbanEye3D own work", "Zkir/Deepseek", "CC0 1.0"));
    }
    private static final Map<String, String> LICENSE_URLS = new HashMap<>();
    static {
        LICENSE_URLS.put("CC0 1.0", "https://creativecommons.org/publicdomain/zero/1.0/");
        LICENSE_URLS.put("Magnific Free", "https://www.magnific.com/ai/docs/licenses-attribution");
        LICENSE_URLS.put("CC-BY-4.0", "https://creativecommons.org/licenses/by/4.0/");
        LICENSE_URLS.put("MIT license", "https://opensource.org/license/mit");
        LICENSE_URLS.put("Pngtree Free", "");

    }


    /**
     * Provenance CSV for pipeline-baked tree textures, generated by
     * misc/tree_billboards/make_tree_assets.py and copied next to the textures.
     * Columns: file,source,attribution,license,... ; plain split(",") relies on the
     * generating script keeping every field comma-free. Absent file = old behavior.
     */
    private static Map<String, AssetInfo> loadTreeProvenance(Path resourcesRoot) throws IOException {
        Map<String, AssetInfo> byPath = new HashMap<>();
        Path csv = resourcesRoot.resolve("textures/trees/provenance.csv");
        if (!Files.exists(csv)) {
            return byPath;
        }
        for (String line : Files.readAllLines(csv, StandardCharsets.UTF_8)) {
            String[] f = line.split(",");
            if (f.length < 4 || "file".equals(f[0])) {
                continue; // header or too short
            }
            byPath.put("/textures/trees/" + f[0], new AssetInfo(f[1], f[2], f[3]));
        }
        return byPath;
    }

    @Test
    void verifyAssetsAndGenerateDocumentation() throws IOException {
        Path resourcesRoot = Paths.get("src/main/resources");

        // 1. Find all assets on the filesystem
        Set<String> foundAssets;
        try (Stream<Path> stream = Files.walk(resourcesRoot)) {
            foundAssets = stream
                    .filter(Files::isRegularFile)
                    .map(resourcesRoot::relativize)
                    .map(Path::toString)
                    .map(p -> "/" + p.replace('\\', '/')) // Convert to resource path format
                    .filter(p -> p.endsWith(".obj") || p.endsWith(".png"))
                    .filter(p -> p.startsWith("/models/") || (p.startsWith("/textures/") && !p.startsWith("/textures/flags/")))
                    .collect(Collectors.toSet());
        }

        // 2. Perform the two-way comparison; the provenance CSV wins over the master
        // list for the tree textures it describes, and rows without a file on disk are
        // fine (the CSV covers all bake variants, only some are shipped).
        Set<String> masterListKeys = MASTER_ASSET_LIST.keySet();
        Map<String, AssetInfo> treeProvenance = loadTreeProvenance(resourcesRoot);
        Set<String> documented = new HashSet<>(masterListKeys);
        documented.addAll(treeProvenance.keySet());

        Set<String> unlistedAssets = foundAssets.stream()
                .filter(asset -> !documented.contains(asset))
                .collect(Collectors.toSet());

        Set<String> missingAssets = masterListKeys.stream()
                .filter(asset -> !foundAssets.contains(asset))
                .collect(Collectors.toSet());

        StringBuilder errorMessageBuilder = new StringBuilder();
        if (!unlistedAssets.isEmpty()) {
            errorMessageBuilder.append("The following assets were found on disk but have no provenance "
                    + "(neither in MASTER_ASSET_LIST in AssetListTest.java nor in textures/trees/provenance.csv):\n");
            errorMessageBuilder.append(String.join("\n", unlistedAssets));
            errorMessageBuilder.append("\n\n");
        }
        if (!missingAssets.isEmpty()) {
            errorMessageBuilder.append("The following assets are in MASTER_ASSET_LIST but were not found on disk:\n");
            errorMessageBuilder.append(String.join("\n", missingAssets));
        }

        String errorMessage = errorMessageBuilder.toString();
        if (!errorMessage.isEmpty()) {
            assertEquals(0, unlistedAssets.size() + missingAssets.size(), errorMessage);
        }

        // 3. Perform sanity checks on each asset
        Map<String, String> assetDetails = new HashMap<>();
        Map<String, String> assetPreviews = new HashMap<>();
        ObjImporter objImporter = new ObjImporter();

        for (String path : foundAssets) {
            if (path.endsWith(".obj")) {
                Mesh mesh = assertDoesNotThrow(() -> objImporter.loadModel(path), "Failed to load OBJ model: " + path);
                assertNotNull(mesh, "Loaded mesh is null for: " + path);
                assetDetails.put(path, mesh.faces.size() + "&nbsp;faces");

                // Previews are rendered by ModelPreviewTest (excluded on headless CI) and committed,
                // so a missing one means the model was added or renamed without refreshing them.
                String previewName = path.substring(path.lastIndexOf('/') + 1).replace(".obj", ".png");
                Path preview = Paths.get("docs", "images", "model_previews", previewName);
                assertTrue(Files.exists(preview), "No rendered preview for " + path + "; run ModelPreviewTest to generate " + preview);
                assetPreviews.put(path, "<img src=\"images/model_previews/" + previewName + "\" width=\"96\" alt=\"preview\">");
            } else if (path.endsWith(".png")) {
                try (InputStream is = getClass().getResourceAsStream(path)) {
                    assertNotNull(is, "Could not find PNG resource: " + path);
                    BufferedImage image = assertDoesNotThrow(() -> ImageIO.read(is), "Failed to read PNG image: " + path);
                    assertNotNull(image, "Decoded image is null for: " + path);
                    assetDetails.put(path, image.getWidth() + "x" + image.getHeight() + "&nbsp;px");
                    // A texture is its own preview; ASSET-LIST.md lives in docs/, hence the walk up.
                    assetPreviews.put(path, "<img src=\"../src/main/resources" + path + "\" width=\"96\" alt=\"preview\">");
                }
            }
        }


        // 4. If checks pass, generate the ASSET-LIST.md file
        StringBuilder markdownBuilder = new StringBuilder();
        markdownBuilder.append("# Project Asset List\n\n");
        markdownBuilder.append("This file provides an inventory of all 3D models and textures used in the project. It is auto-generated by `AssetListTest.java`.\n");
        markdownBuilder.append("Model previews are rendered by `ModelPreviewTest` into `docs/images/model_previews/` and committed; rerun that test after adding or changing a model.\n\n");
        markdownBuilder.append("| Preview | Resource Path | Details | Attribution/Source | License |\n");
        markdownBuilder.append("|---|---|---|---|---|\n");

        foundAssets.stream()
                .sorted()
                .forEach(path -> {
                    AssetInfo info = treeProvenance.getOrDefault(path, MASTER_ASSET_LIST.get(path));
                    assertNotNull(info, "No provenance for " + path);
                    String details = assetDetails.getOrDefault(path, "N/A");

                    String attributionSource;
                    String source = info.source.isEmpty() ? "TODO" : info.source;
                    String attribution = info.attribution.isEmpty() ? "TODO" : info.attribution;

                    if (source.startsWith("http://") || source.startsWith("https://")) {
                        attributionSource = String.format("[%s](%s)", attribution, source);
                    } else {
                        if (attribution.equals("TODO") && source.equals("TODO")) {
                            attributionSource = "TODO";
                        } else if (attribution.equals("TODO")) {
                            attributionSource = source;
                        } else if (source.equals("TODO")) {
                            attributionSource = attribution;
                        } else {
                            attributionSource = attribution + ", " + source;
                        }
                    }
                    String license_str;
                    if (info.license.isEmpty()) {
                        license_str =  "TODO";
                    }else {
                        String license_url = LICENSE_URLS.get(info.license);
                        if (license_url==null){
                            throw new RuntimeException("Unknow license " + info.license);
                        }
                        license_str = "[" + info.license + "](" + license_url + ")";
                    }

                    markdownBuilder.append(String.format("| %s | `%s` | %s | %s | %s |\n",
                            assetPreviews.getOrDefault(path, ""),
                            path,
                            details,
                            attributionSource,
                            license_str
                    ));
                });

        // Platform line separator, see UrbanEye3dPlugin.DOC_LINE_SEPARATOR.
        Files.write(Paths.get("docs/ASSET-LIST.md"),
                markdownBuilder.toString().replace("\n", UrbanEye3dPlugin.DOC_LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8));
    }
}
