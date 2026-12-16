package fr.iglee42.compressedbox.client;

import com.google.common.eventbus.Subscribe;

import fr.iglee42.compressedbox.CompressedBox;
import fr.iglee42.compressedbox.client.renderer.modules.ChunkLoadRenderer;
import fr.iglee42.compressedbox.client.renderer.CompressedBERenderer;
import fr.iglee42.compressedbox.client.renderer.modules.ChunkLoadRenderer;
import fr.iglee42.compressedbox.client.renderer.modules.SlotRenderer;
import fr.iglee42.compressedbox.client.renderer.modules.TankRenderer;
import fr.iglee42.compressedbox.packets.c2s.SetBoxNamePacket;
import fr.iglee42.compressedbox.registries.CBlockEntities;
import fr.iglee42.compressedbox.registries.CBlocks;
import fr.iglee42.compressedbox.registries.CNetworking;
import fr.iglee42.compressedbox.utils.Box;
import fr.iglee42.compressedbox.utils.TutorialRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = CompressedBox.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CompressedClient {

    public static Box currentBox = null;
    protected static int nameEditCountdown = -1;

    public static final KeyMapping SHOW_BOX_HUD = new KeyMapping("keybind.compressedbox.show_hud", GLFW.GLFW_KEY_LEFT_ALT,"keybind.compressedbox.category");

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event){
        event.registerReloadListener(new TutorialRegistry());
    }


    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event){
        event.register(CompressedClient.SHOW_BOX_HUD);
    }

    @SubscribeEvent
    public static void addRenderLayers(RegisterGuiOverlaysEvent event){
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(),  "box_hud", (forgeGui, graphics, f, i, j) -> BoxHud.HUD.accept(graphics));
    }


    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event){
        event.registerBlockEntityRenderer(CBlockEntities.COMPRESSED.get(), CompressedBERenderer::new);
        event.registerBlockEntityRenderer(CBlockEntities.SLOT.get(), SlotRenderer::new);
        event.registerBlockEntityRenderer(CBlockEntities.TANK.get(), TankRenderer::new);
        event.registerBlockEntityRenderer(CBlockEntities.CHUNK_LOAD.get(), ChunkLoadRenderer::new);
        event.registerBlockEntityRenderer(CBlockEntities.INFINITE_CHUNK_LOAD.get(), ChunkLoadRenderer::new);
    }

    @Mod.EventBusSubscriber(modid = CompressedBox.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class Forge{

        @SubscribeEvent
        public static void playerChat(ClientChatEvent event){
            if (nameEditCountdown <= -1) return;
            if (currentBox == null) return;
            if (event.getMessage().trim().equalsIgnoreCase("cancel")) {
                if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.displayClientMessage(CompressedBox.PREFIX.copy().append(Component.translatable("message.compressedbox.box_rename_cancelled").withStyle(ChatFormatting.RED)),false);
                nameEditCountdown = -1;
                event.setCanceled(true);
                return;
            }
            CNetworking.sendToServer(new SetBoxNamePacket(currentBox.getId(),event.getMessage()));
            nameEditCountdown = -1;
            event.setCanceled(true);
        }

        @SubscribeEvent
        public static void clientTick(TickEvent.ClientTickEvent event){
            if (event.phase == TickEvent.Phase.END) {

                var player = Minecraft.getInstance().player;
                if (player == null) return;
                if (nameEditCountdown > 0) nameEditCountdown--;
                if (nameEditCountdown == 0){
                    player.displayClientMessage(CompressedBox.PREFIX.copy().append(Component.translatable("message.compressedbox.box_rename_expired").withStyle(ChatFormatting.RED)),false);
                    nameEditCountdown--;
                }
            }
        }
        @SubscribeEvent
        public static void onMouseScroll(InputEvent.MouseScrollingEvent event){
            if (!CompressedClient.SHOW_BOX_HUD.isDown()) return;
            int delta = (int) (event.getScrollDelta());
            BoxHud.updateSelectedSlot(delta);
            event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onUseClicked(InputEvent.InteractionKeyMappingTriggered event){
            if (event.getKeyMapping().equals(Minecraft.getInstance().options.keyUse) && CompressedClient.SHOW_BOX_HUD.isDown()) {
                if (BoxHud.executeSelectedAction()){
                    event.setCanceled(true);
                    event.setSwingHand(false);
                }
            }
        }


    }

}
