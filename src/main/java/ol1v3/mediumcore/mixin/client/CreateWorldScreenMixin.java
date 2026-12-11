package ol1v3.mediumcore.mixin.client;

import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import ol1v3.mediumcore.MediumcoreRule;
import ol1v3.mediumcore.client.MediumcoreClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "Re-Create" of a mediumcore world: the copied world shows Mediumcore as its game mode. */
@Mixin(CreateWorldScreen.class)
public class CreateWorldScreenMixin {
    @Inject(method = "createFromExisting", at = @At("HEAD"))
    private static void mediumcore$recreateStart(CallbackInfoReturnable<CreateWorldScreen> cir) {
        MediumcoreClientState.recreating = true;
    }

    @Inject(method = "createFromExisting", at = @At("RETURN"))
    private static void mediumcore$recreateEnd(CallbackInfoReturnable<CreateWorldScreen> cir) {
        MediumcoreClientState.recreating = false;
        WorldCreationUiState state = cir.getReturnValue().getUiState();
        if (MediumcoreRule.isOn(state.getGameRules()) && state.getGameMode() == WorldCreationUiState.SelectedGameMode.SURVIVAL
            && MediumcoreClientState.mediumcoreMode != null)
            state.setGameMode(MediumcoreClientState.mediumcoreMode);
    }
}
