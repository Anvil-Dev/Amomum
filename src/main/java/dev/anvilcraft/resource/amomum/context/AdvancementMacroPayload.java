package dev.anvilcraft.resource.amomum.context;

import dev.anvilcraft.resource.amomum.Amomum;
import net.minecraft.commands.functions.StringTemplate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.Set;

/**
 * 进度宏输入 NBT 载荷的合并与快照组装逻辑。
 *
 * <p>保留核心进度元信息不被触发器字段覆盖，校验顶层键符合原版宏变量名规范，并在最终写入
 * {@code raw} 完整副本（不含 {@code raw} 自身）以便函数一次性转存至 command storage。
 */
public final class AdvancementMacroPayload {
    public static final String KEY_ADVANCEMENT = "advancement";
    public static final String KEY_CRITERION = "criterion";
    public static final String KEY_TRIGGER = "trigger";
    public static final String KEY_SOURCE = "source";
    public static final String KEY_PLAYER_NAME = "player_name";
    public static final String KEY_PLAYER_UUID = "player_uuid";
    public static final String KEY_DIMENSION = "dimension";
    public static final String KEY_X = "x";
    public static final String KEY_Y = "y";
    public static final String KEY_Z = "z";
    public static final String KEY_BLOCK_X = "block_x";
    public static final String KEY_BLOCK_Y = "block_y";
    public static final String KEY_BLOCK_Z = "block_z";
    public static final String KEY_PLAYER = "player";
    public static final String KEY_RAW = "raw";

    private static final Set<String> RESERVED_KEYS = Set.of(
        KEY_ADVANCEMENT,
        KEY_CRITERION,
        KEY_TRIGGER,
        KEY_SOURCE,
        KEY_RAW
    );

    private AdvancementMacroPayload() {
    }

    /**
     * 将触发器写入的字段安全合并到根载荷中。
     *
     * <p>忽略保留元信息键与不符合原版宏变量名规则（仅字母、数字和下划线）的非法键。
     */
    public static void mergeTriggerFields(CompoundTag target, CompoundTag triggerFields) {
        for (String key : triggerFields.keySet()) {
            if (RESERVED_KEYS.contains(key)) {
                continue;
            }
            if (!isValidMacroKey(key)) {
                Amomum.LOGGER.debug("Skipping invalid advancement macro key '{}'", key);
                continue;
            }
            Tag value = triggerFields.get(key);
            if (value != null) {
                target.put(key, value.copy());
            }
        }
    }

    /**
     * 移除所有不符合原版宏变量名规则的顶层键，并在顶层生成不含自身的 {@code raw} 快照。
     */
    public static CompoundTag finalizePayload(CompoundTag root) {
        root.remove(KEY_RAW);
        CompoundTag sanitized = new CompoundTag();
        for (String key : root.keySet()) {
            if (!isValidMacroKey(key)) {
                Amomum.LOGGER.debug("Dropping invalid advancement macro key '{}' from contributor", key);
                continue;
            }
            Tag value = root.get(key);
            if (value != null) {
                sanitized.put(key, value.copy());
            }
        }
        CompoundTag snapshot = sanitized.copy();
        sanitized.put(KEY_RAW, snapshot);
        return sanitized;
    }

    /**
     * 判断键名是否满足原版 {@link StringTemplate#isValidVariableName(String)} 的非空变量名规则。
     */
    public static boolean isValidMacroKey(String key) {
        return !key.isEmpty() && StringTemplate.isValidVariableName(key);
    }
}
