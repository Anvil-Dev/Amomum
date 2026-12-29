package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.ChangeDimensionTrigger;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ChangeDimensionTrigger.class)
public abstract class ChangeDimensionTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureDimensions(
        ServerPlayer player,
        ResourceKey<Level> from,
        ResourceKey<Level> to,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.putString("from", AdvancementNbtEncoder.encodeResourceKey(from));
            tag.putString("to", AdvancementNbtEncoder.encodeResourceKey(to));
        })) {
            original.call(player, from, to);
        }
    }
}
