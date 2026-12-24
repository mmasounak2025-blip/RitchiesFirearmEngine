package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.lathe;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.ritchiesfirearmengine.foundation.content.CommonBlockShapes;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.IWorkstationBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationBlockEntities;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;

import java.util.Objects;

public class LatheBlock extends HorizontalDirectionalBlock implements IWorkstationBlock<LatheBlockEntity, LatheRecipe> {

    public static final MapCodec<LatheBlock> CODEC = simpleCodec(LatheBlock::new);
    private static final Component CONTAINER_TITLE = Component.translatable("container.ritchiesfirearmengine.lathe");

    public static final EnumProperty<LathePart> PART = EnumProperty.create("part", LathePart.class);

    public LatheBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(PART, LathePart.BOTTOM_LEFT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }

    @Override public BlockEntityType<LatheBlockEntity> blockEntityType() { return FoundationBlockEntities.LATHE.get(); }
    @Override public RecipeType<LatheRecipe> recipeType() { return FoundationRecipeTypes.LATHE.get(); }
    @Override public Component workstationMenuTitle() { return CONTAINER_TITLE; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        LathePart lathePart = state.getValue(PART);
        ImmutableMap<LathePart, VoxelShape> partMap = Objects.requireNonNull(LatheShapes.FULL_SHAPES.get(direction));
        return Objects.requireNonNull(partMap.get(lathePart));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        LathePart lathePart = state.getValue(PART);
        if (lathePart.isBottom()) {
            return CommonBlockShapes.getTwoWideTableHalfShape(facing, lathePart.isLeft());
        } else if (lathePart.isLeft()) {
            return getTopLeftLatheShape(facing);
        } else {
            return getTopRightLatheShape(facing);
        }
    }

    private static VoxelShape getTopLeftLatheShape(Direction facing) {
        return switch (facing) {
            case SOUTH -> LatheShapes.LATHE_TOP_LEFT_SOUTH;
            case WEST -> LatheShapes.LATHE_TOP_LEFT_WEST;
            case NORTH -> LatheShapes.LATHE_TOP_LEFT_NORTH;
            case EAST -> LatheShapes.LATHE_TOP_LEFT_EAST;
            default -> throw new AssertionError("Non-horizontal direction for lathe block");
        };
    }

    private static VoxelShape getTopRightLatheShape(Direction facing) {
        return switch (facing) {
            case SOUTH -> LatheShapes.LATHE_TOP_RIGHT_SOUTH;
            case WEST -> LatheShapes.LATHE_TOP_RIGHT_WEST;
            case NORTH -> LatheShapes.LATHE_TOP_RIGHT_NORTH;
            case EAST -> LatheShapes.LATHE_TOP_RIGHT_EAST;
            default -> throw new AssertionError("Non-horizontal direction for lathe block");
        };
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facingDirection = getFacingDirectionFromContext(context);
        return canPlaceAtBottomLeftPositionAndDirectionSpecifiedByContext(context)
                ? this.defaultBlockState().setValue(FACING, facingDirection) : null;
    }

    private static boolean canPlaceAtBottomLeftPositionAndDirectionSpecifiedByContext(BlockPlaceContext context) {
        BlockPos bottomLeftPos = context.getClickedPos();
        Level level = context.getLevel();
        Direction facingDirection = getFacingDirectionFromContext(context);
        for (LathePart lathePart : LathePart.BOTTOM_LEFT_NEIGHBORS) {
            BlockPos neighborPos = lathePart.getOffsetBlockPosFrom(bottomLeftPos, LathePart.BOTTOM_LEFT, facingDirection);
            if (!canPlaceAtPos(neighborPos, level, context))
                return false;
        }
        return true;
    }

    private static boolean canPlaceAtPos(BlockPos neighborPos, Level level, BlockPlaceContext context) {
        return level.getBlockState(neighborPos).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(neighborPos);
    }

