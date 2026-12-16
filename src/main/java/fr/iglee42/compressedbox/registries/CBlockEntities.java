package fr.iglee42.compressedbox.registries;

import fr.iglee42.compressedbox.CompressedBox;
import fr.iglee42.compressedbox.blockentities.modules.SlotModule;
import fr.iglee42.compressedbox.blockentities.modules.ChunkLoadModule;
import fr.iglee42.compressedbox.blockentities.CompressedBlockEntity;
import fr.iglee42.compressedbox.blockentities.modules.InfiniteChunkLoadModule;
import fr.iglee42.compressedbox.blockentities.modules.TankModule;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class CBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CompressedBox.MODID);


    public static RegistryObject<BlockEntityType<CompressedBlockEntity>> COMPRESSED = register("compressed_block", CompressedBlockEntity::new, CBlocks.COMPRESSED_BLOCK::get);
    public static RegistryObject<BlockEntityType<SlotModule>> SLOT = register("slot", SlotModule::new, CBlocks.SLOT::get);
    public static RegistryObject<BlockEntityType<TankModule>> TANK = register("tank", TankModule::new, CBlocks.TANK::get);
    public static RegistryObject<BlockEntityType<ChunkLoadModule>> CHUNK_LOAD = register("chunk_load", ChunkLoadModule::new, CBlocks.CHUNK_LOADER::get);
    public static RegistryObject<BlockEntityType<InfiniteChunkLoadModule>> INFINITE_CHUNK_LOAD = register("infinite_chunk_load", InfiniteChunkLoadModule::new, CBlocks.INFINITE_CHUNK_LOADER::get);

    private static <T extends BlockEntity> RegistryObject<BlockEntityType<T>> register(String id, BlockEntityType.BlockEntitySupplier<T> builder,Supplier<Block> block){
        return BLOCK_ENTITIES.register(id,()->BlockEntityType.Builder.of(builder,block.get()).build(null));
    }

}
