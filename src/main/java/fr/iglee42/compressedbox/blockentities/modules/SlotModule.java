package fr.iglee42.compressedbox.blockentities.modules;

import fr.iglee42.compressedbox.registries.CBlockEntities;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SlotModule extends Module {

    @Getter
    private final SimpleContainer handler = new SimpleContainer(1);


    public SlotModule(BlockPos blockPos, BlockState blockState) {
        super(CBlockEntities.SLOT.get(), blockPos, blockState);
    }

    @Override
    protected void save(CompoundTag tag, boolean forClient) {
        super.save(tag, forClient);
        tag.put("Inventory",handler.createTag());
    }

    @Override
    protected void loadModule(CompoundTag tag) {
        super.loadModule(tag);
        handler.fromTag(tag.getList("Inventory", Tag.TAG_COMPOUND));
    }

    @Override
    public void removed() {
        super.removed();
        Containers.dropContents(level,getBlockPos(),handler);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (handler == null) return LazyOptional.empty();
        return cap == ForgeCapabilities.ITEM_HANDLER
                ? LazyOptional.of(() -> new InvWrapper(handler)).cast()
                : LazyOptional.empty();
    }
}
