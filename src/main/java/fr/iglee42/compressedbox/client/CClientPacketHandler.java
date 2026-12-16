package fr.iglee42.compressedbox.client;

import fr.iglee42.compressedbox.client.gui.CTutorialScreen;
import fr.iglee42.compressedbox.client.gui.ClientConfigScreen;
import fr.iglee42.compressedbox.utils.Box;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

public class CClientPacketHandler {

    public static void handleSetCurrentBox(@Nullable Box box){
        CompressedClient.currentBox = box;
    }

    public static void copyToClipboard(String toCopy){
        if (toCopy == null || toCopy.isEmpty()) return;
        Minecraft.getInstance().keyboardHandler.setClipboard(toCopy);
    }

    public static void openTutorialScreen(){
        Minecraft.getInstance().setScreen(new CTutorialScreen(CTutorialScreen.TutorialPage.INTRO,true));
    }

    public static void openClientConfigScreen(){
        Minecraft.getInstance().setScreen(new ClientConfigScreen());
    }

}
