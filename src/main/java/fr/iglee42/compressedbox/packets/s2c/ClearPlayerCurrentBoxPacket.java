package fr.iglee42.compressedbox.packets.s2c;

import fr.iglee42.compressedbox.client.CClientPacketHandler;
import fr.iglee42.compressedbox.client.CompressedClient;
import net.minecraft.network.FriendlyByteBuf;

import net.minecraftforge.network.NetworkEvent;


public class ClearPlayerCurrentBoxPacket {

    public static final ClearPlayerCurrentBoxPacket INSTANCE = new ClearPlayerCurrentBoxPacket();

    public ClearPlayerCurrentBoxPacket(FriendlyByteBuf buf) {
    }
    private ClearPlayerCurrentBoxPacket() {
    }

    public void encode(FriendlyByteBuf buf) {
    }

    public static void handle(ClearPlayerCurrentBoxPacket packet, NetworkEvent.Context context) {
        context.enqueueWork(()-> CClientPacketHandler.handleSetCurrentBox(null));
        context.setPacketHandled(true);
    }


}
