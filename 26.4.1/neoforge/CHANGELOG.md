# Changelog

## 2.4.0
- Added live section-dispatcher queue and free-buffer telemetry through the 26.4.x `RenderLevelStageEvent.AfterLevel` API.
- Added adaptive backoff for Helium CPU sampling and performance report generation while chunk compilation is under pressure.
- Reused a fixed-size frame report buffer to reduce telemetry allocations.
- Changed heap warning logging to trigger only when crossing the configured threshold.
- Kept optional entity distance culling allocation-free by using vanilla's precomputed squared camera distance.
- Kept entity distance culling disabled by default; no change to vanilla mesh scheduling or entity simulation.
