package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.ItemDurabilityTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemDurabilityTrigger.class)
public abstract class ItemDurabilityTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureDurability(
        ServerPlayer player,
        ItemStack itemStack,
        int newDurability,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        int oldDurability = itemStack.getDamageValue();
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("item", AdvancementNbtEncoder.encodeItem(itemStack, player.registryAccess()));
            tag.putInt("old_durability", oldDurability);
            tag.putInt("new_durability", newDurability);
            tag.putInt("delta", oldDurability - newDurability);
        })) {
            original.call(player, itemStack, newDurability);
        }
    }
}
