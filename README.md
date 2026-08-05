# Create: Dragons Plus — Create-Fly

Create: Dragons Plus is a shared library for DragonsPlusMinecraft Create add-ons. This fork targets **Minecraft 1.21.11**, **Fabric**, and [Create-Fly](https://modrinth.com/mod/create-fly) `6.0.9-5`.

The active source is [MarbleGateKeeper/CreateDragonsPlus-Fly](https://github.com/MarbleGateKeeper/CreateDragonsPlus-Fly). The seven optional integrations from the NeoForge project are not included in this first Fabric release.

## Dependency

```groovy
repositories {
    maven { url = 'https://maven.dragons.plus/releases' }
}

dependencies {
    modImplementation("plus.dragons.createdragonsplus:create-dragons-plus-fly-1.21.11:${create_dragons_plus_version}")
}
```

The published library exposes Fabric API and Create-Fly through Gradle `api`/Maven compile dependencies. Consumers normally do not need to declare them again. The supported Create-Fly range is `>=6.0.9-5 <6.1.0`.

The current preview is `1.11.4-p2`. It restores server-safe Blaze machine foundations and stress configuration for downstream addons. Blaze renderers, Visuals, model providers, and contraption render attachments are client-only APIs.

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

See [MIGRATION.md](MIGRATION.md) for the API changes from the NeoForge/Registrate release.

## Development

Java 21 is required. The main verification commands are:

```text
./gradlew clean spotlessCheck test compileApiTestJava runDatagen build
```

Create-Fly is published on CurseForge as project [1346281](https://www.curseforge.com/minecraft/mc-mods/create-fly). Modrinth and CurseForge releases of this project declare `create-fly` as a required dependency.
