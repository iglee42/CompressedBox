package fr.iglee42.compressedbox.packets.s2c;

import fr.iglee42.compressedbox.client.CClientPacketHandler;
import fr.iglee42.compressedbox.client.gui.CTutorialScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;


public class OpenTutorialScreenPacket {

    public static final OpenTutorialScreenPacket INSTANCE = new OpenTutorialScreenPacket();

    public OpenTutorialScreenPacket(FriendlyByteBuf buf) {
    }

    private OpenTutorialScreenPacket() {
    }

    public void encode(FriendlyByteBuf buf) {}


    public static void handle(OpenTutorialScreenPacket packet, NetworkEvent.Context context) {
        context.enqueueWork(()-> CClientPacketHandler.openTutorialScreen());
        context.setPacketHandled(true);
    }


}
