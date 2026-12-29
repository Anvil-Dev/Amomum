package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.DistanceTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(DistanceTrigger.class)
public abstract class DistanceTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureDistance(ServerPlayer player, Vec3 startPosition, Operation<Void> original) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        Vec3 endPosition = player.position();
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("start_position", AdvancementNbtEncoder.encodeVec3(startPosition));
            tag.put("end_position", AdvancementNbtEncoder.encodeVec3(endPosition));
            tag.putDouble("distance", startPosition.distanceTo(endPosition));
        })) {
            original.call(player, startPosition);
        }
    }
}
