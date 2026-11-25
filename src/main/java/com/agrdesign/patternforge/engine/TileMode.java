package com.agrdesign.patternforge.engine;

/** How a cropped region is made edge-to-edge tileable. */
public enum TileMode {
    /** Wrap-shift the region by half so the original seams move to the center. */
    OFFSET,
    /** Reflect into a center-symmetric tile; opposite edges become identical. */
    MIRROR,
    /** Keep the content, feather opposite edges together so they match. */
    EDGE_BLEND
}
