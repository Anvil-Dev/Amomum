package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.TargetBlockTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TargetBlockTrigger.class)
public abstract class TargetBlockTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureTargetHit(
        ServerPlayer player,
        Entity projectile,
        Vec3 hitPosition,
        int signalStrength,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("projectile", AdvancementNbtEncoder.encodeEntity(projectile, Amomum.config().includeFullEntityNbt));
            tag.put("hit_position", AdvancementNbtEncoder.encodeVec3(hitPosition));
            tag.putInt("signal_strength", signalStrength);
        })) {
            original.call(player, projectile, hitPosition, signalStrength);
        }
    }
}
