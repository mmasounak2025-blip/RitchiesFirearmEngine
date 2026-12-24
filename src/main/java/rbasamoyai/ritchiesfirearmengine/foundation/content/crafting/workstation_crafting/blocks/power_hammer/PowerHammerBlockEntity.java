package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.power_hammer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.AbstractMultiblockWorkstationBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationBlockEntities;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;

public class PowerHammerBlockEntity extends AbstractMultiblockWorkstationBlockEntity {

    public PowerHammerBlockEntity(BlockPos pos, BlockState blockState) {
        super(FoundationBlockEntities.POWER_HAMMER.get(), pos, blockState);
    }

    @Override protected RecipeType<? extends AbstractWorkstationRecipe> getRecipeType() { return FoundationRecipeTypes.POWER_HAMMER.get(); }

}
