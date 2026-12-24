package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.mill;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.AbstractMultiblockWorkstationBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationBlockEntities;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;

public class MillBlockEntity extends AbstractMultiblockWorkstationBlockEntity {

    public MillBlockEntity(BlockPos pos, BlockState blockState) {
        super(FoundationBlockEntities.MILL.get(), pos, blockState);
    }

    @Override protected RecipeType<? extends AbstractWorkstationRecipe> getRecipeType() { return FoundationRecipeTypes.MILL.get(); }

}
