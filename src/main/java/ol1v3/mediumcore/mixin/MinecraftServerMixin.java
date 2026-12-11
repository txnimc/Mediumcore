package ol1v3.mediumcore.mixin;

import ol1v3.mediumcore.MediumcoreServerProperties;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import ol1v3.mediumcore.MediumcoreHealth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.1 {
import net.minecraft.world.level.gamerules.GameRule;
import ol1v3.mediumcore.MediumcoreRule;
//?}

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    /** The worlds are loaded (integrated and dedicated servers): server.properties, old worlds' game rule. */
    @Inject(method = "loadLevel", at = @At("TAIL"))
    private void mediumcore$loaded(CallbackInfo ci) {
        MinecraftServer server = (MinecraftServer) (Object) this;
        // isDedicatedServer() first: the client never touches the DedicatedServer class
        Boolean property = server.isDedicatedServer()
            && ((DedicatedServer) server).getProperties() instanceof MediumcoreServerProperties properties ? properties.mediumcore$enabled() : null;
        MediumcoreHealth.onServerLoaded(server, property);
    }

    //? if >=26.1 {
    // 26.x game rules have no change callback of their own
    @Inject(method = "onGameRuleChanged", at = @At("TAIL"))
    private void mediumcore$ruleChanged(GameRule<?> rule, Object value, CallbackInfo ci) {
        MediumcoreRule.onAnyRuleChanged((MinecraftServer) (Object) this, rule, value);
    }
    //?}
}
