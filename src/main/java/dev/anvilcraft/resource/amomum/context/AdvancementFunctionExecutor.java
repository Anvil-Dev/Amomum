package dev.anvilcraft.resource.amomum.context;

import dev.anvilcraft.resource.amomum.Amomum;
import dev.anvilcraft.resource.amomum.AmomumConfig;
import dev.anvilcraft.resource.amomum.api.AdvancementContextContributor;
import dev.anvilcraft.resource.amomum.api.AdvancementContextSnapshot;
import dev.anvilcraft.resource.amomum.api.AdvancementMacroApi;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Criterion;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.execution.ExecutionContext;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 构建进度上下文 NBT 载荷，并将其作为宏参数执行进度奖励函数。
 */
public final class AdvancementFunctionExecutor {
    private AdvancementFunctionExecutor() {
    }

    public static void executeWithContext(
        ServerPlayer player,
        CommandFunction<CommandSourceStack> function,
        AdvancementContextScope.AwardFrame awardFrame
    ) {
        AmomumConfig config = Amomum.config();
        CompoundTag macroArgs = buildContext(player, awardFrame, config.includeFullEntityNbt);
        if (config.debugLogContext) {
            Amomum.LOGGER.info(
                "Executing advancement function {} for {} (advancement={}, criterion={}) with context {}",
                function.id(),
                player.getScoreboardName(),
                awardFrame.advancement().id(),
                awardFrame.criterion(),
                macroArgs
            );
        }

        MinecraftServer server = player.level().getServer();
        ServerFunctionManager functionManager = server.getFunctions();
        CommandSourceStack source = player.createCommandSourceStack()
            .withSuppressedOutput()
            .withPermission(LevelBasedPermissionSet.GAMEMASTER);

        ProfilerFiller profiler = Profiler.get();
        profiler.push(() -> "function " + function.id());
        try {
            InstantiatedFunction<CommandSourceStack> instantiated = function.instantiate(macroArgs, functionManager.getDispatcher());
            Commands.executeCommandInContext(
                source,
                context -> ExecutionContext.queueInitialFunctionCall(context, instantiated, source, CommandResultCallback.EMPTY)
            );
        } catch (FunctionInstantiationException exception) {
            if (config.logMacroInstantiationErrors) {
                Amomum.LOGGER.warn(
                    "Failed to instantiate advancement reward macro function {} for advancement {} (criterion='{}', trigger='{}'): {}",
                    function.id(),
                    awardFrame.advancement().id(),
                    awardFrame.criterion(),
                    macroArgs.getStringOr(AdvancementMacroPayload.KEY_TRIGGER, ""),
                    exception.messageComponent().getString()
                );
            }
        } catch (Exception exception) {
            Amomum.LOGGER.warn(
                "Failed to execute advancement reward function {} for advancement {}",
                function.id(),
                awardFrame.advancement().id(),
                exception
            );
        } finally {
            profiler.pop();
        }
    }

    public static CompoundTag buildContext(
        ServerPlayer player,
        AdvancementContextScope.AwardFrame awardFrame,
        boolean includeFullEntityNbt
    ) {
        AdvancementHolder holder = awardFrame.advancement();
        String criterionName = awardFrame.criterion();
        Identifier triggerId = resolveTriggerId(holder, criterionName, awardFrame.triggerFrame());

        CompoundTag root = new CompoundTag();
        root.putString(AdvancementMacroPayload.KEY_ADVANCEMENT, holder.id().toString());
        root.putString(AdvancementMacroPayload.KEY_CRITERION, criterionName);
        root.putString(AdvancementMacroPayload.KEY_TRIGGER, triggerId != null ? triggerId.toString() : "");
        root.putString(AdvancementMacroPayload.KEY_SOURCE, awardFrame.source().serializedName());

        Vec3 position = player.position();
        BlockPos blockPos = player.blockPosition();
        root.putString(AdvancementMacroPayload.KEY_PLAYER_NAME, player.getScoreboardName());
        root.putString(AdvancementMacroPayload.KEY_PLAYER_UUID, player.getStringUUID());
        root.putString(AdvancementMacroPayload.KEY_DIMENSION, player.level().dimension().identifier().toString());
        root.putDouble(AdvancementMacroPayload.KEY_X, position.x);
        root.putDouble(AdvancementMacroPayload.KEY_Y, position.y);
        root.putDouble(AdvancementMacroPayload.KEY_Z, position.z);
        root.putInt(AdvancementMacroPayload.KEY_BLOCK_X, blockPos.getX());
        root.putInt(AdvancementMacroPayload.KEY_BLOCK_Y, blockPos.getY());
        root.putInt(AdvancementMacroPayload.KEY_BLOCK_Z, blockPos.getZ());
        root.put(AdvancementMacroPayload.KEY_PLAYER, AdvancementNbtEncoder.encodeEntity(player, includeFullEntityNbt));

        AdvancementContextScope.TriggerFrame triggerFrame = awardFrame.triggerFrame();
        if (triggerFrame != null) {
            CompoundTag triggerFields = new CompoundTag();
            triggerFrame.writer().accept(triggerFields);
            AdvancementMacroPayload.mergeTriggerFields(root, triggerFields);
        }

        AdvancementContextSnapshot snapshot = new AdvancementContextSnapshot(
            holder,
            criterionName,
            triggerId,
            awardFrame.source(),
            player,
            root
        );
        for (AdvancementContextContributor contributor : AdvancementMacroApi.contributors()) {
            try {
                contributor.contribute(snapshot);
            } catch (Exception exception) {
                Amomum.LOGGER.error(
                    "AdvancementContextContributor {} failed for advancement {}",
                    contributor.getClass().getName(),
                    holder.id(),
                    exception
                );
            }
        }

        return AdvancementMacroPayload.finalizePayload(root);
    }

    private static @Nullable Identifier resolveTriggerId(
        AdvancementHolder holder,
        String criterionName,
        AdvancementContextScope.@Nullable TriggerFrame triggerFrame
    ) {
        if (triggerFrame != null) {
            return BuiltInRegistries.TRIGGER_TYPES.getKey(triggerFrame.trigger());
        }
        Criterion<?> criterion = holder.value().criteria().get(criterionName);
        if (criterion != null) {
            return BuiltInRegistries.TRIGGER_TYPES.getKey(criterion.trigger());
        }
        return null;
    }
}
