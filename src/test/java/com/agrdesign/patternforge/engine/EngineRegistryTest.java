package com.agrdesign.patternforge.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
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

    @Test
    void selectRoutesGroupRequestsToTheSpecialist() {
        PatternEngine general = fake("general", 0);  // handles everything
        PatternEngine specialist = new PatternEngine() {
            public String name() { return "symmetry"; }
            public int priority() { return 200; }
            public boolean handles(TileRequest r) { return r.option("group") != null; }
            public TileResult tile(TileRequest r) {
                return new TileResult(r.width(), r.height(), r.argb().clone(), "symmetry");
            }
        };
        var registry = new EngineRegistry(List.of(general, specialist));

        var groupReq = new TileRequest(1, 1, new int[1], TileMode.OFFSET, 0.0, Map.of("group", "p4m"));
        var plainReq = new TileRequest(1, 1, new int[1], TileMode.OFFSET, 0.0);

        assertEquals("symmetry", registry.select(groupReq).name());
        assertEquals("general", registry.select(plainReq).name());
    }
}
