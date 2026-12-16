package fr.iglee42.compressedbox.registries;

import fr.iglee42.compressedbox.CompressedBox;
import fr.iglee42.compressedbox.blocks.WallBlock;
import fr.iglee42.compressedbox.blocks.modules.ChunkLoaderModuleBlock;
import fr.iglee42.compressedbox.blocks.CompressedBlock;
import fr.iglee42.compressedbox.blocks.modules.InfiniteChunkLoaderModuleBlock;
import fr.iglee42.compressedbox.blocks.modules.SlotModuleBlock;
import fr.iglee42.compressedbox.blocks.modules.TankModuleBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class CBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CompressedBox.MODID);

    public static final RegistryObject<CompressedBlock> COMPRESSED_BLOCK = createBlock("compressed_block",()->new CompressedBlock(BlockBehaviour.Properties.of().strength(2).noOcclusion()));
    public static final RegistryObject<WallBlock> WALL = createBlockWithoutItem("wall",()->new WallBlock(BlockBehaviour.Properties.of().strength(-1,99999999).noLootTable().noOcclusion()));
    public static final RegistryObject<SlotModuleBlock> SLOT = createBlock("slot", ()->new SlotModuleBlock(BlockBehaviour.Properties.of().strength(2)));
    public static final RegistryObject<TankModuleBlock> TANK = createBlock("tank", ()->new TankModuleBlock(BlockBehaviour.Properties.of().noOcclusion().strength(2)));
    public static final RegistryObject<ChunkLoaderModuleBlock> CHUNK_LOADER = createBlock("chunk_loader", ()->new ChunkLoaderModuleBlock(BlockBehaviour.Properties.of().strength(2).lightLevel(bs-> RespawnAnchorBlock.getScaledChargeLevel(bs,15))));
    public static final RegistryObject<InfiniteChunkLoaderModuleBlock> INFINITE_CHUNK_LOADER = createBlock("infinite_chunk_loader", ()->new InfiniteChunkLoaderModuleBlock(BlockBehaviour.Properties.of().strength(3).lightLevel(bs->15)));


    private static <T extends Block> RegistryObject<T> createBlock(String id, Supplier<T> builder){
        RegistryObject<T> block = createBlockWithoutItem(id,builder);
        CItems.ITEMS.register(id,()->new BlockItem(block.get(),CItems.baseProps()));
        return block;
    }

    private static <T extends Block> RegistryObject<T> createBlockWithoutItem(String id, Supplier<T> builder){
        return BLOCKS.register(id,builder);
    }
}
