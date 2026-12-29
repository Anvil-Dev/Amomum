package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.LevitationTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LevitationTrigger.class)
public abstract class LevitationTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureLevitation(ServerPlayer player, Vec3 start, int duration, Operation<Void> original) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("start_position", AdvancementNbtEncoder.encodeVec3(start));
            tag.putDouble("distance", start.distanceTo(player.position()));
            tag.putInt("duration", duration);
        })) {
            original.call(player, start, duration);
        }
    }
}
