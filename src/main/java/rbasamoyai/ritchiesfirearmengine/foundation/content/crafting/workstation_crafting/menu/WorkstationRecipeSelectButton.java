package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.ritchiesfirearmengine.RitchiesFirearmEngine;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;
import rbasamoyai.ritchiesfirearmengine.utils.RFEUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WorkstationRecipeSelectButton extends AbstractWidget {

    private static final ResourceLocation MENU_TEXTURE = RitchiesFirearmEngine.resource("textures/gui/workstation_generic.png");

    private final GenericWorkstationMenu menu;
    @Nullable
    private RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder = null;

    public WorkstationRecipeSelectButton(GenericWorkstationMenu menu, int x, int y) {
        super(x, y, 18, 18, CommonComponents.EMPTY);
        this.menu = menu;
    }

    public void setButtonRecipe(@Nullable RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder) {
        this.recipeHolder = recipeHolder;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int uOffset = this.isButtonSetToCurrentRecipe() ? 18 : 0;
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, this.alpha);
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        guiGraphics.blit(MENU_TEXTURE, this.getX(), this.getY(), 0, uOffset, 238,
                this.getWidth(), this.getHeight(), 512, 256);
        this.renderRecipeItem(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderRecipeItem(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (this.recipeHolder == null)
            return;
        AbstractWorkstationRecipe recipe = this.recipeHolder.value();
        ItemStack outputItem = recipe.getResultItemRaw();
        guiGraphics.renderItem(outputItem, this.getX() + 1, this.getY() + 1, 0, 10);
    }

    public List<Component> getRecipeTooltip() {
        List<Component> tooltip = new ArrayList<>();
        if (this.recipeHolder == null)
            return tooltip;
        AbstractWorkstationRecipe recipe = this.recipeHolder.value();
        addOutputItemLinesToTooltip(tooltip, recipe);
        addCraftingTimeToTooltip(tooltip, recipe);
        return tooltip;
    }

    private static void addOutputItemLinesToTooltip(List<Component> tooltip, AbstractWorkstationRecipe recipe) {
        List<Component> itemTooltip = getOutputItemLines(recipe);
        tooltip.addAll(itemTooltip);
    }

    private static List<Component> getOutputItemLines(AbstractWorkstationRecipe recipe) {
        ItemStack outputItem = recipe.getResultItemRaw();
        return Screen.getTooltipFromItem(Minecraft.getInstance(), outputItem);
    }

    private static void addCraftingTimeToTooltip(List<Component> tooltip, AbstractWorkstationRecipe recipe) {
        MutableComponent component = createCraftingTimeComponentFromRecipe(recipe);
        addComponentToSecondLineIfPossible(tooltip, component);
    }

    private static MutableComponent createCraftingTimeComponentFromRecipe(AbstractWorkstationRecipe recipe) {
        int craftingTime = recipe.getCraftingTime();
        MutableComponent craftingTimeComponent = RFEUtils.createTimeComponent(craftingTime, true);
        craftingTimeComponent.withStyle(ChatFormatting.WHITE);
        MutableComponent parentComponent = Component.translatable("gui.ritchiesfirearmengine.generic_workstation.crafting_time", craftingTimeComponent);
        return parentComponent.withStyle(ChatFormatting.GRAY);
    }

    private static void addComponentToSecondLineIfPossible(List<Component> tooltip, Component component) {
        if (tooltip.isEmpty()) {
            tooltip.add(component);
        } else {
            tooltip.add(1, component);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        this.defaultButtonNarrationText(narrationElementOutput);
    }

    private void onPress() {
        if (this.recipeHolder == null)
            return;
        if (this.isButtonSetToCurrentRecipe()) {
            this.menu.requestToSetRecipeOnClient(null);
        } else {
            this.menu.requestToSetRecipeOnClient(this.recipeHolder);
        }
    }

    @Override public void onClick(double mouseX, double mouseY) { this.onPress(); }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.active || !this.visible || !CommonInputs.selected(keyCode))
            return false;
        this.playDownSound(Minecraft.getInstance().getSoundManager());
        this.onPress();
        return true;
    }

    private boolean isButtonSetToCurrentRecipe() {
        if (this.recipeHolder == null)
            return false;
        Optional<? extends RecipeHolder<? extends AbstractWorkstationRecipe>> currentRecipeHolderOp = this.menu.getCurrentWorkstationRecipeHolder();
        return currentRecipeHolderOp.filter(this.recipeHolder::equals).isPresent();
    }

}
