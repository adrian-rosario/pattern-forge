package com.agrdesign.patternforge.engine;

import java.util.Map;

/**
 * An immutable request to tile one region. The region is carried as a flat
 * ARGB raster ({@code argb[y * width + x]}), so engines stay pure Java with no
 * image-IO or Spring dependency and are trivially unit-testable on tiny inputs.
 *
 * <p>{@code options} carries optional engine parameters (e.g. {@code group=p4m}),
 * letting a request route to a specialist engine without changing the SPI shape.
 *
 * @param width   region width in pixels
 * @param height  region height in pixels
 * @param argb    packed ARGB pixels, length {@code width * height}
 * @param mode    how to make the region seamless
 * @param blend   feather strength 0..1 (used by edge-blend-style modes)
 * @param options optional engine parameters (never null; defaults to empty)
 */
public record TileRequest(
        int width, int height, int[] argb, TileMode mode, double blend, Map<String, String> options) {

    public TileRequest {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width/height must be positive");
        }
        if (argb.length != width * height) {
            throw new IllegalArgumentException("argb length must equal width * height");
        }
        if (blend < 0.0 || blend > 1.0) {
            throw new IllegalArgumentException("blend must be in 0..1");
        }
        options = (options == null) ? Map.of() : Map.copyOf(options);
    }

    /** Backward-compatible request with no extra options. */
    public TileRequest(int width, int height, int[] argb, TileMode mode, double blend) {
        this(width, height, argb, mode, blend, Map.of());
    }

    /** Pixel at (x, y). */
    public int at(int x, int y) {
        return argb[y * width + x];
    }

    /** An optional engine parameter (e.g. {@code "group"}), or null if unset. */
    public String option(String key) {
        return options.get(key);
    }
}
