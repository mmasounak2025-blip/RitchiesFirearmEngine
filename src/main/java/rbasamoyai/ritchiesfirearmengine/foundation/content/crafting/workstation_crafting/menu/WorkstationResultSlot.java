package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class WorkstationResultSlot extends Slot {

    private final GenericWorkstationMenu menu;

    public WorkstationResultSlot(GenericWorkstationMenu menu, Container container, int slot, int x, int y) {
        super(container, slot, x, y);
        this.menu = menu;
    }

    @Override public boolean mayPlace(ItemStack stack) { return false; }

    @Override public boolean isFake() { return true; }

}
