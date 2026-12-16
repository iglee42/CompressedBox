package fr.iglee42.compressedbox.registries;

import fr.iglee42.compressedbox.CompressedBox;
import fr.iglee42.compressedbox.items.WallPusherItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CompressedBox.MODID);

    public static final RegistryObject<Item> WALL_PUSHER = ITEMS.register("wall_pusher",()->new WallPusherItem(baseProps()));


    public static Item.Properties baseProps(){
        return new Item.Properties();
    }

}
