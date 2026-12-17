package fr.iglee42.compressedbox.blocks.modules;

import fr.iglee42.compressedbox.blockentities.modules.TankModule;
import fr.iglee42.compressedbox.registries.CBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fluids.FluidUtil;

public class TankModuleBlock extends ModuleBlock<TankModule> {
    public TankModuleBlock(Properties props) {
        super(props,CBlockEntities.TANK);
    }

    public boolean propagatesSkylightDown(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return true;
    }
    public float getShadeBrightness(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return 1.0F;
    }

    @Override
    public InteractionResult use(BlockState blockState, Level level, BlockPos blockPos, Player player, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (itemStack.isEmpty()) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.sidedSuccess(true);
        if (!(level.getBlockEntity(blockPos) instanceof TankModule tank)) return InteractionResult.PASS;
        FluidUtil.interactWithFluidHandler(player, interactionHand, tank.getHandler());
        return super.use(blockState, level, blockPos, player, interactionHand, blockHitResult);
    }

}
