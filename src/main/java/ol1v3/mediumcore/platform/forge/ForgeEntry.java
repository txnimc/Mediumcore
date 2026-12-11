package ol1v3.mediumcore.platform.forge;

// Forge 1.20.1 (ModDevGradle Legacy). Later versions are NeoForge only.
//? forge {
/*import ol1v3.mediumcore.Mediumcore;
import ol1v3.mediumcore.MediumcoreClient;
import ol1v3.mediumcore.platform.Platform;
import java.nio.file.Path;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(Mediumcore.MOD_ID)
public final class ForgeEntry implements Platform {
    public ForgeEntry() {
        Mediumcore.init(this);
        if (isClient()) MediumcoreClient.init();
    }

    @Override
    public double legacyPersistedHealthModifier(net.minecraft.server.level.ServerPlayer player) {
        // Alex's Mediumcore kept it in PlayerPersisted, which Forge carries over deaths
        net.minecraft.nbt.CompoundTag persisted = player.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
        return persisted.contains("MediumcoreHealthModifier") ? persisted.getDouble("MediumcoreHealthModifier") : Double.NaN;
    }

    @Override
    public String loader() {
        return "forge";
    }

    @Override
    public boolean isClient() {
        return FMLEnvironment.dist == Dist.CLIENT;
    }

    @Override
    public Path gameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
*///?}
