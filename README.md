# Create: Dragons Plus — Create-Fly

Create: Dragons Plus is a shared library for DragonsPlusMinecraft Create add-ons. This fork targets **Minecraft 26.3**, **Fabric**, and [Create-Fly](https://modrinth.com/mod/create-fly) `6.0.9-3`.

The active source is [MarbleGateKeeper/CreateDragonsPlus-Fly](https://github.com/MarbleGateKeeper/CreateDragonsPlus-Fly). Optional mod integrations from the NeoForge project are outside this Fabric port.

## Dependency

```groovy
repositories {
    maven { url = 'https://maven.dragons.plus/releases' }
    maven {
        url = 'https://api.modrinth.com/maven'
        content { includeGroup 'maven.modrinth' }
    }
}

dependencies {
    implementation("plus.dragons.createdragonsplus:create-dragons-plus-fly-26.3:${create_dragons_plus_version}")
}
```

The published library exposes Fabric API and Create-Fly through Gradle `api`/Maven compile dependencies. Consumers normally do not need to declare them again. The supported Create-Fly range is `>=6.0.9-3 <6.1.0`.

This branch targets `1.11.10`. It includes vertical Fluid Hatches, automatic dye-fluid mixing, copper processing and Ponder tag groups. See [modpack notes](MODPACK_README.md) for recipe settings and fluid amounts.

Add-ons can use the existing Blaze and stress APIs alongside the advancement, freezer, pipe, tank, recipe and tag helpers. Fluid tanks expose Fabric Transfer API storage. Fluid quantities use 81,000 units per bucket. Register Ponder groups from the client Ponder plugin’s `registerTags` callback on each reload. Ponder UI, renderers, model providers, contraption render attachments and JEI categories belong in the client source set.

Add-ons that provide dye variants should declare the early entrypoint below. Providers are applied in mod-ID order, duplicate variant IDs are rejected, and the registry is frozen before blocks and fluids are bootstrapped.

```json
{
  "entrypoints": {
    "create_dragons_plus": [
      "example.addon.ExampleDragonsPlusPlugin"
    ]
  }
}
```

## Development

Java 25 is required. The main verification commands are:

```text
./gradlew spotlessCheck test compileApiTestJava build
./gradlew runDatagen
```

Create-Fly is published on CurseForge as project [1346281](https://www.curseforge.com/minecraft/mc-mods/create-fly). Modrinth and CurseForge releases of this project declare `create-fly` as a required dependency.
