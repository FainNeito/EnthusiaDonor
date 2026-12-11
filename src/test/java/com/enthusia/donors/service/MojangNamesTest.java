package com.enthusia.donors.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.UUID;
import org.junit.jupiter.api.Test;

final class MojangNamesTest {
    @Test void validatesUuidAndName() {
        UUID id=UUID.fromString("9e147efc-91bd-4f3f-9ae1-bf40a6c9980f");
        String data="""
                {"id":"9e147efc91bd4f3f9ae1bf40a6c9980f","name":"NewName"}
                """;
        assertEquals("NewName",MojangNames.parse(data,id).orElseThrow());
        assertTrue(MojangNames.parse(data,UUID.randomUUID()).isEmpty());
        assertTrue(MojangNames.parse(data.replace("NewName","bad name"),id).isEmpty());
    }
}
