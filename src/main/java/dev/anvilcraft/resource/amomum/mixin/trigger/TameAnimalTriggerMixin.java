package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.TameAnimalTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TameAnimalTrigger.class)
public abstract class TameAnimalTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureTamedAnimal(ServerPlayer player, Animal animal, Operation<Void> original) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(
            trigger,
            player,
            tag -> tag.put("entity", AdvancementNbtEncoder.encodeEntity(animal, Amomum.config().includeFullEntityNbt))
        )) {
            original.call(player, animal);
        }
    }
}
