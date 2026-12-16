package fr.iglee42.compressedbox.forge.implementations;

import fr.iglee42.compressedbox.containers.fluids.ConnectedTankHandler;
import fr.iglee42.compressedbox.containers.fluids.SimpleFluidContainer;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class ConnectedTankWrapper implements IFluidHandler {
    private final ConnectedTankHandler tanks;

    public ConnectedTankWrapper(ConnectedTankHandler tanks) {
        this.tanks = tanks;
    }

    @Override
    public int getTanks() {
        return tanks.getContainerSize();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return tanks.getFluid(tank);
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

        for (int i = 0; i < getTanks(); i++) {
            FluidStack existing = getFluidInTank(i);
            if (existing.isEmpty()) {
                int toFill = Math.min(resource.getAmount(), getTankCapacity(i));
                if (action.execute()) {
                    FluidStack copy = resource.copy();
                    copy.setAmount(toFill);
                    tanks.setFluid(i, copy);
                    tanks.setChanged();
                }
                return toFill;
            }
            if (!existing.isFluidEqual(resource)) continue;
            int toFill = Math.min(getTankCapacity(i) - existing.getAmount(), resource.getAmount());
            if (toFill <= 0) continue;
            if (action.execute()) {
                existing.grow(toFill);
                tanks.setFluid(i, existing);
                tanks.setChanged();
            }
            return toFill;
        }
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) return FluidStack.EMPTY;
        for (int i = 0; i < getTanks(); i++) {
            FluidStack existing = getFluidInTank(i);
            if (existing.isEmpty() || !existing.isFluidEqual(resource)) continue;

            int toDrain = Math.min(existing.getAmount(), resource.getAmount());
            if (action.execute()) return tanks.removeFluid(i, toDrain);
            FluidStack copy = existing.copy();
            copy.setAmount(toDrain);
            return copy;
        }
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain <= 0) return FluidStack.EMPTY;
        for (int i = 0; i < getTanks(); i++) {
            FluidStack existing = getFluidInTank(i);
            if (existing.isEmpty()) continue;

            int toDrain = Math.min(existing.getAmount(), maxDrain);
            if (action.execute()) return tanks.removeFluid(i, toDrain);
            FluidStack copy = existing.copy();
            copy.setAmount(toDrain);
            return copy;
        }
        return FluidStack.EMPTY;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConnectedTankWrapper other)) return false;
        return tanks.equals(other.tanks);
    }

    @Override
    public int hashCode() {
        return tanks.hashCode();
    }

    public ConnectedTankHandler getHandler() {
        return tanks;
    }
}
