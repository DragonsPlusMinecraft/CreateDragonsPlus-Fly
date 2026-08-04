## Create: Dragons Plus 1.11.4 Preview 1

### Changed

* Ported the project to Minecraft 1.21.11, Fabric Loader, Fabric API, and Create-Fly 6.0.9-5.
* Replaced NeoForge, Registrate, Porting Lib, and external Flywheel/Ponder APIs with Fabric and Create-Fly equivalents.
* Split client-only code from common/server code and migrated configuration files to JSON.
* Renamed the published artifact to `create-dragons-plus-fly-1.21.11` to distinguish it from the upstream NeoForge artifact.

### Added

* Added Fabric Transfer support for Fluid Hatch interactions, tanks, basins, pipes, and fluid containers.
* Added Fabric resource conditions, synchronized coloring catalyst data maps, dynamic recipe rebuilding, and downstream dye-variant registration.
* Restored JEI categories, Ponder scenes, dye and Dragon's Breath fluid rendering, fog, cauldrons, dripstone, open-pipe effects, and entity interactions.

### Fixed

* Restored dragon-head orientation checks for Bulk Ending and dye-fluid concrete powder conversion.
* Corrected dye-fluid alpha handling, resource-pack catalyst priority, Fluid Hatch filter rendering, and rare package texture atlas references.

### Compatibility

* Requires Create-Fly `>=6.0.9-5 <6.1.0` on Minecraft 1.21.11.
* Optional integrations from the NeoForge release are not included in this preview.
