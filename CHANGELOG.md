## Create: Dragons Plus 1.11.10 — Minecraft 1.21.11

### Fixed

* Fixed a bug that let the Mechanical Mixer consume items or Dye Fluid from the Basin's outputs during Automated Coloring.
* Automatic Bulk Coloring now skips items that already match the target color.
* Fixed Sandpaper Polishing and Bulk Sanding for modded copper blocks. Each pass removes wax or reverses one stage of oxidation.

### Changed

* For recipes that dye eight items with one dye, the Mechanical Mixer now uses 125 mB of Dye Fluid for four identical items or 32 mB for a single item. JEI shows both batch sizes.
* Recipes that use one dye per item cost 250 mB. Custom coloring recipes keep their specified dye cost.
* In `server.json`, `recipes.enableAutomatedColoring` now controls mixer coloring and its JEI category independently of `recipes.enableBulkColoring`.

### Updated

* Fluid Hatches now attach to the top and bottom of tanks. Use a wrench to rotate the filter.
* Dye Fluid can now recolor shulkers. Bulk Coloring preserves the contents of shulker boxes.
* Grouped Ponder icons cycle through related items. Scroll over an icon to select an item.
* Deployers can wax more blocks without consuming the Honeycomb Block. In `common.json` under `features.recipe`, `recipe/deploying/waxing` is enabled by default. The `create_dragons_plus:not_applicable_for_waxing` block tag excludes blocks from these recipes.
* Bulk Washing can advance unwaxed blocks by one oxidation stage per pass. This is off by default. Enable `recipe/splashing/oxidation` under `features.recipe` in `common.json`.
