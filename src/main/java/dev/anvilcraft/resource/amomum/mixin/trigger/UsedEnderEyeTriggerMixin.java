package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.UsedEnderEyeTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(UsedEnderEyeTrigger.class)
public abstract class UsedEnderEyeTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureFeature(ServerPlayer player, BlockPos feature, Operation<Void> original) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        double dx = player.getX() - feature.getX();
        double dz = player.getZ() - feature.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("feature_pos", AdvancementNbtEncoder.encodeBlockPos(feature));
            tag.putDouble("distance", distance);
        })) {
            original.call(player, feature);
        }
    }
}
