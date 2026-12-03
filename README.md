# Pattern Forge

Turn a selected region of an image into a **seamless, repeatable tile** — over a small REST API, with a
saved pattern library and a browser-based region selector.

Pattern Forge is **open-core**. This repository is the complete, working service with a clean reference
tiling engine. The richer generators (seamless "sauce", wallpaper-group symmetry, interlace, Celtic
knotwork) live in a separate private engine pack (`pattern-forge-pro`) that drops onto the classpath and
is discovered automatically — no change to this shell.

The split is deliberate. The public shell is the part worth showing: a small, documented extension point
(the `PatternEngine` SPI), the web and persistence plumbing around it, and one honest reference engine so
the service runs and the examples work out of the box. The commercial engine pack plugs in through the
same SPI that any third-party engine would — the shell has no special knowledge of it.

## The system (three parts, and how they depend on each other)

| Part | What it is | Depends on |
|------|------------|------------|
| **pattern-forge** (this repo) | The service + basic reference engine. Runs standalone. | — |
| **pattern-forge-pro** (private) | The extra engines. Compiles against this repo's jar; running it starts the full service. | this repo, installed to local Maven |
| **style-forge-mac-os** (Swift app) | Pixel-art app whose "pattern maker" POSTs regions to this service. | the running service (this repo, or pro for the rich engines) |

**Setup order for full functionality:**

```sh
# 1) install the public shell into your local Maven repo (pro compiles against it)
cd pattern-forge && mvn -q -DskipTests install

# 2) run the FULL service (all engines) from the private module
cd ../pattern-forge-pro && mvn spring-boot:run      # → http://localhost:8080

# 3) (optional) run the Swift app and point its pattern maker at http://localhost:8080
```

Running *this* repo alone (`mvn spring-boot:run`) gives a working service with only the basic engine —
useful for development, but seam/wallpaper/interlace/knot generation needs pro on the classpath (step 2).

> `ubuntu`/macOS runners and most dev machines have Maven; use `mvn` directly (there is no `./mvnw`
> wrapper). Install with `brew install maven` if needed.

## Stack

Java 21 · Spring Boot 3 (Web + Data JPA) · H2 · JUnit 5 / MockMvc · Maven. CLI-first.

## Architecture

```
web client (static)   upload · drag-select a region · options · preview · (library)
  │  POST /api/patterns   multipart image + x/y/w/h + mode + blend + options…
PatternController      REST layer (forwards any extra query param as an engine option)
  │
PatternService         decode → crop → select an engine for the request → encode PNG → persist
  ├─ EngineRegistry    discovers engines (ServiceLoader); select(request) = highest-priority handler
  │    └─ PatternEngine (SPI)   ← the extension point
  │         ├─ OffsetTileEngine   basic seam tiles   (this repo, lowest priority)
  │         └─ … engines from pattern-forge-pro register here at higher priority (private)
  └─ PatternRepository  Spring Data JPA (H2) — the saved pattern library
```

### Engine selection (capability routing)

`PatternEngine` is a Java SPI. Each engine declares a `priority()` and `handles(request)`; the registry
routes each request to the **highest-priority engine that can handle it**. Requests carrying a `group=`,
`type=interlace` or `type=knot` parameter are claimed by the specialized engines in `pattern-forge-pro`
when that pack is on the classpath; everything else falls to the best available seam engine. New
archetypes need no controller change, just a new engine jar on the classpath — and without
`pattern-forge-pro`, every request degrades gracefully to the basic engine.

## Run & tests

```sh
mvn test                 # unit + web (@WebMvcTest) + repository (@DataJpaTest)
mvn spring-boot:run      # basic-engine service on http://localhost:8080
```

## API by example

```sh
# seam tile (works with this repo alone)
curl -F "image=@photo.png" \
  "http://localhost:8080/api/patterns?x=40&y=40&w=64&h=64&mode=MIRROR&blend=0.3" --output tile.png

# the following need pattern-forge-pro running (step 2 above):
curl -F "image=@photo.png" "http://localhost:8080/api/patterns?x=0&y=0&w=128&h=128&group=p4m" --output wallpaper.png
curl -F "image=@any.png"   "http://localhost:8080/api/patterns?x=0&y=0&w=256&h=256&type=interlace&period=48" --output weave.png
curl -F "image=@any.png"   "http://localhost:8080/api/patterns?x=0&y=0&w=432&h=432&type=knot&period=48&breaks=216,216,H" --output knot.png

curl http://localhost:8080/api/engines     # which engine is active + all discovered
curl http://localhost:8080/api/patterns     # the saved library
```

Seam modes: `OFFSET`, `MIRROR`, `EDGE_BLEND`. Wallpaper groups: `p1 p2 pm pmm p4 p4m`. The interlace/knot
generators synthesize from parameters, so the uploaded image is a placeholder for them.

## Status

Reference implementation built with AI-assisted workflows, reviewed and hardened. The public shell and
the basic engine are complete and tested; the richer engines are developed separately in
`pattern-forge-pro`. Not a production service.

## License

[MIT](LICENSE) © 2026 Adrian Rosario. The `pattern-forge-pro` engine pack is a separate, private project
and is not covered by this license.
