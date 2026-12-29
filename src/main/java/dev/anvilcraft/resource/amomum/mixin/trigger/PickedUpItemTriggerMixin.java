package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.PickedUpItemTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PickedUpItemTrigger.class)
public abstract class PickedUpItemTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$capturePickedUp(
        ServerPlayer player,
        ItemStack itemStack,
        @Nullable Entity entity,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("item", AdvancementNbtEncoder.encodeItem(itemStack, player.registryAccess()));
            if (entity != null) {
                tag.put("entity", AdvancementNbtEncoder.encodeEntity(entity, Amomum.config().includeFullEntityNbt));
            }
        })) {
            original.call(player, itemStack, entity);
        }
    }
}
