package fr.iglee42.compressedbox.blockentities.modules;

import fr.iglee42.compressedbox.registries.CBlockEntities;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TankModule extends Module {

    public static final int CAPACITY = 16000;

    @Getter
    private final FluidTank handler = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            TankModule.this.setChanged();
        }
    };


    public TankModule(BlockPos blockPos, BlockState blockState) {
        super(CBlockEntities.TANK.get(), blockPos, blockState);
    }

    @Override
    protected void save(CompoundTag tag, boolean forClient) {
        super.save(tag,  forClient);
        tag.put("Tank", handler.writeToNBT(new CompoundTag()));
    }

    @Override
    protected void loadModule(CompoundTag tag) {
        super.loadModule(tag);
        handler.readFromNBT(tag.getCompound("Tank"));
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (handler == null) return LazyOptional.empty();
        return cap == ForgeCapabilities.FLUID_HANDLER
                ? LazyOptional.of(() -> handler).cast()
                : LazyOptional.empty();
    }
}
