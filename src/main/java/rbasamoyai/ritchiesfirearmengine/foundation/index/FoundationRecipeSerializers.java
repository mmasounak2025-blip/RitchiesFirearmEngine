package rbasamoyai.ritchiesfirearmengine.foundation.index;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import rbasamoyai.ritchiesfirearmengine.RitchiesFirearmEngine;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.ammunition_loading_workbench.AmmunitionLoadingWorkbenchRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.assembly_workbench.AssemblyWorkbenchRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.bandsaw.BandsawRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.lathe.LatheRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.mill.MillRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.power_hammer.PowerHammerRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.press.PressRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;

public class FoundationRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, RitchiesFirearmEngine.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AmmunitionLoadingWorkbenchRecipe>> AMMUNITION_LOADING_WORKBENCH =
            simpleWorkstation("ammunition_loading_workbench", AmmunitionLoadingWorkbenchRecipe::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AssemblyWorkbenchRecipe>> ASSEMBLY_WORKBENCH =
            simpleWorkstation("assembly_workbench", AssemblyWorkbenchRecipe::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BandsawRecipe>> BANDSAW =
            simpleWorkstation("bandsaw", BandsawRecipe::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<LatheRecipe>> LATHE =
            simpleWorkstation("lathe", LatheRecipe::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MillRecipe>> MILL =
            simpleWorkstation("mill", MillRecipe::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PowerHammerRecipe>> POWER_HAMMER =
            simpleWorkstation("power_hammer", PowerHammerRecipe::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PressRecipe>> PRESS =
            simpleWorkstation("press", PressRecipe::new);

    private static <T extends AbstractWorkstationRecipe> DeferredHolder<RecipeSerializer<?>, RecipeSerializer<T>> simpleWorkstation(String id, AbstractWorkstationRecipe.Factory<T> factory) {
        return RECIPE_SERIALIZERS.register(id, () -> new AbstractWorkstationRecipe.SimpleSerializer<>(factory));
    }

}
