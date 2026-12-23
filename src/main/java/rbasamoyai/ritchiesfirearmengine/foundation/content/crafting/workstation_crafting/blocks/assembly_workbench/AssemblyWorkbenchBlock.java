package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.assembly_workbench;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.TwoWideWorkbenchBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationBlockEntities;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;

public class AssemblyWorkbenchBlock extends TwoWideWorkbenchBlock<AssemblyWorkbenchBlockEntity, AssemblyWorkbenchRecipe> {

    public static final MapCodec<AssemblyWorkbenchBlock> CODEC = simpleCodec(AssemblyWorkbenchBlock::new);
    private static final Component CONTAINER_TITLE = Component.translatable("container.ritchiesfirearmengine.assembly_workbench");

    public AssemblyWorkbenchBlock(Properties properties) {
        super(properties);
    }

    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }

    @Override public BlockEntityType<AssemblyWorkbenchBlockEntity> blockEntityType() { return FoundationBlockEntities.ASSEMBLY_WORKBENCH.get(); }
    @Override public RecipeType<AssemblyWorkbenchRecipe> recipeType() { return FoundationRecipeTypes.ASSEMBLY_WORKBENCH.get(); }
    @Override public Component workstationMenuTitle() { return CONTAINER_TITLE; }

}
