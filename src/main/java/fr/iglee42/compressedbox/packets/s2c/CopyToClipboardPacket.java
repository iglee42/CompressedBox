package fr.iglee42.compressedbox.packets.s2c;

import fr.iglee42.compressedbox.client.CClientPacketHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;


public record CopyToClipboardPacket(String toCopy) {

    public CopyToClipboardPacket(FriendlyByteBuf buf) {
        this(buf.readUtf());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(toCopy());
    }


    public static void handle(CopyToClipboardPacket packet, NetworkEvent.Context context) {
        context.enqueueWork(()-> CClientPacketHandler.copyToClipboard(packet.toCopy()));
        context.setPacketHandled(true);
    }

}
