package com.agrdesign.patternforge.web;

import com.agrdesign.patternforge.engine.EngineRegistry;
import com.agrdesign.patternforge.engine.TileMode;
import com.agrdesign.patternforge.engine.TileRequest;
import com.agrdesign.patternforge.engine.TileResult;
import com.agrdesign.patternforge.image.ImageIoSupport;
import com.agrdesign.patternforge.persist.PatternRecord;
import com.agrdesign.patternforge.persist.PatternRepository;
import java.awt.image.BufferedImage;
import java.io.IOException;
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
                           int x, int y, int w, int h, TileMode mode, double blend)
            throws IOException {
        BufferedImage img = ImageIoSupport.decode(imageBytes);
        ImageIoSupport.Region region = ImageIoSupport.crop(img, x, y, w, h);
        TileRequest request = new TileRequest(region.width(), region.height(), region.argb(), mode, blend);
        TileResult tile = engines.active().tile(request);

        repository.save(new PatternRecord(sourceName, x, y, w, h, mode.name(), tile.engineName()));
        return ImageIoSupport.encodePng(tile);
    }

    public String activeEngineName() {
        return engines.active().name();
    }
}
