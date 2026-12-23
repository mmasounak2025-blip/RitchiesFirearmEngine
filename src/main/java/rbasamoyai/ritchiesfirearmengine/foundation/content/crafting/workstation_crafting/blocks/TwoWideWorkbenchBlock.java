package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;

public abstract class TwoWideWorkbenchBlock<MBWBE extends AbstractMultiblockWorkstationBlockEntity, RECIPE extends AbstractWorkstationRecipe>
        extends HorizontalDirectionalBlock implements IWorkstationBlock<MBWBE, RECIPE> {

    private static final VoxelShape TABLE_TOP = box(0, 12, 0, 16, 16, 16);
    private static final VoxelShape TABLE_LEG_NW = box(1, 0, 1, 5, 12, 5);
    private static final VoxelShape TABLE_LEG_SW = box(1, 0, 11, 5, 12, 15);
    private static final VoxelShape TABLE_LEG_SE = box(11, 0, 11, 15, 12, 15);
    private static final VoxelShape TABLE_LEG_NE = box(11, 0, 1, 15, 12, 5);
    private static final VoxelShape TABLE_LEFT_SOUTH = Shapes.or(TABLE_TOP, TABLE_LEG_SW, TABLE_LEG_NW);
    private static final VoxelShape TABLE_LEFT_WEST = Shapes.or(TABLE_TOP, TABLE_LEG_NW, TABLE_LEG_NE);
    private static final VoxelShape TABLE_LEFT_NORTH = Shapes.or(TABLE_TOP, TABLE_LEG_NE, TABLE_LEG_SE);
    private static final VoxelShape TABLE_LEFT_EAST = Shapes.or(TABLE_TOP, TABLE_LEG_SE, TABLE_LEG_SW);

    public static final BooleanProperty LEFT = BooleanProperty.create("left");

    protected TwoWideWorkbenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEFT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = getTableHalfDirectionForShape(state);
        return switch (facing) {
            case SOUTH -> TABLE_LEFT_SOUTH;
            case WEST -> TABLE_LEFT_WEST;
            case NORTH -> TABLE_LEFT_NORTH;
            case EAST -> TABLE_LEFT_EAST;
            default -> throw new AssertionError("Non-horizontal direction for workbench block");
        };
    }

    protected static Direction getTableHalfDirectionForShape(BlockState state) {
        Direction facing = state.getValue(FACING);
        if (!state.getValue(LEFT))
            facing = facing.getOpposite();
        return facing;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos clickedPos = context.getClickedPos();
        Direction facingDirection = context.getHorizontalDirection();
        facingDirection = facingDirection.getOpposite();
        BlockPos neighborPos = getNeighborPos(clickedPos, facingDirection, true);
        Level level = context.getLevel();
        return level.getBlockState(neighborPos).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(neighborPos)
                ? this.defaultBlockState().setValue(FACING, facingDirection).setValue(LEFT, true)
                : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            this.setOtherHalfBlockStateAndUpdate(level, pos, state);
            this.setMultiblockWorkstationBlockEntities(level, pos, state);
        }
    }

    protected void setOtherHalfBlockStateAndUpdate(Level level, BlockPos pos, BlockState state) {
        BlockPos neighborPos = getNeighborPos(pos, state);
        BlockState rightState = state.setValue(LEFT, false);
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

    public static BlockPos getNeighborPos(BlockPos pos, Direction facing, boolean left) {
        Direction neighborDirection = getNeighborDirection(facing, left);
        return pos.relative(neighborDirection);
    }

    public static Direction getNeighborDirection(BlockState state) {
        Direction facing = state.getValue(FACING);
        boolean left = state.getValue(LEFT);
        return getNeighborDirection(facing, left);
    }

    public static Direction getNeighborDirection(Direction facing, boolean left) {
        return left ? facing.getCounterClockWise() : facing.getClockWise();
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        Direction neighborDir = getNeighborDirection(state);
        if (facing == neighborDir) {
            return facingState.is(this) && facingState.getValue(LEFT) != state.getValue(LEFT)
                    ? state : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative()) {
            if (state.getValue(LEFT)) {
                BlockPos neighborPos = getNeighborPos(pos, state);
                BlockState neighborState = level.getBlockState(neighborPos);
                if (neighborState.is(this) && !neighborState.getValue(LEFT)) {
                    level.setBlock(neighborPos, Blocks.AIR.defaultBlockState(), 35);
                    level.levelEvent(player, 2001, neighborPos, Block.getId(neighborState));
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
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
