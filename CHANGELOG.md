## Create: Dragons Plus 1.11.10 — Minecraft 1.21.11

### Added

* Fluid Hatches can mount above and below tanks. Wrench rotation keeps the filter aligned.
* Ponder plugins can group related tag entries and cycle through their icons.
* Deployers can wax additional blocks while keeping the Honeycomb Block. Bulk Washing can advance oxidation when enabled.
* Added Fabric APIs for block freezers, advancements, configurable tanks, consuming open pipes, recipes, tags and registration.

### Changed

* Automated Coloring has its own switch. A Mechanical Mixer can process four identical items with 125 mB or one with 32 mB for eight-item dyeing recipes. One-to-one dyeing costs 250 mB. Explicit recipe amounts take priority.
* Sandpaper removes one layer of wax or oxidation at a time. Generated conversions preserve existing recipes and skip customized inputs.
* Coloring supports shulkers and preserves data when replacing compatible block entities.

## Create: Dragons Plus 1.11.8 — Minecraft 1.21.11

### Added

* Added a dedicated Automated Coloring JEI category for Mechanical Mixer recipes that use dye fluids. Dye items and equivalent items in their dye tags can now find both Automated Coloring and Bulk Coloring recipes, with rotating dye-bucket icons for both categories.

### Fixed

* Fixed rare package models loading too late, which could crash the client when rare packages were placed.

### Compatibility

* Optional NeoForge integrations, including Ars Nouveau and Aether, remain unavailable in the Create-Fly build.
