package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.KilledByArrowTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Mixin(KilledByArrowTrigger.class)
public abstract class KilledByArrowTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureArrowKills(
        ServerPlayer player,
        Collection<Entity> victims,
        @Nullable ItemStack firedByWeapon,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            tag.put("victims", AdvancementNbtEncoder.encodeEntities(victims, Amomum.config().includeFullEntityNbt));
            Set<EntityType<?>> types = new HashSet<>();
            for (Entity victim : victims) {
                types.add(victim.getType());
            }
            tag.putInt("unique_entity_types", types.size());
            if (firedByWeapon != null) {
                tag.put("fired_from_weapon", AdvancementNbtEncoder.encodeItem(firedByWeapon, player.registryAccess()));
            }
        })) {
            original.call(player, victims, firedByWeapon);
        }
    }
}
