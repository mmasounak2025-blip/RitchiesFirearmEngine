package rbasamoyai.ritchiesfirearmengine.foundation.index;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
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

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class FoundationRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, RitchiesFirearmEngine.MOD_ID);
    private static final List<DeferredHolder<RecipeType<?>, ?>> DEFERRED_HOLDERS = new ArrayList<>();

    public static final DeferredHolder<RecipeType<?>, RecipeType<AmmunitionLoadingWorkbenchRecipe>> AMMUNITION_LOADING_WORKBENCH = register("ammunition_loading_workbench");
    public static final DeferredHolder<RecipeType<?>, RecipeType<AssemblyWorkbenchRecipe>> ASSEMBLY_WORKBENCH = register("assembly_workbench");
    public static final DeferredHolder<RecipeType<?>, RecipeType<BandsawRecipe>> BANDSAW = register("bandsaw");
    public static final DeferredHolder<RecipeType<?>, RecipeType<LatheRecipe>> LATHE = register("lathe");
    public static final DeferredHolder<RecipeType<?>, RecipeType<MillRecipe>> MILL = register("mill");
    public static final DeferredHolder<RecipeType<?>, RecipeType<PowerHammerRecipe>> POWER_HAMMER = register("power_hammer");
    public static final DeferredHolder<RecipeType<?>, RecipeType<PressRecipe>> PRESS = register("press");

    private static <T extends Recipe<?>> DeferredHolder<RecipeType<?>, RecipeType<T>> register(String id) {
        final String toString = RitchiesFirearmEngine.resource(id).toString();
        DeferredHolder<RecipeType<?>, RecipeType<T>> holder = RECIPE_TYPES.register(id, () -> new RecipeType<>() {
            @Override public String toString() { return toString; }
        });
        DEFERRED_HOLDERS.add(holder);
        return holder;
    }

    public static void iterateAllRecipeTypes(Consumer<RecipeType<?>> cons) {
        for (DeferredHolder<RecipeType<?>, ?> holder : DEFERRED_HOLDERS)
            cons.accept(holder.get());
    }

}
