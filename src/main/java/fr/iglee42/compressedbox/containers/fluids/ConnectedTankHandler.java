package fr.iglee42.compressedbox.containers.fluids;

import fr.iglee42.compressedbox.blockentities.modules.TankModule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import java.util.ArrayList;
import java.util.List;

public class ConnectedTankHandler{

    private final Level level;
    private final BlockPos minPos,maxPos ;

    public ConnectedTankHandler(Level level, BlockPos minPos, BlockPos maxPos) {
        this.level = level;
        this.minPos = minPos;
        this.maxPos = maxPos;
    }

    public int getContainerSize() {
        return getBlockEntities().size();
    }
    
    public boolean isEmpty() {
        return getBlockEntities().stream().allMatch(be -> be.getHandler().isEmpty());
    }

    public FluidStack getFluid(int i) {
        List<TankModule> blocks = getBlockEntities();
        if (i < 0 || i > blocks.size() - 1) return FluidStack.EMPTY;
        if (blocks.get(i) == null) return FluidStack.EMPTY;
        return blocks.get(i).getHandler().getFluid();
    }

    public int getTankCapacity(int i) {
        List<TankModule> blocks = getBlockEntities();
        if (i < 0 || i >= blocks.size()) return 0;
        return blocks.get(i).getHandler().getCapacity();
    }

    public FluidStack removeFluid(int i,int j) {
        List<TankModule> blocks = getBlockEntities();
        if (i < 0 || i > blocks.size() - 1) return FluidStack.EMPTY;
        return blocks.get(i).getHandler().drain(Math.max(0, j), IFluidHandler.FluidAction.EXECUTE);
    }
    
    public FluidStack removeFluidNoUpdate(int i) {
        List<TankModule> blocks = getBlockEntities();
        if (i < 0 || i > blocks.size() - 1) return FluidStack.EMPTY;
        FluidTank tank = blocks.get(i).getHandler();
        FluidStack fluid = tank.getFluid().copy();
        tank.setFluid(FluidStack.EMPTY);
        return fluid;
    }
    
    public void setFluid(int i, FluidStack fluidStack) {
        List<TankModule> blocks = getBlockEntities();
        if (i < 0 || i > blocks.size() - 1) return;
        if (blocks.get(i) == null) return;
        FluidTank tank = blocks.get(i).getHandler();
        FluidStack fluid = fluidStack.copy();
        if (fluid.getAmount() > tank.getCapacity()) fluid.setAmount(tank.getCapacity());
        tank.setFluid(fluid.isEmpty() ? FluidStack.EMPTY : fluid);
        blocks.get(i).setChanged();
    }
    
    public void setChanged() {
        getBlockEntities().forEach(TankModule::setChanged);
    }

    public boolean stillValid(Player player) {
        return true;
    }
    
    public void clearContent() {
        getBlockEntities().forEach(be -> {
            be.getHandler().setFluid(FluidStack.EMPTY);
            be.setChanged();
        });
    }

    private List<TankModule> getBlockEntities(){

        List<TankModule> blocks = new ArrayList<>();
        BlockPos.betweenClosed(minPos,maxPos).forEach(bp->{
            if (level.getBlockEntity(bp) instanceof TankModule be){
                blocks.add(be);
            }
        });
        return blocks;
    }

    public List<FluidStack> getFluids(){
        return getBlockEntities().stream().map(be->be.getHandler().getFluid()).toList();
    }

}
