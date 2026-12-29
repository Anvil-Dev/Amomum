package dev.anvilcraft.resource.amomum.api;

import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Amomum 对外公开扩展入口，供第三方模组自定义触发器推送上下文或统一追加宏字段。
 */
public final class AdvancementMacroApi {
    private static final CopyOnWriteArrayList<AdvancementContextContributor> CONTRIBUTORS = new CopyOnWriteArrayList<>();

    private AdvancementMacroApi() {
    }

    /**
     * 为自定义 {@link CriterionTrigger} 打开一个线程局部上下文作用域。
     *
     * <p>建议配合 {@code try-with-resources} 包裹 {@code trigger(player, ...)} 调用。
     * {@code writer} 仅在本次触发确实使带奖励函数的进度完成时才会延迟执行。
     *
     * @param trigger 当前正在执行的触发器实例
     * @param player 触发进度的服务端玩家
     * @param writer 将触发器特有上下文写入目标 {@link CompoundTag} 的回调
     * @return 关闭时弹出当前作用域的句柄
     */
    public static Scope openTriggerScope(
        CriterionTrigger<?> trigger,
        ServerPlayer player,
        Consumer<CompoundTag> writer
    ) {
        Objects.requireNonNull(trigger, "trigger");
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(writer, "writer");
        return AdvancementContextScope.pushTrigger(trigger, player, writer);
    }

    /**
     * 注册全局上下文扩展回调，在每次构建进度宏输入时执行。
     *
     * @param contributor 扩展回调
     */
    public static void registerContributor(AdvancementContextContributor contributor) {
        Objects.requireNonNull(contributor, "contributor");
        CONTRIBUTORS.addIfAbsent(contributor);
    }

    /**
     * 注销已注册的全局上下文扩展回调。
     *
     * @param contributor 扩展回调
     * @return 若回调此前已注册并被成功移除则返回 {@code true}
     */
    public static boolean unregisterContributor(AdvancementContextContributor contributor) {
        Objects.requireNonNull(contributor, "contributor");
        return CONTRIBUTORS.remove(contributor);
    }

    /**
     * 返回当前已注册的上下文扩展回调只读视图。
     */
    public static List<AdvancementContextContributor> contributors() {
        return List.copyOf(CONTRIBUTORS);
    }

    /**
     * 不抛出受检异常的作用域关闭句柄。
     */
    @FunctionalInterface
    public interface Scope extends AutoCloseable {
        @Override
        void close();
    }
}
