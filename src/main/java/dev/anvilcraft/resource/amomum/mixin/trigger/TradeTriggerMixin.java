package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.TradeTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TradeTrigger.class)
public abstract class TradeTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureTrade(
        ServerPlayer player,
        AbstractVillager villager,
        ItemStack itemStack,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("villager", AdvancementNbtEncoder.encodeEntity(villager, Amomum.config().includeFullEntityNbt));
            tag.put("item", AdvancementNbtEncoder.encodeItem(itemStack, player.registryAccess()));
        })) {
            original.call(player, villager, itemStack);
        }
    }
}
