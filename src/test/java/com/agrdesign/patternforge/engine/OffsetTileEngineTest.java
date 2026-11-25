package com.agrdesign.patternforge.engine;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.agrdesign.patternforge.engine.basic.OffsetTileEngine;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class OffsetTileEngineTest {

    private final OffsetTileEngine engine = new OffsetTileEngine();

    /** A 4x4 gradient so every pixel is distinct and permutations are detectable. */
    private TileRequest request(TileMode mode) {
        int w = 4, h = 4;
        int[] argb = new int[w * h];
        for (int i = 0; i < argb.length; i++) {
            argb[i] = 0xFF000000 | (i * 16);
        }
        return new TileRequest(w, h, argb, mode, 0.5);
    }

    @Test
    void preservesDimensions() {
        TileResult r = engine.tile(request(TileMode.OFFSET));
        assertEquals(4, r.width());
        assertEquals(4, r.height());
    }

    @Test
    void offsetIsAPermutation() {
        TileRequest in = request(TileMode.OFFSET);
        TileResult out = engine.tile(in);
        int[] a = in.argb().clone();
        int[] b = out.argb().clone();
        Arrays.sort(a);
        Arrays.sort(b);
        assertArrayEquals(a, b, "offset must only rearrange pixels");
    }

    @Test
    void mirrorMakesOppositeEdgesIdentical() {
        TileResult r = engine.tile(request(TileMode.MIRROR));
        for (int y = 0; y < r.height(); y++) {
            assertEquals(r.at(0, y), r.at(r.width() - 1, y), "left/right columns must match");
        }
        for (int x = 0; x < r.width(); x++) {
            assertEquals(r.at(x, 0), r.at(x, r.height() - 1), "top/bottom rows must match");
        }
    }

    @Test
    void edgeBlendMakesOppositeEdgesMatch() {
        TileResult r = engine.tile(request(TileMode.EDGE_BLEND));
        for (int y = 0; y < r.height(); y++) {
            assertEquals(r.at(0, y), r.at(r.width() - 1, y), "feathered left/right must match at the seam");
        }
    }

    @Test
    void isDeterministic() {
        assertArrayEquals(
                engine.tile(request(TileMode.OFFSET)).argb(),
                engine.tile(request(TileMode.OFFSET)).argb());
    }
}
