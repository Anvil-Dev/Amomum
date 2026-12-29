package dev.anvilcraft.resource.amomum;

import dev.anvilcraft.lib.v2.config.Comment;
import dev.anvilcraft.lib.v2.config.Config;
import dev.anvilcraft.lib.v2.config.ConfigScreenStyle;
import net.neoforged.fml.config.ModConfig;

/**
 * Amomum 服务端配置，通过 AnvilLib Config 自动生成配置文件与侧栏界面。
 */
@Config(name = "amomum", type = ModConfig.Type.SERVER, screenStyle = ConfigScreenStyle.SIDEBAR)
public class AmomumConfig {
    @Comment("Pass advancement context NBT as macro arguments when executing advancement reward functions.")
    public boolean enabled = true;

    @Comment("Attach full serialized entity NBT under the 'nbt' field when serializing entity contexts.")
    public boolean includeFullEntityNbt = false;

    @Comment("Log a warning with advancement and function details when a reward macro function fails to instantiate.")
    public boolean logMacroInstantiationErrors = true;

    @Comment("Log the serialized NBT context passed into each advancement reward function.")
    public boolean debugLogContext = false;
}
