package ol1v3.mediumcore.mixin;

import ol1v3.mediumcore.MediumcoreServerProperties;
import java.util.Properties;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.server.dedicated.Settings;
import ol1v3.mediumcore.Mediumcore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reads mediumcore=true/false from server.properties; the default is the config's mediumcore_default_game_mode. */
@Mixin(DedicatedServerProperties.class)
public abstract class DedicatedServerPropertiesMixin extends Settings<DedicatedServerProperties> implements MediumcoreServerProperties {
    @Unique private boolean mediumcore$enabled;

    private DedicatedServerPropertiesMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void mediumcore$read(CallbackInfo ci) {
        boolean fallback = Mediumcore.CONFIG != null && Mediumcore.CONFIG.mediumcoreDefaultGameMode.get();
        this.mediumcore$enabled = this.get("mediumcore", fallback);
    }

    @Override
    public boolean mediumcore$enabled() {
        return mediumcore$enabled;
    }
}
