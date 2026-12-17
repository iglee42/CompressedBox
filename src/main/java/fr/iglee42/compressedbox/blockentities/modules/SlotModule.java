package fr.iglee42.compressedbox.blockentities.modules;

import fr.iglee42.compressedbox.registries.CBlockEntities;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SlotModule extends Module {

    @Getter
    private final ItemStackHandler handler = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            SlotModule.this.setChanged();
        }
    };


    public SlotModule(BlockPos blockPos, BlockState blockState) {
        super(CBlockEntities.SLOT.get(), blockPos, blockState);
    }

    @Override
    protected void save(CompoundTag tag, boolean forClient) {
        super.save(tag, forClient);
        tag.put("Inventory", handler.serializeNBT());
    }

    @Override
    protected void loadModule(CompoundTag tag) {
        super.loadModule(tag);
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            handler.setStackInSlot(slot, ItemStack.EMPTY);
        }
        Tag inventory = tag.get("Inventory");
        if (inventory instanceof CompoundTag inventoryTag) {
            handler.deserializeNBT(inventoryTag);
        } else if (inventory instanceof ListTag items) {
            for (Tag item : items) {
                if (item instanceof CompoundTag itemTag) {
                    int slot = itemTag.getInt("Slot");
                    if (slot >= 0 && slot < handler.getSlots()) {
                        handler.setStackInSlot(slot, ItemStack.of(itemTag));
                    }
                }
            }
        }
    }

    @Override
    public void removed() {
        super.removed();
        if (level == null) return;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            Containers.dropItemStack(level, getBlockPos().getX(), getBlockPos().getY(), getBlockPos().getZ(),
                    handler.extractItem(slot, Integer.MAX_VALUE, false));
        }
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (handler == null) return LazyOptional.empty();
        return cap == ForgeCapabilities.ITEM_HANDLER
                ? LazyOptional.of(() -> handler).cast()
                : LazyOptional.empty();
    }
}
