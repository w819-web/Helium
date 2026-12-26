# Validation status — Helium 2.4.0

- Reviewed relevant 26.4.x NeoForge APIs: `ExtractLevelRenderStateEvent`, `AddSectionGeometryEvent`, `RenderLevelStageEvent.AfterLevel`, `LevelRenderer.sectionRenderDispatcher()`, and `SectionRenderDispatcher` queue/buffer metrics.
- Compiled all project Java sources against local compile-time API stubs with the available JDK 21: **passed**.
- Ran engine smoke tests for squared-distance math, chunk request deduplication, dispatcher pressure detection, optional entity distance culling, and empty particle-group removal: **passed**.
- Reused a fixed report buffer to avoid allocating a fresh frame-sample array on each telemetry report; memory warnings are edge-triggered to avoid repeated log spam.
- **Not verified:** full Gradle `build`, NeoForge compile, `runClient`, in-game visual compatibility, FPS improvement, memory reduction, or CPU improvement. The target project requires JDK 25 and the configured ModDevGradle plugin.
- Entity distance culling is OFF by default. Chunk Engine observes the live dispatcher and backs off Helium diagnostics under pressure; it does not alter vanilla mesh scheduling. Particle Engine removes empty quad groups only. CPU/Memory Engines monitor and reduce Helium's own diagnostic overhead; they do not change Minecraft's private worker pools or JVM heap policy.
