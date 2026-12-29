package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.DefaultBlockInteractionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(DefaultBlockInteractionTrigger.class)
public abstract class DefaultBlockInteractionTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureBlock(ServerPlayer player, BlockPos pos, Operation<Void> original) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        BlockState state = player.level().getBlockState(pos);
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("pos", AdvancementNbtEncoder.encodeBlockPos(pos));
            tag.put("block", AdvancementNbtEncoder.encodeBlockState(state));
        })) {
            original.call(player, pos);
        }
    }
}
