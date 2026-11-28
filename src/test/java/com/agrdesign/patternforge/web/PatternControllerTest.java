package com.agrdesign.patternforge.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agrdesign.patternforge.engine.EngineRegistry;
import com.agrdesign.patternforge.engine.PatternEngine;
import com.agrdesign.patternforge.engine.TileMode;
import com.agrdesign.patternforge.persist.PatternRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PatternController.class)
class PatternControllerTest {

    @Autowired MockMvc mvc;
    @MockBean PatternService service;
    @MockBean PatternRepository repository;
    @MockBean EngineRegistry engines;

    @Test
    void generatesPngFromMultipart() throws Exception {
        when(service.generate(any(), anyString(), anyInt(), anyInt(), anyInt(), anyInt(),
                any(TileMode.class), anyDouble(), any())).thenReturn(new byte[] {1, 2, 3});
        var file = new MockMultipartFile("image", "photo.png", "image/png", new byte[] {0, 1});

        mvc.perform(multipart("/api/patterns").file(file)
                        .param("x", "0").param("y", "0").param("w", "8").param("h", "8")
                        .param("mode", "OFFSET").param("blend", "0.25"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    void acceptsOptionalGroupParam() throws Exception {
        when(service.generate(any(), anyString(), anyInt(), anyInt(), anyInt(), anyInt(),
                any(TileMode.class), anyDouble(), any())).thenReturn(new byte[] {1});
        var file = new MockMultipartFile("image", "photo.png", "image/png", new byte[] {0, 1});

        mvc.perform(multipart("/api/patterns").file(file)
                        .param("x", "0").param("y", "0").param("w", "8").param("h", "8")
                        .param("group", "p4m"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    void acceptsArbitraryEngineOptions() throws Exception {
        when(service.generate(any(), anyString(), anyInt(), anyInt(), anyInt(), anyInt(),
                any(TileMode.class), anyDouble(), any())).thenReturn(new byte[] {1});
        var file = new MockMultipartFile("image", "photo.png", "image/png", new byte[] {0, 1});

        mvc.perform(multipart("/api/patterns").file(file)
                        .param("x", "0").param("y", "0").param("w", "8").param("h", "8")
                        .param("type", "interlace").param("period", "48"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    void rejectsMissingRegionParams() throws Exception {
        var file = new MockMultipartFile("image", "photo.png", "image/png", new byte[] {0, 1});
        mvc.perform(multipart("/api/patterns").file(file)) // no x/y/w/h
                .andExpect(status().isBadRequest());
    }

    @Test
    void generateSynthesizesFromParamsOnly() throws Exception {
        when(service.generateSynthetic(anyInt(), anyInt(), any())).thenReturn(new byte[] {1, 2});
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .get("/api/generate")
                        .param("w", "256").param("h", "256")
                        .param("type", "interlace").param("period", "48"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    void reportsActiveEngine() throws Exception {
        PatternEngine basic = new PatternEngine() {
            public String name() { return "basic-offset"; }
            public com.agrdesign.patternforge.engine.TileResult tile(
                    com.agrdesign.patternforge.engine.TileRequest r) { return null; }
        };
        when(engines.active()).thenReturn(basic);
        when(engines.available()).thenReturn(java.util.List.of(basic));

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/engines"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("basic-offset")));
    }
}
