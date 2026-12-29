package dev.anvilcraft.resource.amomum.api;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/**
 * 进度奖励函数执行前的上下文快照。
 *
 * <p>扩展回调可直接向 {@link #data()} 写入额外顶层键，写入的键会在生成 {@code raw}
 * 快照之前生效，并且键名必须仅包含字母、数字或下划线以兼容原版宏语法。
 *
 * @param advancement 完成的进度句柄
 * @param criterion 触发本次进度完成的条件名称，自动空条件进度为空字符串
 * @param triggerId 触发该条件的触发器注册表标识，无触发器时为 {@code null}
 * @param source 本次进度完成的触发来源
 * @param player 获得该进度的服务端玩家
 * @param data 将作为宏参数传入函数的顶层 NBT 数据
 */
public record AdvancementContextSnapshot(
    AdvancementHolder advancement,
    String criterion,
    @Nullable Identifier triggerId,
    AdvancementTriggerSource source,
    ServerPlayer player,
    CompoundTag data
) {
}
