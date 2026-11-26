package com.agrdesign.patternforge.web;

import com.agrdesign.patternforge.engine.EngineRegistry;
import com.agrdesign.patternforge.engine.PatternEngine;
import com.agrdesign.patternforge.engine.TileMode;
import com.agrdesign.patternforge.persist.PatternRecord;
import com.agrdesign.patternforge.persist.PatternRepository;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** REST surface: generate a tile, browse the library, inspect the active engine. */
@RestController
@RequestMapping("/api")
public class PatternController {

    private final PatternService service;
    private final PatternRepository repository;
    private final EngineRegistry engines;

    public PatternController(PatternService service, PatternRepository repository, EngineRegistry engines) {
        this.service = service;
        this.repository = repository;
        this.engines = engines;
    }

    /** POST /api/patterns — multipart image + region/options → tile PNG. */
    @PostMapping(value = "/patterns", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> generate(
            @RequestParam("image") MultipartFile image,
            @RequestParam int x, @RequestParam int y,
            @RequestParam int w, @RequestParam int h,
            @RequestParam(defaultValue = "OFFSET") TileMode mode,
            @RequestParam(defaultValue = "0.25") double blend,
            @RequestParam(required = false) String group) throws IOException {
        byte[] png = service.generate(
                image.getBytes(), image.getOriginalFilename(), x, y, w, h, mode, blend, group);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png);
    }

    /** GET /api/patterns — the saved library, newest first. */
    @GetMapping("/patterns")
    public List<PatternRecord> list() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    /** GET /api/patterns/{id} — one saved record. */
    @GetMapping("/patterns/{id}")
    public ResponseEntity<PatternRecord> get(@PathVariable Long id) {
        return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    /** GET /api/engines — which engine is active and what else was discovered. */
    @GetMapping("/engines")
    public Map<String, Object> engines() {
        return Map.of(
                "active", engines.active().name(),
                "available", engines.available().stream().map(PatternEngine::name).toList());
    }
}
