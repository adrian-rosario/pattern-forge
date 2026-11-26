package com.agrdesign.patternforge.engine;

/**
 * The seam-making algorithm — the extension point of the whole service.
 *
 * <p>Engines are discovered at runtime with the Java {@link java.util.ServiceLoader}
 * SPI: an implementation registers itself in
 * {@code META-INF/services/com.agrdesign.patternforge.engine.PatternEngine}, and
 * {@link EngineRegistry} picks the highest-{@link #priority()} one on the classpath.
 *
 * <p>This is the open-core seam: the public repo ships a basic reference engine;
 * a private jar (pattern-forge-pro) can drop a higher-priority engine onto the
 * classpath and transparently take over, with no code change to the service shell.
 */
public interface PatternEngine {

    /** Short stable identifier, e.g. {@code "basic-offset"}. */
    String name();

    /** Higher wins when several engines are present. The basic engine is 0. */
    default int priority() {
        return 0;
    }

    /**
     * Whether this engine can serve the request. General engines handle anything;
     * a specialist (e.g. the wallpaper-group engine) overrides this to claim only
     * requests carrying the option it needs, so {@link EngineRegistry} can route.
     */
    default boolean handles(TileRequest request) {
        return true;
    }

    /** Produce a seamless tile from the request. */
    TileResult tile(TileRequest request);
}
