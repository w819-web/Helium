# Helium 2.4.0 — Minecraft 26.4.1 / NeoForge

Standalone performance/diagnostics project. Java 25. No Ray, Iris, Sodium, Lithium, or Mixin dependency.

## Implemented integrations

- **Rendering Engine:** connected to `ExtractLevelRenderStateEvent`; coordinates post-extraction work without repeating vanilla frustum culling.
- **Entity Engine:** optional distance culling uses vanilla's precomputed `distanceToCameraSq`, avoiding square roots and per-entity allocations. Preserves glowing/outlined entities, name tags, score text, leashes, passenger offsets, invisible states, and fire-animation states. OFF by default because it changes visibility range.
- **Particle Engine:** removes only empty vanilla `QuadParticleRenderState` groups after extraction. Does not remove live particles or change particle simulation.
- **Chunk Engine:** connected to `AddSectionGeometryEvent` and `RenderLevelStageEvent.AfterLevel`. Tracks bounded section-request deduplication and samples the live `SectionRenderDispatcher` compile-queue/free-buffer counts. Under queue pressure, Helium backs off its own CPU sampling and performance-log report work. It does **not** cancel, reorder, or throttle vanilla mesh jobs.
- **Memory Engine:** low-frequency heap/GC monitoring, one warning per threshold crossing, no forced GC.
- **CPU Engine:** low-frequency system-load and Java-thread sampling; doubles its sample interval while the vanilla chunk queue is under pressure. It does not take over Minecraft's private worker pools.
- **Performance core:** fixed-capacity frame ring, p50/p95/p99, asynchronous report writer with a reused report buffer, bounded per-thread caches.

## Important performance truth

The 26.4.1 public NeoForge hooks provide observation points and render-state access, but do not expose safe controls for replacing vanilla chunk mesh generation, entity tick scheduling, or particle spawn/tick queues. Vanilla already performs its own entity frustum checks, so Helium does not repeat an expensive per-entity AABB/frustum pass. Deeper scheduler/mesh compiler changes require version-pinned transformer hooks and broad compatibility testing; they are not falsely represented as completed here.

## Build and test

Requires JDK 25 and Gradle via the Gradle wrapper/IDE Gradle integration. Open in IntelliJ IDEA, reload Gradle, run `build`, then `runClient`. This environment has JDK 21 and no Gradle executable, so a real NeoForge compile/game launch could not be run here. Java source was compiled against local API stubs and engine smoke tests passed; this does not replace a NeoForge build. See `VALIDATION.md` and `CONFIGURATION-ja.md`.
