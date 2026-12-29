package dev.anvilcraft.resource.amomum.context;

import com.mojang.serialization.DynamicOps;
import dev.anvilcraft.resource.amomum.Amomum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

/**
 * 将 Minecraft 实体、物品、方块状态、坐标与伤害来源等对象编码为标准 NBT 结构。
 */
public final class AdvancementNbtEncoder {
    private static final String AIR_ID = "minecraft:air";

    private AdvancementNbtEncoder() {
    }

    public static CompoundTag encodeEntity(Entity entity, boolean includeFullNbt) {
        CompoundTag tag = new CompoundTag();
        Identifier typeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        tag.putString("type", typeId.toString());
        tag.putString("uuid", entity.getStringUUID());
        tag.putIntArray("uuid_int_array", UUIDUtil.uuidToIntArray(entity.getUUID()));
        tag.putString("name", entity.getScoreboardName());
        tag.putString("display_name", entity.getDisplayName().getString());
        tag.put("pos", encodeVec3(entity.position()));
        tag.put("block_pos", encodeBlockPos(entity.blockPosition()));
        tag.putString("dimension", entity.level().dimension().identifier().toString());
        if (entity instanceof ServerPlayer serverPlayer) {
            tag.putString("gamemode", serverPlayer.gameMode().getSerializedName());
        }
        if (includeFullNbt) {
            try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(Amomum.LOGGER)) {
                TagValueOutput output = TagValueOutput.createWithContext(reporter, entity.registryAccess());
                entity.saveWithoutId(output);
                tag.put("nbt", output.buildResult());
            }
        }
        return tag;
    }

    public static ListTag encodeEntities(Collection<? extends Entity> entities, boolean includeFullNbt) {
        ListTag list = new ListTag();
        for (Entity entity : entities) {
            list.add(encodeEntity(entity, includeFullNbt));
        }
        return list;
    }

    public static CompoundTag encodeItem(ItemInstance item, HolderLookup.Provider registries) {
        if (item instanceof ItemStack stack) {
            if (stack.isEmpty()) {
                return emptyItemTag();
            }
            DynamicOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
            return ItemStack.CODEC.encodeStart(ops, stack)
                .resultOrPartial(err -> Amomum.LOGGER.debug("Failed to encode ItemStack {}: {}", stack, err))
                .filter(CompoundTag.class::isInstance)
                .map(CompoundTag.class::cast)
                .orElseGet(() -> fallbackItemTag(item));
        }
        if (item instanceof ItemStackTemplate template) {
            DynamicOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
            return ItemStackTemplate.CODEC.encodeStart(ops, template)
                .resultOrPartial(err -> Amomum.LOGGER.debug("Failed to encode ItemStackTemplate {}: {}", template, err))
                .filter(CompoundTag.class::isInstance)
                .map(CompoundTag.class::cast)
                .orElseGet(() -> fallbackItemTag(item));
        }
        return fallbackItemTag(item);
    }

    public static ListTag encodeItems(Collection<ItemStack> items, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (ItemStack item : items) {
            list.add(encodeItem(item, registries));
        }
        return list;
    }

    public static CompoundTag encodeBlockState(BlockState state) {
        return NbtUtils.writeBlockState(state);
    }

    public static IntArrayTag encodeBlockPos(BlockPos pos) {
        return new IntArrayTag(new int[]{pos.getX(), pos.getY(), pos.getZ()});
    }

    public static ListTag encodeVec3(Vec3 vec) {
        ListTag list = new ListTag();
        list.add(DoubleTag.valueOf(vec.x));
        list.add(DoubleTag.valueOf(vec.y));
        list.add(DoubleTag.valueOf(vec.z));
        return list;
    }

    public static CompoundTag encodeDamageSource(
        DamageSource source,
        HolderLookup.Provider registries,
        boolean includeFullNbt
    ) {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", encodeHolderKey(source.typeHolder()));
        tag.putString("msg_id", source.getMsgId());
        tag.putBoolean("is_direct", source.isDirect());
        Entity causingEntity = source.getEntity();
        if (causingEntity != null) {
            tag.put("source_entity", encodeEntity(causingEntity, includeFullNbt));
        }
        Entity directEntity = source.getDirectEntity();
        if (directEntity != null) {
            tag.put("direct_entity", encodeEntity(directEntity, includeFullNbt));
        }
        ItemStack weapon = source.getWeaponItem();
        if (weapon != null && !weapon.isEmpty()) {
            tag.put("weapon", encodeItem(weapon, registries));
        }
        Vec3 sourcePos = source.getSourcePosition();
        if (sourcePos != null) {
            tag.put("source_position", encodeVec3(sourcePos));
        }
        return tag;
    }

    public static String encodeResourceKey(@Nullable ResourceKey<?> key) {
        if (key == null) {
            return "";
        }
        return key.identifier().toString();
    }

    public static String encodeHolderKey(@Nullable Holder<?> holder) {
        if (holder == null) {
            return "";
        }
        return holder.unwrapKey()
            .map(key -> key.identifier().toString())
            .orElse("");
    }

    private static CompoundTag emptyItemTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString(ItemInstance.FIELD_ID, AIR_ID);
        tag.putInt(ItemInstance.FIELD_COUNT, 0);
        return tag;
    }

    private static CompoundTag fallbackItemTag(ItemInstance item) {
        CompoundTag tag = new CompoundTag();
        String id = encodeHolderKey(item.typeHolder());
        tag.putString(ItemInstance.FIELD_ID, id.isEmpty() ? AIR_ID : id);
        tag.putInt(ItemInstance.FIELD_COUNT, item.count());
        return tag;
    }
}
