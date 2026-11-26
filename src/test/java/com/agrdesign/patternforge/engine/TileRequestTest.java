package com.agrdesign.patternforge.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class TileRequestTest {

    @Test
    void legacyConstructorHasEmptyOptions() {
        var r = new TileRequest(2, 2, new int[4], TileMode.OFFSET, 0.0);
        assertTrue(r.options().isEmpty());
        assertNull(r.option("group"));
    }

    @Test
    void optionsAreReadable() {
        var r = new TileRequest(2, 2, new int[4], TileMode.OFFSET, 0.0, Map.of("group", "p4m"));
        assertEquals("p4m", r.option("group"));
    }

    @Test
    void nullOptionsBecomeEmpty() {
        var r = new TileRequest(2, 2, new int[4], TileMode.OFFSET, 0.0, null);
        assertTrue(r.options().isEmpty());
    }
}
