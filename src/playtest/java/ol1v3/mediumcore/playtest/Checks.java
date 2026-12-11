package ol1v3.mediumcore.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import ol1v3.comparator.api.CheckSet;
import ol1v3.mediumcore.MediumcoreHealth;
import ol1v3.mediumcore.MediumcoreRule;
import ol1v3.mediumcore.client.MediumcoreClientState;

/** Mediumcore's playtest checks (dev runs only, never in the release jar). */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        // java max_health 18: the player's max health, on the server and as the client sees it
        ol1v3.comparator.api.Checks.registerWithArgument("max_health", arg -> {
            double expected = Double.parseDouble(arg.trim());
            ServerPlayer player = serverPlayer();
            double server = player == null ? -1 : player.getMaxHealth();
            double client = Minecraft.getInstance().player == null ? -1 : Minecraft.getInstance().player.getMaxHealth();
            return ol1v3.comparator.api.Checks.result(server == expected && client == expected,
                "expected " + expected + ", server " + server + ", client " + client);
        });
        // java health 18: current health on the server
        ol1v3.comparator.api.Checks.registerWithArgument("health", arg -> {
            double expected = Double.parseDouble(arg.trim());
            ServerPlayer player = serverPlayer();
            double health = player == null ? -1 : player.getHealth();
            return ol1v3.comparator.api.Checks.result(health == expected, "expected " + expected + ", health " + health);
        });
        // java mode true: the game rule on the server and the client's synced flag
        ol1v3.comparator.api.Checks.registerWithArgument("mode", arg -> {
            boolean expected = Boolean.parseBoolean(arg.trim());
            boolean server = MediumcoreRule.isOn(server());
            return ol1v3.comparator.api.Checks.result(server == expected && MediumcoreClientState.active == expected,
                "expected " + expected + ", rule " + server + ", client " + MediumcoreClientState.active);
        });
        // java share 18: mediumcore's own part of max health
        ol1v3.comparator.api.Checks.registerWithArgument("share", arg -> {
            double expected = Double.parseDouble(arg.trim());
            ServerPlayer player = serverPlayer();
            double share = player == null ? -1 : MediumcoreHealth.share(player);
            return ol1v3.comparator.api.Checks.result(share == expected, "expected " + expected + ", share " + share);
        });
    }

    private static MinecraftServer server() {
        return Minecraft.getInstance().getSingleplayerServer();
    }

    private static ServerPlayer serverPlayer() {
        MinecraftServer server = server();
        return server == null || server.getPlayerList().getPlayers().isEmpty() ? null : server.getPlayerList().getPlayers().get(0);
    }
}
