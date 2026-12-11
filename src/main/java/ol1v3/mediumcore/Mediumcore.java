package ol1v3.mediumcore;

import ol1v3.mediumcore.network.SyncModePacket;
import ol1v3.mediumcore.platform.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import toni.lib.config.ConfigBase;
import toni.lib.config.ConfigType;

/**
 * Common entry point. Every loader's entry class (platform/<loader>) calls {@link #init} first, on the client and on
 * a dedicated server. Keep loader-specific code out of here: ask {@link Platform#get()} for what differs.
 */
public final class Mediumcore {
    public static final String MOD_ID = "mediumcore";
    public static final String NAME = "Mediumcore Gamemode";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    public static MediumcoreConfig CONFIG;

    private Mediumcore() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        CONFIG = ConfigBase.register(MOD_ID, ConfigType.COMMON, MediumcoreConfig::new);
        MediumcoreRule.register();
        new SyncModePacket(false).registerType();
        LOG.info("{} loaded on {}", NAME, platform.loader());
    }
}
