package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.StartRidingTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(StartRidingTrigger.class)
public abstract class StartRidingTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureVehicle(ServerPlayer player, Operation<Void> original) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            Entity vehicle = player.getVehicle();
            if (vehicle != null) {
                tag.put("vehicle", AdvancementNbtEncoder.encodeEntity(vehicle, Amomum.config().includeFullEntityNbt));
            }
        })) {
            original.call(player);
        }
    }
}
