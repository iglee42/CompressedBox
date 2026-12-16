package fr.iglee42.compressedbox.registries;

import fr.iglee42.compressedbox.CompressedBox;
import fr.iglee42.compressedbox.packets.c2s.ExitPlayerFromBoxPacket;
import fr.iglee42.compressedbox.packets.c2s.SetBoxNamePacket;
import fr.iglee42.compressedbox.packets.c2s.SetPlayerBoxSpawnPacket;
import fr.iglee42.compressedbox.packets.s2c.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class CNetworking {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CompressedBox.MODID, "messages"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    public static void register() {
        CHANNEL.registerMessage(0, ExitPlayerFromBoxPacket.class, ExitPlayerFromBoxPacket::encode, ExitPlayerFromBoxPacket::new, (message, context) -> ExitPlayerFromBoxPacket.handle(message, context.get()), Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, SetBoxNamePacket.class, SetBoxNamePacket::encode, SetBoxNamePacket::new, (message, context) -> SetBoxNamePacket.handle(message, context.get()), Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(2, SetPlayerBoxSpawnPacket.class, SetPlayerBoxSpawnPacket::encode, SetPlayerBoxSpawnPacket::new, (message, context) -> SetPlayerBoxSpawnPacket.handle(message, context.get()), Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(3, OpenClientConfigScreenPacket.class, OpenClientConfigScreenPacket::encode, OpenClientConfigScreenPacket::new, (message, context) -> OpenClientConfigScreenPacket.handle(message, context.get()), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(4, OpenTutorialScreenPacket.class, OpenTutorialScreenPacket::encode, OpenTutorialScreenPacket::new, (message, context) -> OpenTutorialScreenPacket.handle(message, context.get()), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(5, SyncPlayerCurrentBoxPacket.class, SyncPlayerCurrentBoxPacket::encode, SyncPlayerCurrentBoxPacket::new, (message, context) -> SyncPlayerCurrentBoxPacket.handle(message, context.get()), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(6, ClearPlayerCurrentBoxPacket.class, ClearPlayerCurrentBoxPacket::encode, ClearPlayerCurrentBoxPacket::new, (message, context) -> ClearPlayerCurrentBoxPacket.handle(message, context.get()), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(7, CopyToClipboardPacket.class, CopyToClipboardPacket::encode, CopyToClipboardPacket::new, (message, context) -> CopyToClipboardPacket.handle(message, context.get()), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }
}
