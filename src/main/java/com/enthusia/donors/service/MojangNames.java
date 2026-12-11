package com.enthusia.donors.service;

import com.google.gson.JsonParser;
import java.io.InputStream;
import java.net.URI;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.HttpsURLConnection;
import java.util.Optional;
import java.util.UUID;

final class MojangNames {
    private static final int MAX_BYTES = 131_072;
    private MojangNames() {}

    static Optional<String> currentName(UUID uuid) {
        HttpsURLConnection conn = null;
        try {
            String id = uuid.toString().replace("-", "");
            conn = (HttpsURLConnection) URI.create(
                    "https://sessionserver.mojang.com/session/minecraft/profile/" + id).toURL().openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(3000);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "EnthusiaDonors");
            if (conn.getResponseCode() != 200) return Optional.empty();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
            try (InputStream in = conn.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] chunk = new byte[4096];
                int count;
                while ((count = in.read(chunk)) >= 0) {
                    if (System.nanoTime() >= deadline || out.size() + count > MAX_BYTES) return Optional.empty();
                    out.write(chunk, 0, count);
                }
                return System.nanoTime() >= deadline ? Optional.empty()
                        : parse(out.toString(StandardCharsets.UTF_8), uuid);
            }
        } catch (Exception e) {
            return Optional.empty();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    static Optional<String> parse(String json, UUID expected) {
        try {
            var obj = JsonParser.parseString(json).getAsJsonObject();
            if (!expected.toString().replace("-", "").equalsIgnoreCase(obj.get("id").getAsString())) return Optional.empty();
            String name = obj.get("name").getAsString();
            return name.matches("[A-Za-z0-9_]{3,16}") ? Optional.of(name) : Optional.empty();
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }
}
