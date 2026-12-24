package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;

public abstract class TwoTallWorkstationBlock<MBWBE extends AbstractMultiblockWorkstationBlockEntity, RECIPE extends AbstractWorkstationRecipe>
        extends HorizontalDirectionalBlock implements IWorkstationBlock<MBWBE, RECIPE> {

    public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");

    protected TwoTallWorkstationBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(BOTTOM, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BOTTOM);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos clickedPos = context.getClickedPos();
        Direction facingDirection = context.getHorizontalDirection();
        facingDirection = facingDirection.getOpposite();
        BlockPos neighborPos = getNeighborPos(clickedPos, true);
        Level level = context.getLevel();
        return level.getBlockState(neighborPos).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(neighborPos)
                ? this.defaultBlockState().setValue(FACING, facingDirection)
                : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide)
            return;
        this.setOtherHalfBlockStateAndUpdate(level, pos, state);
        this.setMultiblockWorkstationBlockEntities(level, pos, state);
    }

    protected void setOtherHalfBlockStateAndUpdate(Level level, BlockPos pos, BlockState state) {
        BlockPos neighborPos = getNeighborPos(pos, state);
        BlockState rightState = state.setValue(BOTTOM, false);
        level.setBlock(neighborPos, rightState, 3);
        level.blockUpdated(pos, Blocks.AIR);
        state.updateNeighbourShapes(level, pos, 3);
    }

    protected void setMultiblockWorkstationBlockEntities(Level level, BlockPos pos, BlockState state) {
        BlockPos neighborPos = getNeighborPos(pos, state);
        this.executeIfBlockEntityPresent(level, neighborPos, workbenchBE -> {
            workbenchBE.setControllerPos(pos);
            workbenchBE.setChanged();
        });
    }

    public static BlockPos getNeighborPos(BlockPos pos, BlockState state) {
        Direction neighborDirection = getNeighborDirection(state);
        return pos.relative(neighborDirection);
    }

    public static BlockPos getNeighborPos(BlockPos pos, boolean bottom) {
        Direction neighborDirection = getNeighborDirection(bottom);
        return pos.relative(neighborDirection);
    }

    public static Direction getNeighborDirection(BlockState state) {
        boolean bottom = state.getValue(BOTTOM);
        return getNeighborDirection(bottom);
    }

    public static Direction getNeighborDirection(boolean bottom) {
        return bottom ? Direction.UP : Direction.DOWN;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        Direction neighborDir = getNeighborDirection(state);
        if (facing != neighborDir)
            return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
        return facingState.is(this) && facingState.getValue(BOTTOM) != state.getValue(BOTTOM)
                ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        this.cancelLeftSideLootDropInCreative(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    private void cancelLeftSideLootDropInCreative(Level level, BlockPos pos, BlockState state, Player player) {
        if (level.isClientSide || !player.isCreative() || state.getValue(BOTTOM))
            return;
        BlockPos neighborPos = getNeighborPos(pos, state);
        BlockState neighborState = level.getBlockState(neighborPos);
        if (!neighborState.is(this) || !neighborState.getValue(BOTTOM))
            return;
        level.setBlock(neighborPos, Blocks.AIR.defaultBlockState(), 35);
        level.levelEvent(player, 2001, neighborPos, Block.getId(neighborState));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return this.openMenuOnUseWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected @Nullable MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return this.getGenericWorkstationMenuProvider(state, level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        this.dropItemsIfControllerBlock(state, newState, level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

}
