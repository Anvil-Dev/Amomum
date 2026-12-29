<div align="center">

<img src="docs/icon.png" width="256" height="256" alt="草果图标">

# 草果（Amomum）

**将进度触发上下文作为 NBT 宏参数传递给进度奖励函数的 NeoForge 模组。**

[English](README.md) | 简体中文

</div>

Amomum 通过 Mixin 挂载到 Minecraft 的进度触发器上，当某个进度条件完成并执行奖励 `mcfunction` 时，自动将触发上下文序列化并校验为合法的 NBT 复合标签，作为宏参数直接传入该奖励函数。

## 核心上下文字段

每个进度奖励函数都会收到以下顶层宏字段（以及对应触发器写入的专属字段）：

- `advancement`：进度标识符字符串。
- `criterion`：触发完成的条件名称。
- `trigger`：触发器类型标识符字符串。
- `source`：进度授予来源标识。
- `player_name` / `player_uuid`：玩家记分板名称与 UUID 字符串。
- `dimension`：完成进度时所在维度标识符。
- `x`、`y`、`z`：玩家精确坐标。
- `block_x`、`block_y`、`block_z`：玩家所在方块整数坐标。
- `player`：编码后的玩家实体复合标签（含 `type`、`uuid`、`uuid_int_array`、`name`、`display_name`、`pos`、`block_pos`、`dimension`、`gamemode` 及可选的完整 `nbt`）。
- `raw`：完整的校验后上下文快照副本（不含 `raw` 自身），便于直接转存至 command storage。

保留元信息键（`advancement`、`criterion`、`trigger`、`source`、`raw`）与不符合原版宏变量名规范的键会在实例化前自动过滤。

## 扩展 API

第三方模组可通过 `AdvancementMacroApi` 提供自定义触发器上下文或追加全局宏字段：

- `AdvancementMacroApi.openTriggerScope(CriterionTrigger<?> trigger, ServerPlayer player, Consumer<CompoundTag> writer)`：为自定义触发器打开线程局部作用域；`writer` 仅在本次触发确实授予带奖励函数的进度时延迟执行。
- `AdvancementMacroApi.registerContributor(AdvancementContextContributor contributor)` / `unregisterContributor(...)`：注册或注销全局上下文扩展回调，在每次组装进度宏载荷时执行。

## 服务端配置

服务端配置通过 AnvilLib Config 管理（`amomum`，`ModConfig.Type.SERVER`）：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `enabled` | `true` | 执行进度奖励函数时是否将进度上下文 NBT 作为宏参数传入。 |
| `includeFullEntityNbt` | `false` | 序列化实体上下文时是否在 `nbt` 字段附带完整的实体 NBT。 |
| `logMacroInstantiationErrors` | `true` | 奖励宏函数实例化失败时记录包含进度与函数详情的警告日志。 |
| `debugLogContext` | `false` | 在日志中输出传入每个进度奖励函数的序列化 NBT 上下文。 |

## 环境信息

- Minecraft：`26.1.2`
- NeoForge：`26.1.2.114`
- Java：`25`
- AnvilLib：`2.0.1+snapshot.786`
- Mod ID：`amomum`

## 开发指南

```bash
# 编译、测试并构建
./gradlew build

# 启动客户端
./gradlew runClient

# 启动服务端
./gradlew runServer
```

## 许可证

本项目采用 MIT 许可证发布，详情见 [LICENSE](./LICENSE)。
