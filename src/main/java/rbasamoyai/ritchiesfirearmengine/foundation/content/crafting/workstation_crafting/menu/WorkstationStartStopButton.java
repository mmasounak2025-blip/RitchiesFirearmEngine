package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import rbasamoyai.ritchiesfirearmengine.RitchiesFirearmEngine;

import java.util.Optional;

public class WorkstationStartStopButton extends AbstractWidget {

    private static final ResourceLocation MENU_TEXTURE = RitchiesFirearmEngine.resource("textures/gui/workstation_generic.png");

    private final GenericWorkstationMenu menu;
    private final boolean start;

    public WorkstationStartStopButton(GenericWorkstationMenu menu, int x, int y, boolean start) {
        super(x, y, 16, 16, CommonComponents.EMPTY);
        this.menu = menu;
        this.start = start;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, this.alpha);
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        guiGraphics.blit(MENU_TEXTURE, this.getX(), this.getY(), 0, this.getBaseUOffset(), 238,
                this.getWidth(), this.getHeight(), 512, 256);
        guiGraphics.blit(MENU_TEXTURE, this.getX(), this.getY(), 0, this.getIconUOffset(), 238,
                this.getWidth(), this.getHeight(), 512, 256);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private int getBaseUOffset() {
        if (!this.isActive() || !this.canButtonSetRunStatus()) {
            return 68;
        } else if (this.isHovered()) {
            return 52;
        } else {
            return 36;
        }
    }

    private int getIconUOffset() {
        if (this.start) {
            return 84;
        } else if (this.isCraftingRecipe() && this.isRecipeProgressIncomplete()) {
            return 116;
        } else {
            return 100;
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        this.defaultButtonNarrationText(narrationElementOutput);
    }

    private void onPress() {
        if (this.canButtonSetRunStatus())
            this.menu.requestToSetWorkstationRunningOnClient(this.start);
    }

    private boolean canButtonSetRunStatus() {
        if (!this.recipeExists())
            return false;
        return !this.start || !this.isCraftingRecipe();
    }

    private boolean recipeExists() { return this.menu.getCurrentWorkstationRecipe().isPresent(); }

    private boolean isCraftingRecipe() { return this.menu.isCraftingRecipe(); }

    private boolean isRecipeProgressIncomplete() { return this.menu.getRecipeProgress() > 0; }

    public Optional<Component> getHoveredText() {
        if (this.start) {
            return this.getHoveredStartButtonText();
        } else {
            return this.getHoveredStopButtonText();
        }
    }

    private Optional<Component> getHoveredStartButtonText() {
        if (!this.recipeExists() || this.isCraftingRecipe()) {
            return Optional.empty();
        } else if (this.isRecipeProgressIncomplete()) {
            return Optional.of(Component.translatable("gui.ritchiesfirearmengine.generic_workstation.status.resume"));
        } else {
            return Optional.of(Component.translatable("gui.ritchiesfirearmengine.generic_workstation.status.start"));
        }
    }

    private Optional<Component> getHoveredStopButtonText() {
        if (!this.recipeExists()) {
            return Optional.empty();
        } else if (this.isCraftingRecipe()) {
            return Optional.of(Component.translatable("gui.ritchiesfirearmengine.generic_workstation.status.pause"));
        } else if (this.isRecipeProgressIncomplete()) {
            return Optional.of(Component.translatable("gui.ritchiesfirearmengine.generic_workstation.status.stop"));
        } else {
            return Optional.of(Component.translatable("gui.ritchiesfirearmengine.generic_workstation.status.clear"));
        }
    }

    @Override
    protected boolean clicked(double mouseX, double mouseY) {
        return super.clicked(mouseX, mouseY) && this.canButtonSetRunStatus();
    }

    @Override public void onClick(double mouseX, double mouseY) { this.onPress(); }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.active || !this.visible || !CommonInputs.selected(keyCode) || !this.canButtonSetRunStatus())
            return false;
        this.playDownSound(Minecraft.getInstance().getSoundManager());
        this.onPress();
        return true;
    }

}
