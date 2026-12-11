package ol1v3.mediumcore.mixin.client;

import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import ol1v3.mediumcore.Mediumcore;
import ol1v3.mediumcore.MediumcoreRule;
import ol1v3.mediumcore.client.MediumcoreClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.1 {
import net.minecraft.world.level.gamerules.GameRules;
//?} else {
/*import net.minecraft.world.level.GameRules;
*///?}

/**
 * Picking Mediumcore as the game mode turns the game rule on in the new world's game rules (picking another mode
 * after it turns it off again), so the world is made with it: nothing else about the world changes.
 */
@Mixin(WorldCreationUiState.class)
public abstract class WorldCreationUiStateMixin {
    @Shadow private WorldCreationUiState.SelectedGameMode gameMode;

    @Shadow public abstract GameRules getGameRules();

    /** A new world starts on Mediumcore when the config says so (not "Re-Create", not a preset with another mode). */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void mediumcore$defaultMode(CallbackInfo ci) {
        if (MediumcoreClientState.recreating || MediumcoreClientState.mediumcoreMode == null)
            return;
        if (Mediumcore.CONFIG.mediumcoreDefaultGameMode.get() && this.gameMode == WorldCreationUiState.SelectedGameMode.SURVIVAL) {
            this.gameMode = MediumcoreClientState.mediumcoreMode;
            MediumcoreRule.set(this.getGameRules(), true, null);
        }
    }

    @Inject(method = "setGameMode", at = @At("HEAD"))
    private void mediumcore$setGameMode(WorldCreationUiState.SelectedGameMode mode, CallbackInfo ci) {
        if (MediumcoreClientState.isMediumcore(mode))
            MediumcoreRule.set(this.getGameRules(), true, null);
        else if (MediumcoreClientState.isMediumcore(this.gameMode) && !MediumcoreClientState.recreating)
            MediumcoreRule.set(this.getGameRules(), false, null);
    }
}
