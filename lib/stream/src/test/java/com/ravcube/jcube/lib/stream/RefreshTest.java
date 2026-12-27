package com.ravcube.jcube.lib.stream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RefreshTest {

    @Test
    void messageContainsResourceAndVersion() {
        final Refresh message =
                new Refresh("claims", "1", 42);

        assertEquals("claims", message.resourceName());
        assertEquals("1", message.resourceId());
        assertEquals(42, message.version());
    }

    @Test
    void messageRejectsBlankResourceName() {
        assertThrows(IllegalArgumentException.class, () -> new Refresh(" ", "1", 1));
    }

    @Test
    void messageRejectsBlankResourceId() {
        assertThrows(IllegalArgumentException.class, () -> new Refresh("claims", " ", 1));
    }

    @Test
    void messageRejectsNegativeVersion() {
        assertThrows(IllegalArgumentException.class, () -> new Refresh("claims", "1", -1));
    }
}
