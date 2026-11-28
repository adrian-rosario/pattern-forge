package com.agrdesign.patternforge.web;

import com.agrdesign.patternforge.engine.EngineRegistry;
import com.agrdesign.patternforge.engine.PatternEngine;
import com.agrdesign.patternforge.engine.TileMode;
import com.agrdesign.patternforge.persist.PatternRecord;
import com.agrdesign.patternforge.persist.PatternRepository;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
            @RequestParam Map<String, String> allParams) throws IOException {
        // Everything that isn't a structural param becomes an engine option
        // (group, type, period, core, casing, …) — so new archetypes need no
        // controller change, just a new engine that reads its options.
        Map<String, String> options = new HashMap<>(allParams);
        options.keySet().removeAll(Set.of("x", "y", "w", "h", "mode", "blend"));

        byte[] png = service.generate(
                image.getBytes(), image.getOriginalFilename(), x, y, w, h, mode, blend, options);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png);
    }

    /** GET /api/generate — synthesize a pattern from parameters only (interlace, knot…). */
    @GetMapping(value = "/generate", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> generate(
            @RequestParam(defaultValue = "256") int w,
            @RequestParam(defaultValue = "256") int h,
            @RequestParam Map<String, String> allParams) throws IOException {
        Map<String, String> options = new HashMap<>(allParams);
        options.keySet().removeAll(Set.of("w", "h"));
        byte[] png = service.generateSynthetic(w, h, options);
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
