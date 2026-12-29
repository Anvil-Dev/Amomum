package dev.anvilcraft.resource.amomum.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.context.AdvancementContextScope;
import dev.anvilcraft.resource.amomum.context.AdvancementFunctionExecutor;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(AdvancementRewards.class)
public abstract class AdvancementRewardsMixin {
    @WrapOperation(
        method = "grant",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V"
        )
    )
    private void amomum$executeFunctionWithContext(
        Optional<CommandFunction<CommandSourceStack>> optionalFunction,
        Consumer<CommandFunction<CommandSourceStack>> originalConsumer,
        Operation<Void> original,
        @Local(argsOnly = true) ServerPlayer player
    ) {
        if (!Amomum.config().enabled) {
            original.call(optionalFunction, originalConsumer);
            return;
        }
        AdvancementContextScope.AwardFrame awardFrame = AdvancementContextScope.currentAward(player);
        if (awardFrame == null) {
            original.call(optionalFunction, originalConsumer);
            return;
        }
        optionalFunction.ifPresent(function -> AdvancementFunctionExecutor.executeWithContext(player, function, awardFrame));
    }
}
