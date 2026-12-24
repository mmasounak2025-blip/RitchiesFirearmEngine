package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.ammunition_loading_workbench;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.TwoWideWorkbenchBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationBlockEntities;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;

public class AmmunitionLoadingWorkbenchBlock extends TwoWideWorkbenchBlock<AmmunitionLoadingWorkbenchBlockEntity, AmmunitionLoadingWorkbenchRecipe> {

    public static final MapCodec<AmmunitionLoadingWorkbenchBlock> CODEC = simpleCodec(AmmunitionLoadingWorkbenchBlock::new);
    private static final Component CONTAINER_TITLE = Component.translatable("container.ritchiesfirearmengine.ammunition_loading_workbench");

    public AmmunitionLoadingWorkbenchBlock(Properties properties) {
        super(properties);
    }

    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }

    @Override public BlockEntityType<AmmunitionLoadingWorkbenchBlockEntity> blockEntityType() { return FoundationBlockEntities.AMMUNITION_LOADING_WORKBENCH.get(); }
    @Override public RecipeType<AmmunitionLoadingWorkbenchRecipe> recipeType() { return FoundationRecipeTypes.AMMUNITION_LOADING_WORKBENCH.get(); }
    @Override public Component workstationMenuTitle() { return CONTAINER_TITLE; }

}
