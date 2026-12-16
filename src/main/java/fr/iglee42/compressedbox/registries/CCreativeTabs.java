package fr.iglee42.compressedbox.registries;

import fr.iglee42.compressedbox.CompressedBox;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class CCreativeTabs {

    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CompressedBox.MODID);


    public static RegistryObject<CreativeModeTab> TAB;

    public static void initTabs(net.minecraftforge.eventbus.api.IEventBus modBus){
        TAB = TABS.register("tab", () -> CreativeModeTab.builder()
                .title(Component.translatable("category.compressedbox.tab"))
                .icon(() -> new ItemStack(CBlocks.COMPRESSED_BLOCK.get()))
                .build());
        TABS.register(modBus);
    }
}
