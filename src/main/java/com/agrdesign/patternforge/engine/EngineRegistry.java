package com.agrdesign.patternforge.engine;

import java.util.Comparator;
import java.util.List;
import java.util.ServiceLoader;
import org.springframework.stereotype.Service;

/**
 * Discovers every {@link PatternEngine} on the classpath via {@link ServiceLoader}
 * and selects the highest-priority one as the active engine.
 *
 * <p>Running the public jar alone finds only the basic engine. Add
 * {@code pattern-forge-pro} to the classpath and its higher-priority engine is
 * discovered and wins — the open-core plug-in seam, with zero changes here.
 */
@Service
public class EngineRegistry {

    private final List<PatternEngine> engines;
    private final PatternEngine active;

    public EngineRegistry() {
        this(ServiceLoader.load(PatternEngine.class).stream()
                .map(ServiceLoader.Provider::get)
                .toList());
    }

    /** Test seam: supply engines directly. */
    EngineRegistry(List<PatternEngine> discovered) {
        this.engines = discovered.stream()
                .sorted(Comparator.comparingInt(PatternEngine::priority).reversed())
                .toList();
        if (engines.isEmpty()) {
            throw new IllegalStateException(
                    "No PatternEngine found on the classpath — is the engine jar present?");
        }
        this.active = engines.get(0);
    }

    /** The engine that will serve requests (highest priority). */
    public PatternEngine active() {
        return active;
    }

    /** The highest-priority engine that can handle this specific request. */
    public PatternEngine select(TileRequest request) {
        return engines.stream()
                .filter(engine -> engine.handles(request))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No engine handles the request"));
    }

    /** All discovered engines, highest priority first. */
    public List<PatternEngine> available() {
        return engines;
    }
}
