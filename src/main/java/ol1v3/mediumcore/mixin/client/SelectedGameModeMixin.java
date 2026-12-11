package ol1v3.mediumcore.mixin.client;

import java.util.Arrays;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.world.level.GameType;
import ol1v3.mediumcore.client.MediumcoreClientState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds MEDIUMCORE to the world creation game modes (a survival game: its name and tooltip come from the lang keys
 * selectWorld.gameMode.mediumcore(.info)). The game never switches over these values, so one more is safe; it is only
 * ever offered by the game mode button (GameTabMixin).
 */
@Mixin(WorldCreationUiState.SelectedGameMode.class)
public abstract class SelectedGameModeMixin {
    @Shadow @Final @Mutable private static WorldCreationUiState.SelectedGameMode[] $VALUES;

    @Invoker("<init>")
    private static WorldCreationUiState.SelectedGameMode mediumcore$create(String constant, int ordinal, String name, GameType gameType) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void mediumcore$addMode(CallbackInfo ci) {
        WorldCreationUiState.SelectedGameMode mediumcore = mediumcore$create("MEDIUMCORE", $VALUES.length, "mediumcore", GameType.SURVIVAL);
        WorldCreationUiState.SelectedGameMode[] values = Arrays.copyOf($VALUES, $VALUES.length + 1);
        values[values.length - 1] = mediumcore;
        $VALUES = values;
        MediumcoreClientState.mediumcoreMode = mediumcore;
    }
}
