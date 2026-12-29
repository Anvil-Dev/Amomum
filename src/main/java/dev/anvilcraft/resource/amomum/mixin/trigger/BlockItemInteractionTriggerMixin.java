package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.AnyBlockInteractionTrigger;
import net.minecraft.advancements.criterion.ItemUsedOnLocationTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({AnyBlockInteractionTrigger.class, ItemUsedOnLocationTrigger.class})
public abstract class BlockItemInteractionTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureBlockAndItem(ServerPlayer player, BlockPos pos, ItemInstance tool, Operation<Void> original) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        BlockState state = player.level().getBlockState(pos);
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("pos", AdvancementNbtEncoder.encodeBlockPos(pos));
            tag.put("block", AdvancementNbtEncoder.encodeBlockState(state));
            CompoundTag encodedTool = AdvancementNbtEncoder.encodeItem(tool, player.registryAccess());
            tag.put("tool", encodedTool);
            tag.put("item", encodedTool.copy());
        })) {
            original.call(player, pos, tool);
        }
    }
}
