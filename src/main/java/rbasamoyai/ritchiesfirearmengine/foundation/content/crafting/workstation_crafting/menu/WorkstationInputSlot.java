package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu;

import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.WorkstationIngredient;
import rbasamoyai.ritchiesfirearmengine.mixin.SlotAccessor;

import java.util.List;
import java.util.function.Predicate;

public class WorkstationInputSlot extends Slot {

    private static final Predicate<ItemStack> ALWAYS_FALSE = s -> false;

    private boolean isActive = false;
    @Nullable
    private ResourceLocation background = null;
    @Nullable
    private Component textComponent = null;
    private int requiredCount = 1;
    private boolean catalyst = false;
    private Predicate<ItemStack> itemPredicate = ALWAYS_FALSE;

    public WorkstationInputSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Override public boolean isActive() { return this.isActive; }
    public void setActive(boolean active) { this.isActive = active; }

    @Nullable
    @Override
    public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
        return this.background == null ? null : Pair.of(InventoryMenu.BLOCK_ATLAS, this.background);
    }

    public void configureFromIngredient(WorkstationIngredient ingredient) {
        this.isActive = true;
        this.background = ingredient.icon().orElse(null);
        this.textComponent = ingredient.slotText().map(Component::translatable).orElse(null);
        this.requiredCount = ingredient.consumedCount();
        this.catalyst = ingredient.catalyst();
        this.itemPredicate = ingredient::testTypeOnly;
        this.setSlotCoordinatesFromIngredient(ingredient);
    }

    private void setSlotCoordinatesFromIngredient(WorkstationIngredient ingredient) {
        int slotX = Mth.clamp(ingredient.displayX(), GenericWorkstationMenu.MIN_SLOT_X, GenericWorkstationMenu.MAX_SLOT_X) + 117;
        int slotY = Mth.clamp(ingredient.displayY(), GenericWorkstationMenu.MIN_SLOT_Y, GenericWorkstationMenu.MAX_SLOT_Y) + 19;
        SlotAccessor slotAccessor = (SlotAccessor) this;
        slotAccessor.ritchiesfirearmengine$setX(slotX);
        slotAccessor.ritchiesfirearmengine$setY(slotY);
    }

    public void addTextToTooltip(List<Component> tooltip) {
        int oldSize = tooltip.size();
        this.addOptionalTextComponent(tooltip);
        this.addRequiredCountText(tooltip);
        if (oldSize > 0)
            tooltip.add(oldSize, CommonComponents.EMPTY);
    }

    private void addOptionalTextComponent(List<Component> tooltip) {
        if (this.textComponent != null)
            tooltip.add(this.textComponent);
    }

    private void addRequiredCountText(List<Component> tooltip) {
        String suffix = this.catalyst ? "catalyst" : "normal";
        MutableComponent innerComponent = Component.translatable("gui.ritchiesfirearmengine.generic_workstation.input.required_items." + suffix, this.requiredCount);
        innerComponent.withStyle(ChatFormatting.WHITE);
        MutableComponent outerComponent = Component.translatable("gui.ritchiesfirearmengine.generic_workstation.input.required_items", innerComponent);
        outerComponent.withStyle(ChatFormatting.GRAY);
        tooltip.add(outerComponent);
    }

    public boolean shouldHighlightItem(ItemStack itemStack) { return this.itemPredicate.test(itemStack); }

    public void resetSlot() {
        this.set(ItemStack.EMPTY);
        this.isActive = false;
        this.background = null;
        this.textComponent = null;
        this.requiredCount = 1;
        this.catalyst = false;
        this.itemPredicate = ALWAYS_FALSE;
    }

}
