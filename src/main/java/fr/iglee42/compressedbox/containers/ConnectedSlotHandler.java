package fr.iglee42.compressedbox.containers;

import fr.iglee42.compressedbox.blockentities.modules.SlotModule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class ConnectedSlotHandler implements Container {

    private final Level level;
    private final BlockPos minPos,maxPos ;

    public ConnectedSlotHandler(Level level, BlockPos minPos, BlockPos maxPos) {
        this.level = level;
        this.minPos = minPos;
        this.maxPos = maxPos;
    }

    @Override
    public int getContainerSize() {
        return getBlockEntities().size();
    }

    @Override
    public boolean isEmpty() {
        return getBlockEntities().stream().allMatch(be -> {
            for (int slot = 0; slot < be.getHandler().getSlots(); slot++) {
                if (!be.getHandler().getStackInSlot(slot).isEmpty()) return false;
            }
            return true;
        });
    }

    @Override
    public ItemStack getItem(int i) {
        List<SlotModule> blocks = getBlockEntities();
        if (i < 0 || i >= blocks.size()) return ItemStack.EMPTY;
        return blocks.get(i).getHandler().getStackInSlot(0);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        List<SlotModule> blocks = getBlockEntities();
        if (i < 0 || i >= blocks.size()) return ItemStack.EMPTY;
        return blocks.get(i).getHandler().extractItem(0, Math.max(0, j), false);
    }

    @Override
    public ItemStack removeItemNoUpdate(int i) {
        List<SlotModule> blocks = getBlockEntities();
        if (i < 0 || i >= blocks.size()) return ItemStack.EMPTY;
        return blocks.get(i).getHandler().extractItem(0, Integer.MAX_VALUE, false);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        List<SlotModule> blocks = getBlockEntities();
        if (i < 0 || i >= blocks.size()) return;
        ItemStack stack = itemStack.copy();
        int maxSize = Math.min(blocks.get(i).getHandler().getSlotLimit(0), stack.getMaxStackSize());
        if (stack.getCount() > maxSize) stack.setCount(maxSize);
        blocks.get(i).getHandler().setStackInSlot(0, stack);
    }

    @Override
    public void setChanged() {
        getBlockEntities().forEach(SlotModule::setChanged);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        getBlockEntities().forEach(be -> {
            for (int slot = 0; slot < be.getHandler().getSlots(); slot++) {
                be.getHandler().setStackInSlot(slot, ItemStack.EMPTY);
            }
        });
    }


    private List<SlotModule> getBlockEntities(){

        List<SlotModule> blocks = new ArrayList<>();
        BlockPos.betweenClosed(minPos,maxPos).forEach(bp->{
            if (level.getBlockEntity(bp) instanceof SlotModule be){
                blocks.add(be);
            }
        });
        return blocks;
    }

    public List<ItemStack> getItems(){
        return getBlockEntities().stream().flatMap(be->{
            ArrayList<ItemStack> stacks = new ArrayList<>();
            for (int i = 0; i < be.getHandler().getSlots(); i++){
                stacks.add(be.getHandler().getStackInSlot(i));
            }
            return stacks.stream();
        }).toList();
    }

}