    private static Direction getFacingDirectionFromContext(BlockPlaceContext context) {
        return context.getHorizontalDirection().getOpposite();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide)
            return;
        setBottomLeftNeighborsBlockStateAndUpdate(level, pos, state);
        this.setBottomLeftNeighborsBlockEntities(level, pos, state);
    }

    private static void setBottomLeftNeighborsBlockStateAndUpdate(Level level, BlockPos pos, BlockState state) {
        Direction facingDirection = state.getValue(FACING);
        for (LathePart lathePart : LathePart.BOTTOM_LEFT_NEIGHBORS)
            setBottomLeftNeighborBlockStateAndUpdate(level, pos, state, lathePart, facingDirection);
        state.updateNeighbourShapes(level, pos, 3);
        updateTopRightPosFromBottomLeft(pos, state, level);
    }

    private static void setBottomLeftNeighborBlockStateAndUpdate(Level level, BlockPos pos, BlockState bottomLeftState,
                                                                 LathePart lathePart, Direction facingDirection) {
        BlockPos neighborPos = lathePart.getOffsetBlockPosFrom(pos, LathePart.BOTTOM_LEFT, facingDirection);
        BlockState neighborState = bottomLeftState.setValue(PART, lathePart);
        level.setBlock(neighborPos, neighborState, 3);
        level.blockUpdated(pos, Blocks.AIR);
    }

    private static void updateTopRightPosFromBottomLeft(BlockPos bottomLeftPos, BlockState state, Level level) {
        state.setValue(PART, LathePart.TOP_LEFT).updateNeighbourShapes(level, bottomLeftPos.above(), 3);
    }

    private void setBottomLeftNeighborsBlockEntities(Level level, BlockPos pos, BlockState state) {
        Direction facingDirection = state.getValue(FACING);
        for (LathePart lathePart : LathePart.BOTTOM_LEFT_NEIGHBORS)
            this.setBottomLeftNeighborBlockEntity(level, pos, lathePart, facingDirection);
    }

    private void setBottomLeftNeighborBlockEntity(Level level, BlockPos pos, LathePart neighborPart, Direction facingDirection) {
        BlockPos neighborPos = neighborPart.getOffsetBlockPosFrom(pos, LathePart.BOTTOM_LEFT, facingDirection);
        this.executeIfBlockEntityPresent(level, neighborPos, latheBE -> {
            latheBE.setControllerPos(pos);
            latheBE.setChanged();
        });
    }

    public static Direction getHorizontalNeighborDirection(BlockState state) {
        Direction facing = state.getValue(FACING);
        LathePart lathePart = state.getValue(PART);
        return lathePart.getNaturalHorizontalNeighborDirection(facing);
    }

    public static Direction getVerticalNeighborDirection(BlockState state) {
        LathePart lathePart = state.getValue(PART);
        return lathePart.getNaturalVerticalNeighborDirection();
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        Direction horizontalDir = getHorizontalNeighborDirection(state);
        Direction verticalDir = getVerticalNeighborDirection(state);
        if (facing == horizontalDir || facing == verticalDir) {
            return facingState.is(this) && facingState.getValue(PART) != state.getValue(PART)
                    ? state : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        this.cancelBottomLeftPartLootDropInCreative(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    private void cancelBottomLeftPartLootDropInCreative(Level level, BlockPos pos, BlockState state, Player player) {
        if (level.isClientSide || !player.isCreative())
            return;
        LathePart lathePart = state.getValue(PART);
        if (lathePart == LathePart.BOTTOM_LEFT)
            return;
        Direction facingDirection = state.getValue(FACING);
        BlockPos neighborPos = LathePart.BOTTOM_LEFT.getOffsetBlockPosFrom(pos, lathePart, facingDirection);
        BlockState neighborState = level.getBlockState(neighborPos);
        if (!neighborState.is(this) || neighborState.getValue(PART) != LathePart.BOTTOM_LEFT)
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
