package ol1v3.mediumcore;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ol1v3.mediumcore.network.SyncModePacket;
import ol1v3.mediumcore.platform.Platform;

/**
 * The mediumcore rules for players, all on the server:
 * <ul>
 * <li>Mediumcore's share of a player's max health is the configured starting health plus the change stored for them in
 * {@link MediumcoreData}, kept between the configured minimum and maximum. It is one permanent max health modifier
 * (amount = share - 20, the vanilla max health), so health given by other mods, effects or equipment adds on top and is
 * never counted, lost or capped by mediumcore.</li>
 * <li>Each death lowers the share, eating an item tagged {@code mediumcore:restores_max_health} raises it.</li>
 * <li>The modifier is put on again whenever it could be missing or out of date: on join, after every respawn (also the
 * one after leaving the End, which builds a new player object) and when the game rule changes. Turning the rule off
 * takes the modifier away; the stored change is kept for when it is turned on again.</li>
 * </ul>
 */
public final class MediumcoreHealth {
    /** Vanilla max health: the modifier is relative to it. */
    private static final double VANILLA_MAX_HEALTH = 20.0;

    public static final TagKey<Item> RESTORES_MAX_HEALTH =
        TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Mediumcore.MOD_ID, "restores_max_health"));

    // The modifier id every earlier version used: a player's existing modifier is replaced, never doubled.
    //? if >=1.21 {
    private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath(Mediumcore.MOD_ID, "mediumcorehealthmod");
    //?} else {
    /*private static final UUID MODIFIER_ID = legacyUuid("mediumcorehealthmod".hashCode());
    *///?}

    /**
     * Modifiers older versions may have left on a player:
     * the earlier 1.20.1 port's ids (made from the hash of their name; the "initial" one was never applied, but may be),
     * and Alex's original Mediumcore's two (Forge 1.20.1). From 1.21 on, worlds upgraded from 1.20 carry them as
     * {@code minecraft:<uuid>}, the id the game's data fixer gives a modifier it doesn't know.
     */
    private static final List<UUID> LEGACY_UUIDS = List.of(
        legacyUuid("mediumcorehealthmod".hashCode()),
        legacyUuid("mediumcoreinitialhealthmod".hashCode()),
        legacyUuid(111222333441249L),
        legacyUuid(2929292911123L));

    private MediumcoreHealth() {
    }

    private static UUID legacyUuid(long seed) {
        return Mth.createInsecureUUID(RandomSource.create(seed));
    }

    // ---- events (called from the mixins) ----

    /** The world is loaded: apply server.properties, carry over an old world's game rule (26.x). */
    public static void onServerLoaded(MinecraftServer server, Boolean serverProperty) {
        //? if >=26.1 {
        LegacyGameRule.carryOver(server);
        //?}
        if (Boolean.TRUE.equals(serverProperty) && !MediumcoreRule.isOn(server)) {
            Mediumcore.LOG.info("Turning on mediumcore: it is set to true in server.properties");
            MediumcoreRule.set(server.getGameRules(), true, server);
        }
    }

    public static void onJoin(ServerPlayer player) {
        MinecraftServer server = server(player);
        if (server == null)
            return;
        sync(player, MediumcoreRule.isOn(server));
        apply(player);
    }

    /**
     * After {@code PlayerList.respawn}. {@code died}: false when the player left the End (the game still makes a new
     * player object then); {@code oldHealth}: the health the player had before, kept in that case.
     */
    public static void onRespawn(ServerPlayer player, boolean died, float oldHealth) {
        MinecraftServer server = server(player);
        if (server == null)
            return;
        if (died && MediumcoreRule.isOn(server))
            change(player, -Mediumcore.CONFIG.healthDecreasePerDeath.get(), false);
        apply(player);
        player.setHealth(died ? player.getMaxHealth() : Math.min(oldHealth, player.getMaxHealth()));
    }

    /** A living entity finishes using an item (eating, drinking): before the item is used up. */
    public static void onFinishUsing(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty() || !stack.is(RESTORES_MAX_HEALTH) || !MediumcoreRule.isOn(server(player)))
            return;
        change(player, Mediumcore.CONFIG.healthIncreasePerHeal.get(), true);
    }

    /** The game rule changed (by /gamerule, the game rules screen, server.properties or this mod). */
    public static void onModeChanged(MinecraftServer server, boolean on) {
        if (server == null)
            return;
        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            sync(player, on);
            apply(player);
        }
    }

    // ---- the rules ----

    /**
     * Changes a player's max health by {@code amount} HP, within the configured limits, and returns by how much it
     * really changed. Nothing changes while mediumcore is off.
     */
    public static double change(ServerPlayer player, double amount, boolean applyNow) {
        MinecraftServer server = server(player);
        if (!MediumcoreRule.isOn(server))
            return 0;
        MediumcoreData data = MediumcoreData.get(server);
        double start = Mediumcore.CONFIG.startingPlayerHealth.get();
        double before = share(storedChange(player, data), start);
        double after = clamp(before + amount);
        data.setChange(player.getUUID(), after - start);
        if (applyNow) {
            apply(player);
            if (amount < 0 && player.getHealth() > player.getMaxHealth())
                player.setHealth(player.getMaxHealth());
        }
        return after - before;
    }

    /** Mediumcore's share of the player's max health right now, or NaN when mediumcore is off. */
    public static double share(ServerPlayer player) {
        MinecraftServer server = server(player);
        if (!MediumcoreRule.isOn(server))
            return Double.NaN;
        return share(storedChange(player, MediumcoreData.get(server)), Mediumcore.CONFIG.startingPlayerHealth.get());
    }

    private static double share(double change, double start) {
        return clamp(start + change);
    }

    /** Puts the max health modifier on the player as the rules say (or takes it away when mediumcore is off). */
    public static void apply(ServerPlayer player) {
        MinecraftServer server = server(player);
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (server == null || maxHealth == null)
            return;

        removeModifiers(maxHealth);
        if (MediumcoreRule.isOn(server)) {
            double share = share(storedChange(player, MediumcoreData.get(server)), Mediumcore.CONFIG.startingPlayerHealth.get());
            double amount = share - VANILLA_MAX_HEALTH;
            if (amount != 0)
                maxHealth.addPermanentModifier(modifier(amount));
        }
        if (player.getHealth() > player.getMaxHealth())
            player.setHealth(player.getMaxHealth());
    }

    /**
     * The player's stored change; a player the world has no entry for gets one: 0, or what Alex's Mediumcore stored
     * on Forge.
     */
    private static double storedChange(ServerPlayer player, MediumcoreData data) {
        double change = data.change(player.getUUID());
        if (Double.isNaN(change)) {
            double legacy = Platform.get().legacyPersistedHealthModifier(player);
            change = Double.isNaN(legacy) ? 0 : legacy;
            if (!Double.isNaN(legacy))
                Mediumcore.LOG.info("Carried over {}'s max health change of {} from Alex's Mediumcore", player.getName().getString(), legacy);
            data.setChange(player.getUUID(), change);
        }
        return change;
    }

    private static void removeModifiers(AttributeInstance maxHealth) {
        //? if >=1.21 {
        maxHealth.removeModifier(MODIFIER_ID);
        for (UUID legacy : LEGACY_UUIDS)
            maxHealth.removeModifier(Identifier.withDefaultNamespace(legacy.toString()));
        //?} else {
        /*maxHealth.removeModifier(MODIFIER_ID);
        for (UUID legacy : LEGACY_UUIDS)
            maxHealth.removeModifier(legacy);
        *///?}
    }

    private static AttributeModifier modifier(double amount) {
        //? if >=1.21 {
        return new AttributeModifier(MODIFIER_ID, amount, AttributeModifier.Operation.ADD_VALUE);
        //?} else {
        /*return new AttributeModifier(MODIFIER_ID, "mediumcorehealthmod", amount, AttributeModifier.Operation.ADDITION);
        *///?}
    }

    private static void sync(ServerPlayer player, boolean on) {
        SyncModePacket packet = new SyncModePacket(on);
        if (packet.canSend(player))
            packet.send(player);
    }

    static MinecraftServer server(ServerPlayer player) {
        return player.level().getServer();
    }

    private static double clamp(double health) {
        return Math.max(Mediumcore.CONFIG.minimum(), Math.min(Mediumcore.CONFIG.maximum(), health));
    }
}
