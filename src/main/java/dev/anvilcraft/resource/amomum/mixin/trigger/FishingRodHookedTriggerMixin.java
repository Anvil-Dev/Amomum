package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.FishingRodHookedTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Collection;

@Mixin(FishingRodHookedTrigger.class)
public abstract class FishingRodHookedTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureFishing(
        ServerPlayer player,
        ItemStack rod,
        FishingHook hook,
        Collection<ItemStack> items,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            Entity hookedEntity = hook.getHookedIn() != null ? hook.getHookedIn() : hook;
            tag.put("rod", AdvancementNbtEncoder.encodeItem(rod, player.registryAccess()));
            tag.put("entity", AdvancementNbtEncoder.encodeEntity(hookedEntity, Amomum.config().includeFullEntityNbt));
            tag.put("items", AdvancementNbtEncoder.encodeItems(items, player.registryAccess()));
        })) {
            original.call(player, rod, hook, items);
        }
    }
}
