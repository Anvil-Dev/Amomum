package dev.anvilcraft.resource.amomum.api;

/**
 * 进度上下文扩展回调。
 *
 * <p>用于在 Amomum 将进度上下文提交给奖励函数之前，向顶层 NBT 追加自定义字段。
 */
@FunctionalInterface
public interface AdvancementContextContributor {
    /**
     * 向本次进度宏输入追加自定义字段。
     *
     * @param snapshot 当前进度的上下文快照与可写顶层 NBT
     */
    void contribute(AdvancementContextSnapshot snapshot);
}
