package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.BeeNestDestroyedTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BeeNestDestroyedTrigger.class)
public abstract class BeeNestDestroyedTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureBeeNest(
        ServerPlayer player,
        BlockState state,
        ItemStack itemStack,
        int numBeesInside,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("block", AdvancementNbtEncoder.encodeBlockState(state));
            tag.put("item", AdvancementNbtEncoder.encodeItem(itemStack, player.registryAccess()));
            tag.putInt("num_bees_inside", numBeesInside);
        })) {
            original.call(player, state, itemStack, numBeesInside);
        }
    }
}
