package dev.anvilcraft.resource.amomum.context;

import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.api.AdvancementTriggerSource;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;

/**
 * 维护当前线程内进度触发器与进度授予的嵌套作用域栈。
 *
 * <p>使用双栈结构避免在奖励函数递归触发其他进度或跨玩家授予进度时发生上下文污染。
 */
public final class AdvancementContextScope {
    private static final ThreadLocal<Deque<TriggerFrame>> TRIGGER_STACK = ThreadLocal.withInitial(ArrayDeque::new);
    private static final ThreadLocal<Deque<AwardFrame>> AWARD_STACK = ThreadLocal.withInitial(ArrayDeque::new);

    private AdvancementContextScope() {
    }

    public static AdvancementMacroApi.Scope pushTrigger(
        CriterionTrigger<?> trigger,
        ServerPlayer player,
        Consumer<CompoundTag> writer
    ) {
        Deque<TriggerFrame> stack = TRIGGER_STACK.get();
        TriggerFrame frame = new TriggerFrame(trigger, player, writer);
        stack.push(frame);
        return () -> popTrigger(stack, frame);
    }

    public static AdvancementMacroApi.Scope pushAward(
        AdvancementHolder advancement,
        String criterion,
        ServerPlayer player,
        boolean automatic
    ) {
        Deque<AwardFrame> stack = AWARD_STACK.get();
        TriggerFrame matched = automatic ? null : matchActiveTrigger(advancement, criterion, player);
        AdvancementTriggerSource source;
        if (automatic) {
            source = AdvancementTriggerSource.AUTOMATIC;
        } else if (matched != null) {
            source = AdvancementTriggerSource.TRIGGER;
        } else {
            source = AdvancementTriggerSource.COMMAND;
        }
        AwardFrame frame = new AwardFrame(advancement, criterion, player, source, matched);
        stack.push(frame);
        return () -> popAward(stack, frame);
    }

    public static @Nullable AwardFrame currentAward(ServerPlayer player) {
        Deque<AwardFrame> stack = AWARD_STACK.get();
        AwardFrame frame = stack.peek();
        if (frame == null || frame.player() != player) {
            return null;
        }
        return frame;
    }

    private static @Nullable TriggerFrame matchActiveTrigger(
        AdvancementHolder advancement,
        String criterionName,
        ServerPlayer player
    ) {
        TriggerFrame top = TRIGGER_STACK.get().peek();
        if (top == null || top.player() != player) {
            return null;
        }
        Criterion<?> criterion = advancement.value().criteria().get(criterionName);
        if (criterion == null || criterion.trigger() != top.trigger()) {
            return null;
        }
        return top;
    }

    private static void popTrigger(Deque<TriggerFrame> stack, TriggerFrame expected) {
        if (stack.peek() == expected) {
            stack.pop();
        } else {
            stack.removeFirstOccurrence(expected);
        }
        if (stack.isEmpty()) {
            TRIGGER_STACK.remove();
        }
    }

    private static void popAward(Deque<AwardFrame> stack, AwardFrame expected) {
        if (stack.peek() == expected) {
            stack.pop();
        } else {
            stack.removeFirstOccurrence(expected);
        }
        if (stack.isEmpty()) {
            AWARD_STACK.remove();
        }
    }

    public record TriggerFrame(
        CriterionTrigger<?> trigger,
        ServerPlayer player,
        Consumer<CompoundTag> writer
    ) {
    }

    public record AwardFrame(
        AdvancementHolder advancement,
        String criterion,
        ServerPlayer player,
        AdvancementTriggerSource source,
        @Nullable TriggerFrame triggerFrame
    ) {
    }
}
