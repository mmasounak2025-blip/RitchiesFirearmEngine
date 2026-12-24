package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.ammunition_loading_workbench;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.AbstractMultiblockWorkstationBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationBlockEntities;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;

public class AmmunitionLoadingWorkbenchBlockEntity extends AbstractMultiblockWorkstationBlockEntity {

    public AmmunitionLoadingWorkbenchBlockEntity(BlockPos pos, BlockState blockState) {
        super(FoundationBlockEntities.AMMUNITION_LOADING_WORKBENCH.get(), pos, blockState);
    }

    @Override protected RecipeType<? extends AbstractWorkstationRecipe> getRecipeType() { return FoundationRecipeTypes.AMMUNITION_LOADING_WORKBENCH.get(); }

}
