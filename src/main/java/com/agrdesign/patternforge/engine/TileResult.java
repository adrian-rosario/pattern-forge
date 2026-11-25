package com.agrdesign.patternforge.engine;

/**
 * A finished seamless tile as a flat ARGB raster, plus the name of the engine
 * that produced it (handy for showing which implementation is active).
 */
public record TileResult(int width, int height, int[] argb, String engineName) {

    public TileResult {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width/height must be positive");
        }
        if (argb.length != width * height) {
            throw new IllegalArgumentException("argb length must equal width * height");
        }
    }

    public int at(int x, int y) {
        return argb[y * width + x];
    }
}
