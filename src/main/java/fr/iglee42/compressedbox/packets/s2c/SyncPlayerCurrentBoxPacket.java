package fr.iglee42.compressedbox.packets.s2c;

import fr.iglee42.compressedbox.client.CClientPacketHandler;
import fr.iglee42.compressedbox.utils.Box;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;


public record SyncPlayerCurrentBoxPacket(Box box) {

    public SyncPlayerCurrentBoxPacket(FriendlyByteBuf buf) {
        this(Box.decode(buf));
    }

    public void encode(FriendlyByteBuf buf) {
        box().encode(buf);
    }


    public static void handle(SyncPlayerCurrentBoxPacket packet, NetworkEvent.Context context) {
        context.enqueueWork(()->{
            CClientPacketHandler.handleSetCurrentBox( packet.box());
        });
        context.setPacketHandled(true);
    }

}
