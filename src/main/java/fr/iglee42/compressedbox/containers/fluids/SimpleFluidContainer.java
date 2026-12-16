package fr.iglee42.compressedbox.containers.fluids;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

public class SimpleFluidContainer {

	public static final long MAX_FLUID = 16000;
	private FluidStack storedFluid;

	public SimpleFluidContainer() {
		this.storedFluid = FluidStack.EMPTY;
	}

	public SimpleFluidContainer(FluidStack fluid) {
		this.storedFluid = fluid;
	}

	public FluidStack getFluid() {
		return storedFluid;
	}

	public FluidStack removeFluid(long amount) {
		int drained = (int) Math.min(Math.max(amount, 0), storedFluid.getAmount());
		FluidStack fluidStack = storedFluid.copy();
		fluidStack.setAmount(drained);
		storedFluid.shrink(drained);
		if (!fluidStack.isEmpty()) {
			this.setChanged();
		}

		return fluidStack;
	}


	public FluidStack removeFluidNoUpdate() {
		FluidStack fluidStack = storedFluid.copy();
		if (fluidStack.isEmpty()) {
			return FluidStack.EMPTY;
		} else {
			this.storedFluid = FluidStack.EMPTY;
			return fluidStack;
		}
	}


	public void setFluid( FluidStack fluidStack) {
		this.storedFluid = fluidStack;
		if (!storedFluid.isEmpty() && storedFluid.getAmount() >= MAX_FLUID)
			storedFluid.setAmount((int) MAX_FLUID);
		this.setChanged();
	}


	public boolean isEmpty() {
		return storedFluid.isEmpty();
	}

	public void setChanged() {
	}

	public boolean stillValid(Player player) {
		return true;
	}

	public void clearContent() {
		this.storedFluid = FluidStack.EMPTY;
		this.setChanged();
	}


	public void fromTag(CompoundTag tag) {
		if (tag.isEmpty()) {
			clearContent();
			return;
		}
		FluidStack stack = FluidStack.loadFluidStackFromNBT(tag);
		if (stack.isEmpty()){
			clearContent();
			return;
		}
		storedFluid = stack;
	}

	public Tag createTag() {
		if (storedFluid.isEmpty()) return new CompoundTag();
		return storedFluid.writeToNBT(new CompoundTag());
	}



}
