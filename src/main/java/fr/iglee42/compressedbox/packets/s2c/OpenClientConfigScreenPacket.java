package fr.iglee42.compressedbox.packets.s2c;

import fr.iglee42.compressedbox.client.CClientPacketHandler;
import fr.iglee42.compressedbox.client.gui.ClientConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;


public class OpenClientConfigScreenPacket {

    public static final OpenClientConfigScreenPacket INSTANCE = new OpenClientConfigScreenPacket();

    public OpenClientConfigScreenPacket(FriendlyByteBuf buf) {
    }

    private OpenClientConfigScreenPacket() {
    }

    public void encode(FriendlyByteBuf buf) {}


    public static void handle(OpenClientConfigScreenPacket packet, NetworkEvent.Context context) {
        context.enqueueWork(()-> CClientPacketHandler.openClientConfigScreen());
        context.setPacketHandled(true);
    }


}
