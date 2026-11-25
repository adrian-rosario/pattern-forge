package com.agrdesign.patternforge.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class EngineRegistryTest {

    private PatternEngine fake(String name, int priority) {
        return new PatternEngine() {
            public String name() { return name; }
            public int priority() { return priority; }
            public TileResult tile(TileRequest r) {
                return new TileResult(r.width(), r.height(), r.argb().clone(), name);
            }
        };
    }

    @Test
    void picksHighestPriority() {
        var registry = new EngineRegistry(List.of(fake("basic", 0), fake("sauce", 100)));
        assertEquals("sauce", registry.active().name());
    }

    @Test
    void exposesAllDiscoveredHighestFirst() {
        var registry = new EngineRegistry(List.of(fake("basic", 0), fake("sauce", 100)));
        assertEquals(List.of("sauce", "basic"), registry.available().stream().map(PatternEngine::name).toList());
    }

    @Test
    void failsFastWhenNoEngine() {
        assertThrows(IllegalStateException.class, () -> new EngineRegistry(List.of()));
    }
}
