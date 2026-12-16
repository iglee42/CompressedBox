package fr.iglee42.compressedbox.packets.c2s;

import fr.iglee42.compressedbox.CompressedBox;
import fr.iglee42.compressedbox.utils.Box;
import fr.iglee42.compressedbox.utils.BoxesSaveData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;
import net.minecraftforge.network.NetworkEvent;


public record SetBoxNamePacket(UUID boxId, String name) {

    public SetBoxNamePacket(FriendlyByteBuf buf) {
        this(buf.readUUID(),buf.readUtf());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(boxId());
        buf.writeUtf(name());
    }


    public static void handle(SetBoxNamePacket packet, NetworkEvent.Context context) {
        context.enqueueWork(()->{
            ServerPlayer player = context.getSender();
            BoxesSaveData data = BoxesSaveData.get(player.level());
            Box box = data.getBox(packet.boxId());
            if (box == null){
                player.displayClientMessage(Component.translatable("message.compressedbox.player_box_not_found").withStyle(ChatFormatting.RED),true);
                return;
            }

            box.setName(packet.name());
            data.setDirty();
            player.displayClientMessage(Component.empty().append(CompressedBox.PREFIX).append(Component.empty().append(Component.translatable("message.compressedbox.box_rename_success",packet.name().replace('&','§'))).withStyle(ChatFormatting.GREEN)),false);
        });
        context.setPacketHandled(true);
    }


}
