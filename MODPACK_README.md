# Modpack and datapack notes

This Create-Fly fork targets Minecraft 26.3 and currently ships the core Create: Dragons Plus features only. Optional integrations from the NeoForge release are not included.

## Required mods

- Fabric Loader 0.20.1 or newer
- Fabric API 0.170.0 for Minecraft 26.3 or newer
- Create-Fly 6.0.9-3 (`>=6.0.9-3 <6.1.0`)
- JEI 31.24.0.132 is optional. If you install it, also install [MezzConfig 0.7.6 for Fabric 26.3](https://modrinth.com/mod/mezzconfig/version/MzGKWwYI).

## Configuration

Configuration is stored in JSON:

- `config/create_dragons_plus/common.json`
- `config/create_dragons_plus/server.json`
- `config/create_dragons_plus/client.json`

The common configuration controls feature availability, the server configuration controls recipes and fluid behavior, and the client configuration controls fluid fog distance. NeoForge TOML files are not read.

## Tags

### Fluids

- `c:dyes` contains all registered dye fluids.
- `c:dyes/<color>` contains a specific vanilla dye fluid, such as `c:dyes/red`.
- `c:dragon_breath` contains Liquid Dragon's Breath.
- `create_dragons_plus:swimmable` contains CDP fluids that use swimming/contact behavior.

### Items

- `c:buckets/dye` contains all registered dye-fluid buckets.
- `c:buckets/dye/<color>` contains a specific vanilla dye-fluid bucket.
- `c:buckets/dragon_breath` contains the Dragon's Breath bucket.
- `create_dragons_plus:dyes/minecraft/<color>` contains source dye items used by dye-fluid recipes.
- `create_dragons_plus:not_applicable_for_coloring` excludes items from automatic Bulk Coloring detection.

### Blocks

- `create_dragons_plus:passive_block_freezers` contains Bulk Freezing catalysts.
- `create_dragons_plus:fan_processing_catalysts/sanding` contains Bulk Sanding catalysts and uses the convention tag `c:sands`.
- `create_dragons_plus:fan_processing_catalysts/ending` contains Bulk Ending catalysts.
- `create_dragons_plus:not_applicable_for_polishing` excludes blocks from automatic polished-block matching.
- `create_dragons_plus:not_applicable_for_waxing` excludes blocks from generated Deployer waxing recipes.

## Bulk Coloring catalyst data

Bulk Coloring catalysts use reloadable JSON data at these paths:

- `data/create_dragons_plus/data_maps/fluid/fan_processing_catalysts/coloring.json`
- `data/create_dragons_plus/data_maps/block/fan_processing_catalysts/coloring.json`

The format retains the existing `replace` and `values` fields. A selector may be a direct registry ID or a tag prefixed with `#`; the value is a registered dye-variant ID.

```json
{
  "replace": false,
  "values": {
    "#c:dyes/red": "minecraft:red",
    "minecraft:red_concrete": "minecraft:red"
  }
}
```

Higher-priority packs override lower-priority selectors. Invalid selectors, missing registry entries, and unknown dye variants are logged and skipped. Changes are resolved after tags load and synchronized to connected clients after `/reload`.

## Recipes and processing

- `create_dragons_plus:coloring` provides Bulk Coloring.
- `create_dragons_plus:freezing` provides Bulk Freezing.
- `create_dragons_plus:sanding` provides Bulk Sanding.
- `create_dragons_plus:ending` provides Bulk Ending.

In `server.json`, `recipes.enableBulkColoring` controls the fan and `recipes.enableAutomatedColoring` controls the Mechanical Mixer. Their JEI categories follow the same settings. Explicit coloring recipes take priority and use their own `dye_fluid_amount` in Fabric units.

A bucket holds 81,000 Fabric units. The mixer uses the following amounts for automatic dyeing.

| Crafting input per dye | Items processed | Dye fluid |
| --- | ---: | ---: |
| 1 item | 1 | 20,250 units (250 mB) |
| 8 items | 4 identical items | 10,125 units (125 mB) |
| 8 items | 1 when a batch cannot run | 2,592 units (32 mB) |

Items in a batch must have matching components. The mixer skips unchanged outputs.

Recipe generation runs on data pack reload. In `common.json` under `features.recipe`, `recipe/deploying/waxing` fills missing waxing recipes by default. The Deployer keeps the Honeycomb Block. Enable `recipe/splashing/oxidation` to advance unwaxed blocks by one stage per wash. Sandpaper removes wax or reverses one oxidation stage per pass. Existing recipes keep priority.

Dragon heads only activate Bulk Ending when they face the incoming air current.

## Fluids and Fluid Hatch

Dye fluids and Liquid Dragon's Breath support buckets, cauldrons, open pipes, entity/item contact behavior, and environment-specific vaporization. Dragon's Breath also supports dripstone cauldron filling when enabled.

Fluid Hatches attach to sides, floors and ceilings. A wrench rotates a vertical hatch without changing its target. Each hatch proxies Fabric `FluidStorage.SIDED` from its exposed side to the adjacent target. It supports Fabric fluid containers and Create-Fly's generic emptying/filling recipes, and its filter accepts fluid filters.
