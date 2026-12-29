package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.RecipeCraftedTrigger;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(RecipeCraftedTrigger.class)
public abstract class RecipeCraftedTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureRecipeCrafted(
        ServerPlayer player,
        ResourceKey<Recipe<?>> id,
        List<ItemStack> usedIngredients,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.putString("recipe", AdvancementNbtEncoder.encodeResourceKey(id));
            tag.put("ingredients", AdvancementNbtEncoder.encodeItems(usedIngredients, player.registryAccess()));
        })) {
            original.call(player, id, usedIngredients);
        }
    }
}
