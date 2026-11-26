# Pattern Forge

Turn a selected region of an image into a **seamless, repeatable tile** — over a
small REST API, with a saved pattern library and a browser-based region selector.

Pattern Forge is **open-core**. This repository is the complete, working service
with a clean reference tiling engine. The novel seam-removal algorithm lives in a
separate private engine (`pattern-forge-pro`) that drops onto the classpath and
transparently takes over, with no change to this shell.

## Stack

Java 21 · Spring Boot 3 (Web + Data JPA) · H2 · JUnit 5 / MockMvc · Maven.
CLI-first — build, run and test from the terminal, no IDE required.

## Architecture

```
web client (static)   upload · drag-select a region · options · preview · (library)
  │  POST /api/patterns   multipart image + x/y/w/h + mode + blend
PatternController      REST layer
  │
PatternService         decode → crop → run the active engine → encode PNG → persist
  ├─ EngineRegistry    discovers engines via ServiceLoader; highest priority wins
  │    └─ PatternEngine (SPI)   ← the extension point
  │         └─ OffsetTileEngine (basic, this repo) · SeamlessSauceEngine (private)
  └─ PatternRepository  Spring Data JPA (H2) — the saved pattern library
```

The tiling engine is **plain Java, no Spring** — unit-tested on tiny rasters. Spring
is the thin REST + persistence shell around it.

### The open-core seam

`PatternEngine` is a Java SPI. Implementations register in
`META-INF/services/com.agrdesign.patternforge.engine.PatternEngine`, and
`EngineRegistry` loads every one on the classpath and selects the highest
`priority()`. Running this repo alone finds only `OffsetTileEngine`. Add the
private `pattern-forge-pro` jar to the classpath and its higher-priority engine is
discovered and serves requests instead — the public shell never references it.

## Run it

```sh
./mvnw test          # unit + web + repository tests
./mvnw spring-boot:run
# open http://localhost:8080
```

Generate a tile from the command line:

```sh
curl -F "image=@photo.png" \
  "http://localhost:8080/api/patterns?x=40&y=40&w=64&h=64&mode=MIRROR&blend=0.3" \
  --output tile.png

curl http://localhost:8080/api/engines     # which engine is active
curl http://localhost:8080/api/patterns     # the saved library
```

Tiling modes: `OFFSET` (wrap seams to center), `MIRROR` (center-symmetric),
`EDGE_BLEND` (feather opposite edges together).

With the private `pattern-forge-pro` engine on the classpath, an optional
`group=` parameter requests a wallpaper-group tiling instead of a seam tile
(`p1`, `p2`, `pm`, `pmm`, `p4`, `p4m`); the request routes to the symmetry engine:

```sh
curl -F "image=@photo.png" \
  "http://localhost:8080/api/patterns?x=40&y=40&w=64&h=64&group=p4m" \
  --output wallpaper.png
```

> First build downloads the Maven wrapper. If `./mvnw` is absent, run
> `mvn -N wrapper:wrapper` once (install Maven with `brew install maven` if needed).

## Status

Reference implementation built with AI-assisted workflows, reviewed and hardened.
Not a production service.
