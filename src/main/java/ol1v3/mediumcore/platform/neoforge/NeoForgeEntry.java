package ol1v3.mediumcore.platform.neoforge;

//? neoforge {
/*import ol1v3.mediumcore.Mediumcore;
import ol1v3.mediumcore.platform.Platform;
import java.nio.file.Path;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

@Mod(Mediumcore.MOD_ID)
public final class NeoForgeEntry implements Platform {
    private final Dist dist;
    private final IEventBus modBus;

    public NeoForgeEntry(IEventBus modBus, Dist dist) {
        this.dist = dist;
        this.modBus = modBus;
        Mediumcore.init(this);
    }

    // Only called on 26.x (game rules became a registry there): run inside the RegisterEvent for game rules.
    @Override
    public void registerGameRules(Runnable registration) {
        modBus.addListener(net.neoforged.neoforge.registries.RegisterEvent.class, event -> {
            if (event.getRegistryKey().toString().endsWith("minecraft:game_rule]"))
                registration.run();
        });
    }

    @Override
    public String loader() {
        return "neoforge";
    }

    @Override
    public boolean isClient() {
        return dist.isClient();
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
