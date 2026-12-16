package fr.iglee42.compressedbox.packets.c2s;

import com.mojang.datafixers.util.Pair;
import fr.iglee42.compressedbox.utils.BoxesSaveData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.Set;
import net.minecraftforge.network.NetworkEvent;


public class ExitPlayerFromBoxPacket {

    public static final ExitPlayerFromBoxPacket INSTANCE = new ExitPlayerFromBoxPacket();

    public ExitPlayerFromBoxPacket(FriendlyByteBuf buf) {
    }

    private ExitPlayerFromBoxPacket() {
    }

    public void encode(FriendlyByteBuf buf) {}


    public static void handle(ExitPlayerFromBoxPacket packet, NetworkEvent.Context context) {
        context.enqueueWork(()->{
            ServerPlayer player = context.getSender();
            BoxesSaveData data = BoxesSaveData.get(player.level());
            data.exitPlayerFromBox(player);
        });
        context.setPacketHandled(true);
    }


}
