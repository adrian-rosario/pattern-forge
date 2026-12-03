# Contributing

Thanks for your interest in Pattern Forge.

## Conventions

- **CLI-first.** Everything builds, runs and tests with `mvn` and `curl` — no IDE
  or run configs required. There is no Maven wrapper; use a system `mvn`
  (`brew install maven` if needed).
- **Small, single-purpose files** with clear names.
- **Tests on all real logic.** The tiling engine is plain Java (JUnit 5); the web
  layer uses `@WebMvcTest` + `MockMvc`; persistence uses `@DataJpaTest`.
- **Conventional commits** (`feat:`, `fix:`, `test:`, `docs:`, `refactor:`).
- CI must be green (`mvn -B test`).

## Adding a tiling engine

Implement `com.agrdesign.patternforge.engine.PatternEngine`, give it a `priority()`
higher than the engine you want to supersede, and register it in
`META-INF/services/com.agrdesign.patternforge.engine.PatternEngine`. It will be
discovered automatically. Keep engines free of Spring and image-IO so they stay
unit-testable on raw rasters.

## Scope

This repo is the open shell + a reference engine. Proprietary seam-removal work
belongs in the separate private engine, not here.
