package ol1v3.mediumcore.network;

import ol1v3.mediumcore.Mediumcore;
import toni.lib.networking.ToniPacket;
//? if >=1.21 {
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?} else {
/*import toni.lib.networking.codecs.ByteBufCodecs;
import toni.lib.networking.codecs.StreamCodec;
*///?}

/**
 * Server to client: whether the world plays mediumcore (for the hearts and the item tooltip). Sent on join and when
 * the game rule changes, only to clients that have the mod: a client without it can join and play normally.
 * The channel id is the one the earlier versions used.
 */
public final class SyncModePacket extends ToniPacket<SyncModePacket> {
    public final boolean mediumcore;

    public SyncModePacket(boolean mediumcore) {
        super(Mediumcore.MOD_ID, "main_channel", StreamCodec.composite(ByteBufCodecs.BOOL, packet -> packet.mediumcore, SyncModePacket::new));
        this.mediumcore = mediumcore;
    }
}
