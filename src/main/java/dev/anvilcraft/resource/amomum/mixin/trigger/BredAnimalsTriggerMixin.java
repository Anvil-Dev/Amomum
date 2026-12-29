package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.BredAnimalsTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BredAnimalsTrigger.class)
public abstract class BredAnimalsTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureBredAnimals(
        ServerPlayer player,
        Animal parent,
        Animal partner,
        @Nullable AgeableMob child,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            boolean fullNbt = Amomum.config().includeFullEntityNbt;
            tag.put("parent", AdvancementNbtEncoder.encodeEntity(parent, fullNbt));
            tag.put("partner", AdvancementNbtEncoder.encodeEntity(partner, fullNbt));
            if (child != null) {
                tag.put("child", AdvancementNbtEncoder.encodeEntity(child, fullNbt));
            }
        })) {
            original.call(player, parent, partner, child);
        }
    }
}
