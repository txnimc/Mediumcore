package ol1v3.mediumcore.mixin;

import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import ol1v3.mediumcore.MediumcoreHealth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? if >=1.20.2 {
import net.minecraft.server.network.CommonListenerCookie;
//?}
//? if >=1.21 {
import net.minecraft.world.entity.Entity;
//?}

/** Join and respawn: where the max health modifier is put on (again) and the client is told the mode. */
@Mixin(PlayerList.class)
public class PlayerListMixin {
    //? if >=1.20.2 {
    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void mediumcore$join(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
        MediumcoreHealth.onJoin(player);
    }
    //?} else {
    /*@Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void mediumcore$join(Connection connection, ServerPlayer player, CallbackInfo ci) {
        MediumcoreHealth.onJoin(player);
    }
    *///?}

    // keepAllPlayerData is true only when the player leaves the End: then they did not die.
    //? if >=1.21 {
    @Inject(method = "respawn", at = @At("RETURN"))
    private void mediumcore$respawn(ServerPlayer oldPlayer, boolean keepAllPlayerData, Entity.RemovalReason reason, CallbackInfoReturnable<ServerPlayer> cir) {
        MediumcoreHealth.onRespawn(cir.getReturnValue(), !keepAllPlayerData, oldPlayer.getHealth());
    }
    //?} else {
    /*@Inject(method = "respawn", at = @At("RETURN"))
    private void mediumcore$respawn(ServerPlayer oldPlayer, boolean keepAllPlayerData, CallbackInfoReturnable<ServerPlayer> cir) {
        MediumcoreHealth.onRespawn(cir.getReturnValue(), !keepAllPlayerData, oldPlayer.getHealth());
    }
    *///?}
}
