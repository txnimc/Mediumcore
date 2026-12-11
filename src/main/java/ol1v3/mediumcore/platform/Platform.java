package ol1v3.mediumcore.platform;

import java.nio.file.Path;

/**
 * What the mod needs from the mod loader: the seam between the shared code and platform/fabric, platform/neoforge
 * and platform/forge. Each loader's entry class implements it and passes itself to Mediumcore.init. Add a method here
 * (and to every entry) instead of calling a loader API from shared code.
 */
public interface Platform {
    /** "fabric", "neoforge" or "forge". */
    String loader();

    boolean isClient();

    Path gameDir();

    Path configDir();

    boolean isModLoaded(String modId);

    /**
     * Runs the game rule registration at the point the loader allows it. Fabric and Forge: now. NeoForge 26.x, where
     * game rules are registry entries: inside the RegisterEvent for game rules.
     */
    default void registerGameRules(Runnable registration) {
        registration.run();
    }

    /**
     * The max health change Alex's original Mediumcore (Forge 1.20.1) kept in the player's persistent data, or NaN when
     * there is none. Only Forge has that data.
     */
    default double legacyPersistedHealthModifier(net.minecraft.server.level.ServerPlayer player) {
        return Double.NaN;
    }

    static Platform get() {
        return Holder.current;
    }

    static void set(Platform platform) {
        Holder.current = platform;
    }

    final class Holder {
        private static volatile Platform current;

        private Holder() {
        }
    }
}
