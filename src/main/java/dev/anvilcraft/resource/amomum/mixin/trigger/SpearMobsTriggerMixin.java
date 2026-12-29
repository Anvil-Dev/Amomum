package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.SpearMobsTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SpearMobsTrigger.class)
public abstract class SpearMobsTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureSpearCount(ServerPlayer player, int number, Operation<Void> original) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(
            trigger,
            player,
            tag -> tag.putInt("count", number)
        )) {
            original.call(player, number);
        }
    }
}
