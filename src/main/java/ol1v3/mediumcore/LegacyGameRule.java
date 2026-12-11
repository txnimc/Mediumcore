package ol1v3.mediumcore;

//? if >=26.1 {
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

/**
 * 26.x: a world made before 26.1 keeps the old {@code mediumcoreMode} entry in its saved game rules
 * ({@code data/minecraft/game_rules.dat} once the game has upgraded it), which the new game rule registry cannot read
 * and drops. Once per world, before anything is saved, its value is copied into {@code mediumcore:mediumcore_mode}.
 */
final class LegacyGameRule {
    private LegacyGameRule() {
    }

    static void carryOver(MinecraftServer server) {
        MediumcoreData data = MediumcoreData.get(server);
        if (data.legacyRuleChecked())
            return;
        data.setLegacyRuleChecked();

        Path file = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve("minecraft").resolve("game_rules.dat");
        if (!Files.isRegularFile(file))
            return;
        try {
            CompoundTag rules = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("data");
            Tag legacy = rules.get(MediumcoreRule.LEGACY_NAME);
            if (legacy != null && "true".equals(legacy.asString().orElse(""))) {
                Mediumcore.LOG.info("This world had mediumcore on (game rule {}): it is now {}", MediumcoreRule.LEGACY_NAME, MediumcoreRule.ID);
                MediumcoreRule.set(server.getGameRules(), true, server);
            }
        } catch (Exception e) {
            Mediumcore.LOG.error("Could not read the old game rules in {}", file, e);
        }
    }
}
//?}
