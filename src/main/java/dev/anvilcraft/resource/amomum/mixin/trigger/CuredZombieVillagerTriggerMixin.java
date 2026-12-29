package dev.anvilcraft.resource.amomum.mixin.trigger;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementNbtEncoder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.CuredZombieVillagerTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CuredZombieVillagerTrigger.class)
public abstract class CuredZombieVillagerTriggerMixin {
    @WrapMethod(method = "trigger")
    private void amomum$captureCured(
        ServerPlayer player,
        Zombie zombie,
        Villager villager,
        Operation<Void> original
    ) {
        CriterionTrigger<?> trigger = (CriterionTrigger<?>) (Object) this;
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushTrigger(trigger, player, tag -> {
            boolean fullNbt = Amomum.config().includeFullEntityNbt;
            tag.put("zombie", AdvancementNbtEncoder.encodeEntity(zombie, fullNbt));
            tag.put("villager", AdvancementNbtEncoder.encodeEntity(villager, fullNbt));
        })) {
            original.call(player, zombie, villager);
        }
    }
}
