package ol1v3.mediumcore.mixin.client;

import net.minecraft.client.multiplayer.ClientPacketListener;
import ol1v3.mediumcore.client.MediumcoreClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every new world or server starts as not mediumcore until its server says otherwise (a server without the mod never does). */
@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Inject(method = "handleLogin", at = @At("HEAD"))
    private void mediumcore$reset(CallbackInfo ci) {
        MediumcoreClientState.active = false;
    }
}
