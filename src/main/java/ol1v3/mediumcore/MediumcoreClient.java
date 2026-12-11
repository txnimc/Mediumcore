package ol1v3.mediumcore;

import ol1v3.mediumcore.client.MediumcoreClientState;
import ol1v3.mediumcore.network.SyncModePacket;

/** Client-only setup, called by each loader's client entry after {@link Mediumcore#init}. Never runs on a dedicated server. */
public final class MediumcoreClient {
    private MediumcoreClient() {
    }

    public static void init() {
        new SyncModePacket(false).registerClientHandler(packet -> MediumcoreClientState.active = packet.mediumcore);
    }
}
