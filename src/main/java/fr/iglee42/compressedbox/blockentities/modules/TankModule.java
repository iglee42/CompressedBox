package fr.iglee42.compressedbox.blockentities.modules;

import fr.iglee42.compressedbox.containers.fluids.SimpleFluidContainer;
import fr.iglee42.compressedbox.forge.implementations.SimpleTankWrapper;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TankModule extends Module {

    @Getter
    private final SimpleFluidContainer handler = new SimpleFluidContainer();


    public TankModule(BlockPos blockPos, BlockState blockState) {
        super(CBlockEntities.TANK.get(), blockPos, blockState);
    }

    @Override
    protected void save(CompoundTag tag, boolean forClient) {
        super.save(tag,  forClient);
        tag.put("Tank",handler.createTag());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        handler.fromTag(tag.getCompound("Tank"));
    }

    @Override
    public void removed() {
        super.removed();
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (handler == null) return LazyOptional.empty();
        return cap == ForgeCapabilities.FLUID_HANDLER
                ? LazyOptional.of(() -> new SimpleTankWrapper(handler)).cast()
                : LazyOptional.empty();
    }
}
