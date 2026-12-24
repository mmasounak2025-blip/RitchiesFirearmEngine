package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.power_hammer;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.WorkstationIngredient;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeSerializers;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;

import java.util.List;

public class PowerHammerRecipe extends AbstractWorkstationRecipe {

    public PowerHammerRecipe(List<WorkstationIngredient> ingredients, ItemStack result, int craftingTime) {
        super(FoundationRecipeTypes.POWER_HAMMER.get(), ingredients, result, craftingTime);
    }

    @Override public RecipeSerializer<?> getSerializer() { return FoundationRecipeSerializers.POWER_HAMMER.get(); }

}
