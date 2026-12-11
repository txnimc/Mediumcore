package ol1v3.mediumcore.client;

import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;

/** Client-only state. */
public final class MediumcoreClientState {
    /** Whether the world the client is in plays mediumcore (told by the server; false on a server without the mod). */
    public static volatile boolean active;

    /** The game mode entry "Mediumcore" added to the world creation screen; set by SelectedGameModeMixin. */
    public static WorldCreationUiState.SelectedGameMode mediumcoreMode;

    /** While CreateWorldScreen.createFromExisting copies an old world's settings ("Re-Create"). */
    public static boolean recreating;

    private MediumcoreClientState() {
    }

    public static boolean isMediumcore(WorldCreationUiState.SelectedGameMode mode) {
        return mode != null && mode == mediumcoreMode;
    }
}
