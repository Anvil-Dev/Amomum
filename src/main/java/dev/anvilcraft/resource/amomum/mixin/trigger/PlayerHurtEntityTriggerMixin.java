package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.PlayerHurtEntityTrigger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerHurtEntityTrigger.class)
public abstract class PlayerHurtEntityTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$capturePlayerHurtEntity(
        ServerPlayer player,
        Entity victim,
        DamageSource source,
        float originalDamage,
        float actualDamage,
        boolean blocked,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            boolean fullNbt = Amomum.config().includeFullEntityNbt;
            tag.put("entity", AdvancementNbtEncoder.encodeEntity(victim, fullNbt));
            CompoundTag damage = AdvancementNbtEncoder.encodeDamageSource(source, player.registryAccess(), fullNbt);
            damage.putFloat("original_damage", originalDamage);
            damage.putFloat("actual_damage", actualDamage);
            damage.putBoolean("blocked", blocked);
            tag.put("damage", damage);
            tag.putFloat("original_damage", originalDamage);
            tag.putFloat("actual_damage", actualDamage);
            tag.putBoolean("blocked", blocked);
        })) {
            original.call(player, victim, source, originalDamage, actualDamage, blocked);
        }
    }
}
