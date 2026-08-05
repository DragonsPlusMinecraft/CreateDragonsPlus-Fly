## Create: Dragons Plus 1.11.4 Preview 2

### Added

* Restored the downstream Blaze machine foundations: `BlazeBlock`, `BlazeBlockEntity`, and `BlazeMovementBehaviour`.
* Added Create-Fly 1.21.11 render-state, Flywheel Visual, contraption rendering, and client model-provider APIs for addon-owned Blaze machines.
* Restored `StressConfig` with direct `Identifier`, `Block`, and `CDPRegistryEntry` registration methods.
* Added a non-packaged API consumer compile check covering the public Blaze and stress extension points.

### Changed

* Blaze hat and goggles models are now registered from the client source set through `BlazeRenderModels`; common block entities no longer expose client `PartialModel` types.
* Stress defaults must be registered before the config is built, and the same `StressConfig` instance must be reused during config reloads.

### Compatibility

* Registrate transform methods, NeoForge render-layer queries, and external Flywheel types remain intentionally unsupported. See `MIGRATION.md` for direct replacements.
* This preview supersedes `1.11.4-p1`; published `p1` artifacts must not be overwritten.
