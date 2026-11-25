package com.agrdesign.patternforge.engine.basic;

import com.agrdesign.patternforge.engine.PatternEngine;
import com.agrdesign.patternforge.engine.TileRequest;
import com.agrdesign.patternforge.engine.TileResult;

/**
 * The open reference engine. Three honest, classic ways to make a region tile:
 * a half-offset wrap, a center-mirror fold, and an edge feather. Deterministic
 * and dependency-free. The proprietary engine lives in a separate private jar.
 */
public final class OffsetTileEngine implements PatternEngine {

    @Override
    public String name() {
        return "basic-offset";
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public TileResult tile(TileRequest req) {
        int[] out = switch (req.mode()) {
            case OFFSET -> offset(req);
            case MIRROR -> mirror(req);
            case EDGE_BLEND -> edgeBlend(req);
        };
        return new TileResult(req.width(), req.height(), out, name());
    }

    /** Wrap-shift by half: moves the original border seams to the tile's center. */
    private int[] offset(TileRequest req) {
        int w = req.width(), h = req.height();
        int[] out = new int[w * h];
        int dx = w / 2, dy = h / 2;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                out[y * w + x] = req.at((x + dx) % w, (y + dy) % h);
            }
        }
        return out;
    }

    /** Fold into a center-symmetric tile: opposite edges become identical, so it tiles. */
    private int[] mirror(TileRequest req) {
        int w = req.width(), h = req.height();
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            int sy = y < (h + 1) / 2 ? y : (h - 1 - y);
            for (int x = 0; x < w; x++) {
                int sx = x < (w + 1) / 2 ? x : (w - 1 - x);
                out[y * w + x] = req.at(sx, sy);
            }
        }
        return out;
    }

    /** Keep the content; feather opposite edges together with a cosine window. */
    private int[] edgeBlend(TileRequest req) {
        int w = req.width(), h = req.height();
        int[] out = req.argb().clone();
        int bx = Math.max(1, (int) (req.blend() * w / 2.0));
        int by = Math.max(1, (int) (req.blend() * h / 2.0));

        // Horizontal: match left/right edges. The window is 1 at the very edge
        // (i=0), so the boundary columns become exactly equal — a seamless seam —
        // then tapers to 0 across the band so interior content is preserved.
        for (int y = 0; y < h; y++) {
            for (int i = 0; i < bx; i++) {
                int xl = i, xr = w - 1 - i;
                int avg = mix(req.at(xl, y), req.at(xr, y), 0.5);
                double window = 0.5 * (1.0 + Math.cos(Math.PI * i / bx));
                out[y * w + xl] = mix(out[y * w + xl], avg, window);
                out[y * w + xr] = mix(out[y * w + xr], avg, window);
            }
        }
        // Vertical: match top/bottom edges (operate on the horizontally-blended buffer).
        for (int x = 0; x < w; x++) {
            for (int i = 0; i < by; i++) {
                int yt = i, yb = h - 1 - i;
                int avg = mix(out[yt * w + x], out[yb * w + x], 0.5);
                double window = 0.5 * (1.0 + Math.cos(Math.PI * i / by));
                out[yt * w + x] = mix(out[yt * w + x], avg, window);
                out[yb * w + x] = mix(out[yb * w + x], avg, window);
            }
        }
        return out;
    }

    /** Per-channel linear blend of two ARGB pixels; t=1 returns b. */
    static int mix(int a, int b, double t) {
        int aa = (a >>> 24) & 0xFF, ar = (a >>> 16) & 0xFF, ag = (a >>> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >>> 16) & 0xFF, bg = (b >>> 8) & 0xFF, bb = b & 0xFF;
        int oa = (int) Math.round(aa + (ba - aa) * t);
        int or = (int) Math.round(ar + (br - ar) * t);
        int og = (int) Math.round(ag + (bg - ag) * t);
        int ob = (int) Math.round(ab + (bb - ab) * t);
        return (oa << 24) | (or << 16) | (og << 8) | ob;
    }
}
