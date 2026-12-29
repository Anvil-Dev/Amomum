package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(InventoryChangeTrigger.class)
public abstract class InventoryChangeTriggerMixin {
    @WrapMethod(method = "trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/ItemStack;III)V")
    private void amomum$captureInventoryChange(
        ServerPlayer player,
        Inventory inventory,
        ItemStack changedItem,
        int slotsFull,
        int slotsEmpty,
        int slotsOccupied,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("item", AdvancementNbtEncoder.encodeItem(changedItem, player.registryAccess()));
            CompoundTag slots = new CompoundTag();
            slots.putInt("full", slotsFull);
            slots.putInt("empty", slotsEmpty);
            slots.putInt("occupied", slotsOccupied);
            tag.put("slots", slots);
            tag.putInt("slots_full", slotsFull);
            tag.putInt("slots_empty", slotsEmpty);
            tag.putInt("slots_occupied", slotsOccupied);
        })) {
            original.call(player, inventory, changedItem, slotsFull, slotsEmpty, slotsOccupied);
        }
    }
}
