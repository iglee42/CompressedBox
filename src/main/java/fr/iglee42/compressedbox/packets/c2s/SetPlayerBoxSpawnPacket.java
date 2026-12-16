package fr.iglee42.compressedbox.packets.c2s;

import fr.iglee42.compressedbox.utils.Box;
import fr.iglee42.compressedbox.utils.BoxesSaveData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.minecraftforge.network.NetworkEvent;


public class SetPlayerBoxSpawnPacket {

    public static final SetPlayerBoxSpawnPacket INSTANCE = new SetPlayerBoxSpawnPacket();

    public SetPlayerBoxSpawnPacket(FriendlyByteBuf buf) {
    }

    private SetPlayerBoxSpawnPacket() {
    }

    public void encode(FriendlyByteBuf buf) {}


    public static void handle(SetPlayerBoxSpawnPacket packet, NetworkEvent.Context context) {
        context.enqueueWork(()->{
            ServerPlayer player = context.getSender();
            BoxesSaveData data = BoxesSaveData.get(player.level());
            Box box = data.getBoxFromPlayer(player);
            if (box == null){
                player.displayClientMessage(Component.translatable("message.compressedbox.player_box_not_found").withStyle(ChatFormatting.RED),true);
                return;
            }

            box.setPlayerSpawn(player);
            data.setDirty();
            player.displayClientMessage(Component.translatable("message.compressedbox.box_spawn_modified").withStyle(ChatFormatting.GREEN),true);
        });
        context.setPacketHandled(true);
    }


}
