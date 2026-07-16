package io.github.changrun1.papereventlocalizer;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

public final class MojangTranslationDownloader {
    static final URI VERSION_MANIFEST = URI.create("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json");
    private static final String ASSET_BASE = "https://resources.download.minecraft.net/";

    private final HttpClient client;
    private final Gson gson = new Gson();
    private final Duration timeout;

    public MojangTranslationDownloader(Duration timeout) {
        this(HttpClient.newBuilder().connectTimeout(timeout).followRedirects(HttpClient.Redirect.NORMAL).build(), timeout);
    }

    MojangTranslationDownloader(HttpClient client, Duration timeout) {
        this.client = client;
        this.timeout = timeout;
    }

    public TranslationCatalog load(String minecraftVersion, String locale, Path cacheDirectory)
            throws IOException, InterruptedException {
        Files.createDirectories(cacheDirectory);
        Path cached = cacheDirectory.resolve(minecraftVersion + "-" + locale + ".json");
        if (Files.isRegularFile(cached)) {
            return parseCatalog(locale, Files.readString(cached));
        }

        JsonObject manifest = getJson(VERSION_MANIFEST);
        URI versionUrl = null;
        for (JsonElement element : manifest.getAsJsonArray("versions")) {
            JsonObject version = element.getAsJsonObject();
            if (minecraftVersion.equals(version.get("id").getAsString())) {
                versionUrl = URI.create(version.get("url").getAsString());
                break;
            }
        }
        if (versionUrl == null) {
            throw new IOException("Minecraft version not found in Mojang manifest: " + minecraftVersion);
        }

        JsonObject versionMetadata = getJson(versionUrl);
        URI assetIndexUrl = URI.create(versionMetadata.getAsJsonObject("assetIndex").get("url").getAsString());
        JsonObject objects = getJson(assetIndexUrl).getAsJsonObject("objects");
        String assetKey = "minecraft/lang/" + locale.toLowerCase() + ".json";
        JsonObject asset = objects.getAsJsonObject(assetKey);
        if (asset == null) {
            throw new IOException("Locale not found in Mojang asset index: " + locale);
        }

        String expectedHash = asset.get("hash").getAsString();
        URI assetUrl = URI.create(ASSET_BASE + expectedHash.substring(0, 2) + "/" + expectedHash);
        byte[] body = getBytes(assetUrl);
        if (!expectedHash.equalsIgnoreCase(sha1(body))) {
            throw new IOException("SHA-1 mismatch while downloading " + locale);
        }
        Files.write(cached, body);
        return parseCatalog(locale, new String(body, StandardCharsets.UTF_8));
    }

    static TranslationCatalog parseCatalog(String locale, String json) {
        JsonObject object = new Gson().fromJson(json, JsonObject.class);
        Map<String, String> entries = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            if (entry.getValue().isJsonPrimitive()) {
                entries.put(entry.getKey(), entry.getValue().getAsString());
            }
        }
        return new TranslationCatalog(locale, entries);
    }

    private JsonObject getJson(URI uri) throws IOException, InterruptedException {
        return gson.fromJson(new String(getBytes(uri), StandardCharsets.UTF_8), JsonObject.class);
    }

    private byte[] getBytes(URI uri) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(timeout).header("User-Agent", "PaperEventLocalizer/0.1").GET().build();
        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("HTTP " + response.statusCode() + " from " + uri.getHost());
        }
        return response.body();
    }

    private static String sha1(byte[] body) throws IOException {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(body));
        } catch (NoSuchAlgorithmException exception) {
            throw new IOException("SHA-1 is unavailable", exception);
        }
    }
}
