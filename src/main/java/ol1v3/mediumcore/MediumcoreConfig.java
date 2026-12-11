package ol1v3.mediumcore;

import toni.lib.config.ConfigBase;

/**
 * config/mediumcore-common.toml. The names, comments and ranges are those of the original mod's Forge config, so
 * files written by earlier versions (and by Alex's Mediumcore) keep working.
 */
public final class MediumcoreConfig extends ConfigBase {
    public final ConfigBool mediumcoreDefaultGameMode = b(false, "mediumcore_default_game_mode",
        "Whether mediumcore is the game mode selected when creating a new world, and whether dedicated servers turn",
        "mediumcore on when server.properties does not say (mediumcore=true/false there).");
    public final ConfigBool mediumcoreHeartTexture = b(true, "mediumcore_heart_texture",
        "Whether hearts appear with a different texture in mediumcore.");
    public final ConfigFloat startingPlayerHealth = f(20.0f, 0.5f, 1000.0f, "starting_player_health",
        "The amount of max health each player starts with in mediumcore. Default is 20 HP, which is 10 hearts.");
    public final ConfigFloat minimumPlayerHealth = f(6.0f, 0.5f, 1000.0f, "minimum_player_health",
        "The lowest amount of max health a player can have in mediumcore. Health will not decrease beyond this threshold no matter how many deaths are taken. Default is 6 HP, which is 3 hearts.");
    public final ConfigFloat maxPlayerHealth = f(20.0f, 0.5f, 1000.0f, "max_player_health",
        "The amount of max health each player can possibly have in mediumcore. Default is 20 HP, which is 10 hearts.");
    public final ConfigFloat healthDecreasePerDeath = f(2.0f, 0.0f, 20.0f, "health_decrease_per_death",
        "The amount of max health lost with each death. Default is 2 HP, which is 1 heart.");
    public final ConfigFloat healthIncreasePerHeal = f(2.0f, 0.0f, 20.0f, "health_increase_per_heal",
        "The amount of max health regained when eating an item tagged mediumcore:restores_max_health. Default is 2 HP, which is 1 heart.");

    @Override
    public String getName() {
        return "common";
    }

    /** The lowest max health Mediumcore allows: the configured minimum, never above the maximum. */
    public double minimum() {
        return Math.min(minimumPlayerHealth.get(), maxPlayerHealth.get());
    }

    public double maximum() {
        return maxPlayerHealth.get();
    }
}
