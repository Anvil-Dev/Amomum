<div align="center">

<img src="docs/icon.png" width="256" height="256" alt="Amomum icon">

# Amomum

**A NeoForge mod that passes advancement trigger context as NBT macro arguments to advancement reward functions.**

English | [简体中文](README.zh_CN.md)

</div>

Amomum injects Mixin hooks into Minecraft advancement triggers so that when a criterion completes an advancement with a reward `mcfunction`, the trigger context is serialized into a sanitized NBT compound and passed directly as macro arguments to that reward function.

## Core Context Fields

Every advancement reward function receives the following top-level macro fields (along with trigger-specific fields when available):

- `advancement`: Advancement identifier string.
- `criterion`: Completed criterion name.
- `trigger`: Trigger type identifier string.
- `source`: Advancement award source identifier.
- `player_name` / `player_uuid`: Scoreboard name and UUID string of the player.
- `dimension`: Dimension identifier where the advancement completed.
- `x`, `y`, `z`: Exact player coordinates.
- `block_x`, `block_y`, `block_z`: Integer block coordinates of the player.
- `player`: Encoded player entity compound (`type`, `uuid`, `uuid_int_array`, `name`, `display_name`, `pos`, `block_pos`, `dimension`, `gamemode`, and optional full `nbt`).
- `raw`: Copy of the full sanitized context compound (excluding `raw` itself) for direct storage into command storage.

Keys that are reserved (`advancement`, `criterion`, `trigger`, `source`, `raw`) or do not match vanilla macro variable naming rules are filtered out before instantiation.

## Extension API

Other mods can supply custom trigger contexts or append global macro fields through `AdvancementMacroApi`:

- `AdvancementMacroApi.openTriggerScope(CriterionTrigger<?> trigger, ServerPlayer player, Consumer<CompoundTag> writer)`: Opens a thread-local scope around custom trigger execution; `writer` runs lazily only if the trigger grants an advancement with a reward function.
- `AdvancementMacroApi.registerContributor(AdvancementContextContributor contributor)` / `unregisterContributor(...)`: Registers or removes a global contributor invoked when assembling every advancement macro payload.

## Server Configuration

Server configuration is managed via AnvilLib Config (`amomum`, `ModConfig.Type.SERVER`):

| Option | Default | Description |
| --- | --- | --- |
| `enabled` | `true` | Pass advancement context NBT as macro arguments when executing advancement reward functions. |
| `includeFullEntityNbt` | `false` | Attach full serialized entity NBT under the `nbt` field when encoding entity contexts. |
| `logMacroInstantiationErrors` | `true` | Log a warning with advancement and function details when a reward macro function fails to instantiate. |
| `debugLogContext` | `false` | Log the serialized NBT context passed into each advancement reward function. |

## Environment

- Minecraft: `26.1.2`
- NeoForge: `26.1.2.114`
- Java: `25`
- AnvilLib: `2.0.1+snapshot.786`
- Mod ID: `amomum`

## Development

```bash
# Compile, test, and build
./gradlew build

# Run client
./gradlew runClient

# Run dedicated server
./gradlew runServer
```

## License

This project is licensed under the MIT License. See [LICENSE](./LICENSE) for details.
