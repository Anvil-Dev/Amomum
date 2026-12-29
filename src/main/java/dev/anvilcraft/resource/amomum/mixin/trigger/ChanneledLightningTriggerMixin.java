package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.ChanneledLightningTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Collection;

@Mixin(ChanneledLightningTrigger.class)
public abstract class ChanneledLightningTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureVictims(
        ServerPlayer player,
        Collection<? extends Entity> victims,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(
            trigger,
            player,
            tag -> tag.put("victims", AdvancementNbtEncoder.encodeEntities(victims, Amomum.config().includeFullEntityNbt))
        )) {
            original.call(player, victims);
        }
    }
}
