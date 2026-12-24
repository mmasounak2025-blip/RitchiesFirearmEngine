package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.bandsaw;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.TwoTallWorkstationBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationBlockEntities;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;

import java.util.Objects;

public class BandsawBlock extends TwoTallWorkstationBlock<BandsawBlockEntity, BandsawRecipe> {

    public static final MapCodec<BandsawBlock> CODEC = simpleCodec(BandsawBlock::new);
    private static final Component CONTAINER_TITLE = Component.translatable("container.ritchiesfirearmengine.bandsaw");

    public BandsawBlock(Properties properties) {
        super(properties);
    }

    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }

    @Override public BlockEntityType<BandsawBlockEntity> blockEntityType() { return FoundationBlockEntities.BANDSAW.get(); }
    @Override public RecipeType<BandsawRecipe> recipeType() { return FoundationRecipeTypes.BANDSAW.get(); }
    @Override public Component workstationMenuTitle() { return CONTAINER_TITLE; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        boolean bottom = state.getValue(BOTTOM);
        ImmutableMap<Boolean, VoxelShape> halfMap = Objects.requireNonNull(BandsawShapes.FULL_SHAPES.get(direction));
        return Objects.requireNonNull(halfMap.get(bottom));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        boolean bottom = state.getValue(BOTTOM);
        if (bottom) {
            return BandsawShapes.getBottomShape(facing);
        } else {
            return BandsawShapes.getTopShape(facing);
        }
    }

}
