package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.PlayerInteractTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerInteractTrigger.class)
public abstract class PlayerInteractTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureEntityInteract(
        ServerPlayer player,
        ItemStack itemStack,
        Entity interactedWith,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("item", AdvancementNbtEncoder.encodeItem(itemStack, player.registryAccess()));
            tag.put("entity", AdvancementNbtEncoder.encodeEntity(interactedWith, Amomum.config().includeFullEntityNbt));
        })) {
            original.call(player, itemStack, interactedWith);
        }
    }
}
