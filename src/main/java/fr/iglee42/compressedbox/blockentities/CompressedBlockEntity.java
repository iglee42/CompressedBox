package fr.iglee42.compressedbox.blockentities;

import com.mojang.datafixers.util.Pair;
import fr.iglee42.compressedbox.forge.implementations.ConnectedTankWrapper;
import fr.iglee42.compressedbox.forge.implementations.FluidStackListWrapper;
import fr.iglee42.compressedbox.registries.CBlockEntities;
import fr.iglee42.compressedbox.utils.Box;
import fr.iglee42.compressedbox.utils.BoxesSaveData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

public class CompressedBlockEntity extends BlockEntity {

    @Setter
    @Getter
    private @Nullable UUID boxID = null;

    @Setter(AccessLevel.PRIVATE)
    private @Nullable Box clientBox = null;

    @Setter(AccessLevel.PRIVATE)
    private @Nullable StructureTemplate insideStructure = null;

    @Setter(AccessLevel.PRIVATE)
    @Getter
    private List<ItemStack> clientItems = new ArrayList<>();
    @Setter(AccessLevel.PRIVATE)
    @Getter
    private List<FluidStack> clientFluids = new ArrayList<>();

    public CompressedBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(CBlockEntities.COMPRESSED.get(), blockPos, blockState);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (boxID != null) {
            tag.putUUID("boxID",boxID);
        }


    }


    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("boxID")) setBoxID(tag.getUUID("boxID"));

        if (tag.contains("box") && level!= null && level.isClientSide) {
            try {
                setClientBox(Box.load(tag.getCompound("box")));
            } catch (Exception e){
                setClientBox(null);
            }
        }
        if (tag.contains("structureInside") && level != null && level.isClientSide){
            level.registryAccess().lookup(Registries.BLOCK).ifPresent(h->{
                StructureTemplate template = new StructureTemplate();
                template.load(h,tag.getCompound("structureInside"));
                setInsideStructure(template);
            });
        }
        if (tag.contains("items", Tag.TAG_LIST)){

            ListTag items = tag.getList("items", Tag.TAG_COMPOUND);
            List<ItemStack> clientItems = new ArrayList<>();
            items.stream().map(CompoundTag.class::cast).forEach(it->{
                clientItems.add(ItemStack.of(it));
            });
            setClientItems(clientItems);
        }
        if (tag.contains("fluids", Tag.TAG_LIST)){
            ListTag fluids = tag.getList("fluids", Tag.TAG_COMPOUND);
            List<FluidStack> clientFluids = new ArrayList<>();
            fluids.stream().map(CompoundTag.class::cast).forEach(it->{
                clientFluids.add(FluidStack.loadFluidStackFromNBT(it));
            });
            setClientFluids(clientFluids);
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = saveWithoutMetadata();
        if (level != null && !level.isClientSide && getBox() != null){
            tag.put("box",getBox().save());

            StructureTemplate template = getBox().createServerStructureTemplate((ServerLevel) level);
            if (template != null)
                tag.put("structureInside",template.save(new CompoundTag()));

            ListTag items = new ListTag();
            getBox().getItems(level).getItems().forEach(it->{
                items.add(it.save(new CompoundTag()));
            });
            tag.put("items",items);
            ListTag fluids = new ListTag();
            getBox().getFluids(level).getFluids().forEach(it->{
                fluids.add(it.writeToNBT(new CompoundTag()));
            });
            tag.put("fluids",fluids);
        }
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CompressedBlockEntity be){
        if (level != null) level.sendBlockUpdated(pos,state,state, Block.UPDATE_CLIENTS);
    }

    public @Nullable Box getBox(){
        if (level == null) return null;
        if (boxID == null) return null;

        if (level.isClientSide){
            if (clientBox == null){
                return null;
            }
            return clientBox;
        }
        BoxesSaveData data = BoxesSaveData.get(level);
        return data.getBox(boxID);
    }

    public @Nullable StructureTemplate getBlockInside(){
        if (level == null) return null;
        if (!level.isClientSide) return null;
        if (insideStructure == null) {
            return null;
        }
        return insideStructure;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (getBox() == null || level == null) return LazyOptional.empty();
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            if (level.getServer() == null) {
                return LazyOptional.of(() -> new ItemStackHandler(NonNullList.of(ItemStack.EMPTY, getClientItems().toArray(new ItemStack[0])))).cast();
            }
            if (getBox().getItems(level) == null) return LazyOptional.empty();
            return LazyOptional.of(() -> new InvWrapper(getBox().getItems(level))).cast();
        }
        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            if (level.getServer() == null) {
                return LazyOptional.of(() -> new FluidStackListWrapper(getClientFluids())).cast();
            }
            if (getBox().getFluids(level) == null) return LazyOptional.empty();
            return LazyOptional.of(() -> new ConnectedTankWrapper(getBox().getFluids(level))).cast();
        }
        return LazyOptional.empty();
    }
}
