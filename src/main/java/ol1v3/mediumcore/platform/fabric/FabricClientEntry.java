package ol1v3.mediumcore.platform.fabric;

//? fabric {
import ol1v3.mediumcore.MediumcoreClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MediumcoreClient.init();
    }
}
//?}
