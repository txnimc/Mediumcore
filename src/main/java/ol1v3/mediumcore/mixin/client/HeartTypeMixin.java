package ol1v3.mediumcore.mixin.client;

//? if >=1.20.2 {
import net.minecraft.resources.Identifier;
import ol1v3.mediumcore.Mediumcore;
import ol1v3.mediumcore.client.MediumcoreClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mediumcore's hearts in place of the normal red ones (not poisoned, withered, frozen, absorption or hardcore ones). */
//? if >=26.4 {
@Mixin(targets = "net.minecraft.client.gui.Hud$HeartType")
//?} else {
/*@Mixin(targets = "net.minecraft.client.gui.Gui$HeartType")
*///?}
public class HeartTypeMixin {
    @Unique private static final Identifier MEDIUMCORE_FULL = Identifier.fromNamespaceAndPath(Mediumcore.MOD_ID, "hud/heart/full");
    @Unique private static final Identifier MEDIUMCORE_FULL_BLINKING = Identifier.fromNamespaceAndPath(Mediumcore.MOD_ID, "hud/heart/full_blinking");
    @Unique private static final Identifier MEDIUMCORE_HALF = Identifier.fromNamespaceAndPath(Mediumcore.MOD_ID, "hud/heart/half");
    @Unique private static final Identifier MEDIUMCORE_HALF_BLINKING = Identifier.fromNamespaceAndPath(Mediumcore.MOD_ID, "hud/heart/half_blinking");

    @Inject(method = "getSprite", at = @At("HEAD"), cancellable = true)
    private void mediumcore$sprite(boolean hardcore, boolean half, boolean blinking, CallbackInfoReturnable<Identifier> cir) {
        if (hardcore || !MediumcoreClientState.active || !Mediumcore.CONFIG.mediumcoreHeartTexture.get())
            return;
        // by name: the enum is not public on every version
        if (!"NORMAL".equals(((Enum<?>) (Object) this).name()))
            return;
        if (half)
            cir.setReturnValue(blinking ? MEDIUMCORE_HALF_BLINKING : MEDIUMCORE_HALF);
        else
            cir.setReturnValue(blinking ? MEDIUMCORE_FULL_BLINKING : MEDIUMCORE_FULL);
    }
}
//?}
