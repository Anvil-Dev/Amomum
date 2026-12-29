package dev.anvilcraft.resource.amomum.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {
    @WrapOperation(
        method = "award",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/advancements/AdvancementRewards;grant(Lnet/minecraft/server/level/ServerPlayer;)V"
        )
    )
    private void amomum$wrapAwardGrant(
        AdvancementRewards rewards,
        ServerPlayer player,
        Operation<Void> original,
        @Local(argsOnly = true) AdvancementHolder holder,
        @Local(argsOnly = true) String criterion
    ) {
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushAward(holder, criterion, player, false)) {
            original.call(rewards, player);
        }
    }

    @WrapOperation(
        method = "checkForAutomaticTriggers",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/advancements/AdvancementRewards;grant(Lnet/minecraft/server/level/ServerPlayer;)V"
        )
    )
    private void amomum$wrapAutomaticGrant(
        AdvancementRewards rewards,
        ServerPlayer player,
        Operation<Void> original,
        @Local AdvancementHolder holder
    ) {
        try (AdvancementMacroApi.Scope ignored = AdvancementContextScope.pushAward(holder, "", player, true)) {
            original.call(rewards, player);
        }
    }
}
