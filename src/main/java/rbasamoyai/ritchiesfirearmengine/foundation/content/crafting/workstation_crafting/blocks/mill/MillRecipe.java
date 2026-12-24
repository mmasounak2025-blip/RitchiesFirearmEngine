package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.mill;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.WorkstationIngredient;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeSerializers;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;

import java.util.List;

public class MillRecipe extends AbstractWorkstationRecipe {

    public MillRecipe(List<WorkstationIngredient> ingredients, ItemStack result, int craftingTime) {
        super(FoundationRecipeTypes.MILL.get(), ingredients, result, craftingTime);
    }

    @Override public RecipeSerializer<?> getSerializer() { return FoundationRecipeSerializers.MILL.get(); }

}
