package ol1v3.mediumcore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
//? if >=26.1 {
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedDataType;
//?} else if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}

/**
 * How much each player's max health has changed in mediumcore, kept with the world (not on the player, so it survives
 * death and is the same on every loader).
 * <p>
 * The format is the one every earlier version of the mod wrote: {@code players -> <uuid> -> MediumcoreHealthModifier}.
 * Before 26.1 it is {@code data/mediumcore.dat}. From 26.1 saved data has namespaced ids and the file is
 * {@code data/mediumcore/players.dat}; an older world's {@code data/mediumcore.dat} is read into it once (when the
 * new file does not exist yet) and left where it is.
 */
public final class MediumcoreData extends SavedData {
    private static final String LEGACY_FILE = "mediumcore.dat";
    private static final String HEALTH_KEY = "MediumcoreHealthModifier";

    /** Max health change per player in HP, on top of the configured starting health. */
    private final Map<UUID, Double> changes = new HashMap<>();
    /** 26.x: whether the old {@code mediumcoreMode} game rule of an upgraded world was looked at. */
    private boolean legacyRuleChecked;

    //? if >=26.1 {
    private static final SavedDataType<MediumcoreData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath(Mediumcore.MOD_ID, "players"), MediumcoreData::new,
        CompoundTag.CODEC.xmap(MediumcoreData::fromTag, data -> data.toTag(new CompoundTag())),
        // a type is required; command storage's fixes never touch this file's keys
        net.minecraft.util.datafix.DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    //?} else if >=1.21 {
    /*private static final SavedData.Factory<MediumcoreData> TYPE = new SavedData.Factory<>(
        MediumcoreData::new, (tag, registries) -> fromTag(tag), null);
    *///?}

    public MediumcoreData() {
    }

    public static MediumcoreData get(MinecraftServer server) {
        //? if >=26.1 {
        var storage = server.getDataStorage();
        MediumcoreData data = storage.get(TYPE);
        if (data == null) {
            data = new MediumcoreData();
            data.importLegacyFile(server);
            storage.set(TYPE, data);
        }
        return data;
        //?} else if >=1.21 {
        /*return server.overworld().getDataStorage().computeIfAbsent(TYPE, Mediumcore.MOD_ID);
        *///?} else {
        /*return server.overworld().getDataStorage().computeIfAbsent(MediumcoreData::fromTag, MediumcoreData::new, Mediumcore.MOD_ID);
        *///?}
    }

    /** The player's max health change, or NaN when the world has no entry for them yet. */
    public double change(UUID player) {
        Double value = changes.get(player);
        return value == null ? Double.NaN : value;
    }

    public void setChange(UUID player, double change) {
        Double old = changes.put(player, change);
        if (old == null || old != change)
            setDirty();
    }

    public boolean legacyRuleChecked() {
        return legacyRuleChecked;
    }

    public void setLegacyRuleChecked() {
        legacyRuleChecked = true;
        setDirty();
    }

    //? if <1.21 {
    /*@Override
    public CompoundTag save(CompoundTag tag) {
        return toTag(tag);
    }
    *///?} else if <26.1 {
    /*@Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return toTag(tag);
    }
    *///?}

    private CompoundTag toTag(CompoundTag tag) {
        CompoundTag players = new CompoundTag();
        changes.forEach((uuid, change) -> {
            CompoundTag player = new CompoundTag();
            player.putDouble(HEALTH_KEY, change);
            players.put(uuid.toString(), player);
        });
        tag.put("players", players);
        if (legacyRuleChecked)
            tag.putBoolean("legacy_rule_checked", true);
        return tag;
    }

    private static MediumcoreData fromTag(CompoundTag tag) {
        MediumcoreData data = new MediumcoreData();
        data.read(tag);
        return data;
    }

    private void read(CompoundTag tag) {
        //? if >=26.1 {
        CompoundTag players = tag.getCompoundOrEmpty("players");
        for (String key : players.keySet()) {
            UUID uuid = parseUuid(key);
            if (uuid != null)
                changes.put(uuid, players.getCompoundOrEmpty(key).getDoubleOr(HEALTH_KEY, 0));
        }
        legacyRuleChecked = tag.getBooleanOr("legacy_rule_checked", false);
        //?} else {
        /*CompoundTag players = tag.getCompound("players");
        for (String key : players.getAllKeys()) {
            UUID uuid = parseUuid(key);
            if (uuid != null)
                changes.put(uuid, players.getCompound(key).getDouble(HEALTH_KEY));
        }
        legacyRuleChecked = tag.getBoolean("legacy_rule_checked");
        *///?}
    }

    private static UUID parseUuid(String key) {
        try {
            return UUID.fromString(key);
        } catch (IllegalArgumentException e) {
            Mediumcore.LOG.warn("Skipping a player entry with a broken id in the mediumcore data: {}", key);
            return null;
        }
    }

    //? if >=26.1 {
    /** An older world: data/mediumcore.dat, written before saved data had namespaces. */
    private void importLegacyFile(MinecraftServer server) {
        Path file = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve(LEGACY_FILE);
        if (!Files.isRegularFile(file))
            return;
        try {
            CompoundTag root = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
            read(root.getCompoundOrEmpty("data"));
            setDirty();
            Mediumcore.LOG.info("Read the mediumcore data of {} player(s) from data/{} (left in place) into data/mediumcore/players.dat", changes.size(), LEGACY_FILE);
        } catch (Exception e) {
            Mediumcore.LOG.error("Could not read the old mediumcore data in {}", file, e);
        }
    }
    //?}
}
