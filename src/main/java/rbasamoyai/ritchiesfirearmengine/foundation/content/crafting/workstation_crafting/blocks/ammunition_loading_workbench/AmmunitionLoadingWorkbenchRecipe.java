package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.ammunition_loading_workbench;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.WorkstationIngredient;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeSerializers;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;

import java.util.List;

public class AmmunitionLoadingWorkbenchRecipe extends AbstractWorkstationRecipe {

    public AmmunitionLoadingWorkbenchRecipe(List<WorkstationIngredient> ingredients, ItemStack result, int craftingTime) {
        super(FoundationRecipeTypes.AMMUNITION_LOADING_WORKBENCH.get(), ingredients, result, craftingTime);
    }

    @Override public RecipeSerializer<?> getSerializer() { return FoundationRecipeSerializers.AMMUNITION_LOADING_WORKBENCH.get(); }

}
