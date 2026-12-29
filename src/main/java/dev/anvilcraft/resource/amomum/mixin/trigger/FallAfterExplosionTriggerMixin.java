package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.FallAfterExplosionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FallAfterExplosionTrigger.class)
public abstract class FallAfterExplosionTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureFall(
        ServerPlayer player,
        Vec3 startPosition,
        @Nullable Entity cause,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        Vec3 endPosition = player.position();
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("start_position", AdvancementNbtEncoder.encodeVec3(startPosition));
            tag.put("end_position", AdvancementNbtEncoder.encodeVec3(endPosition));
            tag.putDouble("distance", startPosition.distanceTo(endPosition));
            if (cause != null) {
                tag.put("cause", AdvancementNbtEncoder.encodeEntity(cause, Amomum.config().includeFullEntityNbt));
            }
        })) {
            original.call(player, startPosition, cause);
        }
    }
}
