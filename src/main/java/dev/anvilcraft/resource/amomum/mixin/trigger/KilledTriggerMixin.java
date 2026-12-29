package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.KilledTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(KilledTrigger.class)
public abstract class KilledTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureKill(
        ServerPlayer player,
        Entity entity,
        DamageSource killingBlow,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            boolean fullNbt = Amomum.config().includeFullEntityNbt;
            tag.put("entity", AdvancementNbtEncoder.encodeEntity(entity, fullNbt));
            tag.put("killing_blow", AdvancementNbtEncoder.encodeDamageSource(killingBlow, player.registryAccess(), fullNbt));
        })) {
            original.call(player, entity, killingBlow);
        }
    }
}
