package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu;

import net.minecraft.world.inventory.ContainerData;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.AbstractWorkstationBlockEntity;

public record WorkstationContainerDataWrapper(AbstractWorkstationBlockEntity workstationBlockEntity) implements ContainerData {

    @Override
    public int get(int index) {
        if (index == 0) {
            return this.workstationBlockEntity.getRecipeProgress();
        } else if (index == 1) {
            return this.workstationBlockEntity.getRecipeCraftingTime();
        } else if (index == 2) {
            return this.workstationBlockEntity.getRemainingCraftingTime();
        } else if (index == 3) {
            return this.workstationBlockEntity.isCraftingRecipe() ? 1 : 0;
        } else{
            return 0;
        }
    }

    @Override public void set(int index, int value) {}

    @Override public int getCount() { return 4; }

}
