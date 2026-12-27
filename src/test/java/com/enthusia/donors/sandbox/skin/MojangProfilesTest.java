package com.enthusia.donors.sandbox.skin;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MojangProfilesTest {
    private static final UUID PLAYER = UUID.fromString("20f05082-8450-4841-9fe4-a36aa89249c1");
    private static final String ID = "20f05082845048419fe4a36aa89249c1";
    private static final String SKIN = "http://textures.minecraft.net/texture/"
            + "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    @Test void acceptsOnlyMatchingOfficialProfileAndTextureHost() {
        assertEquals("https://textures.minecraft.net/texture/"
                + "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
                MojangProfiles.parseTexture(response(ID, SKIN), PLAYER).orElseThrow().toString());
        assertTrue(MojangProfiles.parseTexture(response("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", SKIN), PLAYER).isEmpty());
        assertTrue(MojangProfiles.parseTexture(response(ID, "https://example.com/texture/"
                + "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"), PLAYER).isEmpty());
    }

    @Test void rejectsMalformedNameLookupAndUrls() {
        assertEquals(PLAYER, MojangProfiles.parseUuid("{\"id\":\"" + ID + "\"}").orElseThrow());
        assertTrue(MojangProfiles.parseUuid("{\"id\":\"not-a-uuid\"}").isEmpty());
        assertTrue(MojangProfiles.validateTextureUrl("https://textures.minecraft.net.evil/texture/"
                + "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef").isEmpty());
    }

    private static String response(String id, String url) {
        String texture = "{\"textures\":{\"SKIN\":{\"url\":\"" + url + "\"}}}";
        String encoded = Base64.getEncoder().encodeToString(texture.getBytes(StandardCharsets.UTF_8));
        return "{\"id\":\"" + id + "\",\"properties\":[{\"name\":\"textures\",\"value\":\"" + encoded + "\"}]}";
    }
    @org.junit.jupiter.api.Test
    void currentNameRefusesMismatchedUuidAndInvalidProfileNames() {
        var expected = java.util.UUID.fromString("9e147efc-91bd-4f3f-9ae1-bf40a6c9980f");
        String valid = "{\"id\":\"9e147efc91bd4f3f9ae1bf40a6c9980f\",\"name\":\"NewName\"}";
        org.junit.jupiter.api.Assertions.assertEquals("NewName", MojangProfiles.parseCurrentName(valid, expected).orElseThrow());
        org.junit.jupiter.api.Assertions.assertTrue(MojangProfiles.parseCurrentName(valid,
                java.util.UUID.fromString("64c660a0-af9e-4931-b51a-bd3b1db88a9e")).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(MojangProfiles.parseCurrentName(valid.replace("NewName", "Invalid display name"), expected).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(MojangProfiles.parseCurrentName("{}", expected).isEmpty());
    }
}
