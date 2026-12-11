package ol1v3.mediumcore.mixin.client;

import java.util.Arrays;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import ol1v3.mediumcore.client.MediumcoreClientState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The world creation screen's game mode button: Survival, Hardcore, Creative, Mediumcore. */
@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$GameTab")
public class GameTabMixin {
    //? if >=26.4 {
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/CycleButton$Builder;withValues([Ljava/lang/Object;)Lnet/minecraft/client/gui/components/AbstractCycleButton$Builder;"))
    //?} else {
    /*@ModifyArg(method = "<init>", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/CycleButton$Builder;withValues([Ljava/lang/Object;)Lnet/minecraft/client/gui/components/CycleButton$Builder;"))
    *///?}
    private Object[] mediumcore$addMediumcore(Object[] values) {
        // the same call also builds the difficulty button: only the one listing game modes gets Mediumcore
        if (MediumcoreClientState.mediumcoreMode == null || values.length == 0 || !(values[0] instanceof WorldCreationUiState.SelectedGameMode))
            return values;
        if (Arrays.asList(values).contains(MediumcoreClientState.mediumcoreMode))
            return values;
        Object[] more = Arrays.copyOf(values, values.length + 1);
        more[values.length] = MediumcoreClientState.mediumcoreMode;
        return more;
    }
}
