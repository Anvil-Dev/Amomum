package dev.anvilcraft.resource.amomum.api;

/**
 * 进度完成时的触发来源。
 */
public enum AdvancementTriggerSource {
    TRIGGER("trigger"),
    COMMAND("command"),
    AUTOMATIC("automatic");

    private final String serializedName;

    AdvancementTriggerSource(String serializedName) {
        this.serializedName = serializedName;
    }

    /**
     * 返回写入上下文 NBT {@code source} 字段的稳定字符串标识。
     */
    public String serializedName() {
        return this.serializedName;
    }
}
