package dev.anvilcraft.resource.amomum;

import com.mojang.logging.LogUtils;
import dev.anvilcraft.lib.v2.config.ConfigManager;
import net.neoforged.fml.common.Mod;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

@Mod(Amomum.MOD_ID)
public class Amomum {
    public static final String MOD_ID = "amomum";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static @Nullable AmomumConfig config;

    public Amomum() {
        config = ConfigManager.register(MOD_ID, AmomumConfig::new);
    }

    public static AmomumConfig config() {
        AmomumConfig current = config;
        if (current != null) {
            return current;
        }
        return new AmomumConfig();
    }
}
