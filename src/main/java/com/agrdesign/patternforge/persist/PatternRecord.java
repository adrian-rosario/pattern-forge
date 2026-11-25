package com.agrdesign.patternforge.persist;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** Metadata for one generated pattern — the saved "pattern library" (M3). */
@Entity
public class PatternRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant createdAt;
    private String sourceName;
    private int x;
    private int y;
    private int width;
    private int height;
    private String mode;
    private String engineName;

    protected PatternRecord() {} // JPA

    public PatternRecord(String sourceName, int x, int y, int width, int height,
                         String mode, String engineName) {
        this.createdAt = Instant.now();
        this.sourceName = sourceName;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.mode = mode;
        this.engineName = engineName;
    }

    public Long getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }
    public String getSourceName() { return sourceName; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public String getMode() { return mode; }
    public String getEngineName() { return engineName; }
}
