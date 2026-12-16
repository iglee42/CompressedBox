package fr.iglee42.compressedbox.forge.implementations;

import fr.iglee42.compressedbox.containers.fluids.SimpleFluidContainer;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class SimpleTankWrapper implements IFluidHandler {
    private final SimpleFluidContainer tank;

    public SimpleTankWrapper(SimpleFluidContainer tank) {
        this.tank = tank;
    }

    @Override
    public int getTanks() {
        return (int) SimpleFluidContainer.MAX_FLUID;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return this.tank.getFluid();
    }

    @Override
    public int getTankCapacity(int tank) {
        return (int) SimpleFluidContainer.MAX_FLUID;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return true;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) return 0;

        FluidStack existing = getFluidInTank(0);
        if (existing.isEmpty()) {
            int toFill = Math.min(resource.getAmount(), getTankCapacity(0));
            if (action.execute()) {
                FluidStack copy = resource.copy();
                copy.setAmount(toFill);
                tank.setFluid(copy);
                tank.setChanged();
            }
            return toFill;
        }

        if (!existing.isFluidEqual(resource)) return 0;
        int toFill = Math.min(getTankCapacity(0) - existing.getAmount(), resource.getAmount());
        if (toFill <= 0) return 0;
        if (action.execute()) {
            existing.grow(toFill);
            tank.setFluid(existing);
            tank.setChanged();
        }
        return toFill;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) return FluidStack.EMPTY;
        FluidStack existing = getFluidInTank(0);
        if (existing.isEmpty() || !existing.isFluidEqual(resource)) return FluidStack.EMPTY;

        int toDrain = Math.min(existing.getAmount(), resource.getAmount());
        if (action.execute()) return tank.removeFluid(toDrain);
        FluidStack copy = existing.copy();
        copy.setAmount(toDrain);
        return copy;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain <= 0) return FluidStack.EMPTY;
        FluidStack existing = getFluidInTank(0);
        if (existing.isEmpty()) return FluidStack.EMPTY;

        int toDrain = Math.min(existing.getAmount(), maxDrain);
        if (action.execute()) return tank.removeFluid(toDrain);
        FluidStack copy = existing.copy();
        copy.setAmount(toDrain);
        return copy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SimpleTankWrapper other)) return false;
        return tank.equals(other.tank);
    }

    @Override
    public int hashCode() {
        return tank.hashCode();
    }
}
