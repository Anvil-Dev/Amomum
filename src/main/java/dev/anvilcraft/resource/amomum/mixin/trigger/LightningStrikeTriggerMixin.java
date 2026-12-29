package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.LightningStrikeTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(LightningStrikeTrigger.class)
public abstract class LightningStrikeTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureLightning(
        ServerPlayer player,
        LightningBolt lightning,
        List<Entity> entitiesAround,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            boolean fullNbt = Amomum.config().includeFullEntityNbt;
            tag.put("lightning", AdvancementNbtEncoder.encodeEntity(lightning, fullNbt));
            tag.put("bystanders", AdvancementNbtEncoder.encodeEntities(entitiesAround, fullNbt));
        })) {
            original.call(player, lightning, entitiesAround);
        }
    }
}
