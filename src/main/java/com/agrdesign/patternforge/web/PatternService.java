package com.agrdesign.patternforge.web;

import com.agrdesign.patternforge.engine.EngineRegistry;
import com.agrdesign.patternforge.engine.PatternEngine;
import com.agrdesign.patternforge.engine.TileMode;
import com.agrdesign.patternforge.engine.TileRequest;
import com.agrdesign.patternforge.engine.TileResult;
import com.agrdesign.patternforge.image.ImageIoSupport;
import com.agrdesign.patternforge.persist.PatternRecord;
import com.agrdesign.patternforge.persist.PatternRepository;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Map;
import org.springframework.stereotype.Service;

/** Orchestration: decode → crop → run the active engine → encode PNG → persist metadata. */
@Service
public class PatternService {

    private final EngineRegistry engines;
    private final PatternRepository repository;

    public PatternService(EngineRegistry engines, PatternRepository repository) {
        this.engines = engines;
        this.repository = repository;
    }

    public byte[] generate(byte[] imageBytes, String sourceName,
                           int x, int y, int w, int h, TileMode mode, double blend,
                           Map<String, String> options)
            throws IOException {
        BufferedImage img = ImageIoSupport.decode(imageBytes);
        ImageIoSupport.Region region = ImageIoSupport.crop(img, x, y, w, h);
        TileRequest request =
                new TileRequest(region.width(), region.height(), region.argb(), mode, blend,
                        options == null ? Map.of() : options);

        // Route by capability: a group request reaches the symmetry engine (if present).
        PatternEngine engine = engines.select(request);
        TileResult tile = engine.tile(request);

        repository.save(new PatternRecord(sourceName, x, y, w, h, mode.name(), tile.engineName()));
        return ImageIoSupport.encodePng(tile);
    }

    /**
     * Generate a pattern from parameters only (no source image), for the pure
     * generators (interlace, knot). Runs the engine on a blank raster — they
     * synthesize from their options and ignore the pixels. Not persisted (this is
     * the live-preview path).
     */
    public byte[] generateSynthetic(int w, int h, Map<String, String> options) throws IOException {
        if (w <= 0 || h <= 0) {
            throw new IllegalArgumentException("w/h must be positive");
        }
        TileRequest request = new TileRequest(
                w, h, new int[w * h], TileMode.OFFSET, 0.0, options == null ? Map.of() : options);
        TileResult tile = engines.select(request).tile(request);
        return ImageIoSupport.encodePng(tile);
    }

    public String activeEngineName() {
        return engines.active().name();
    }
}
