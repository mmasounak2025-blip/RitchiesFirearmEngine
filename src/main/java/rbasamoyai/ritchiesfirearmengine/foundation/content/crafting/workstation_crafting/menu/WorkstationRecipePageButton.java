package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import rbasamoyai.ritchiesfirearmengine.RitchiesFirearmEngine;

public class WorkstationRecipePageButton extends AbstractWidget {

    private static final ResourceLocation MENU_TEXTURE = RitchiesFirearmEngine.resource("textures/gui/workstation_generic.png");

    private final GenericWorkstationScreen screen;
    private final boolean increment;

    public WorkstationRecipePageButton(GenericWorkstationScreen screen, int x, int y, boolean increment) {
        super(x, y, 10, 15, CommonComponents.EMPTY);
        this.screen = screen;
        this.increment = increment;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, this.alpha);
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        guiGraphics.blit(MENU_TEXTURE, this.getX(), this.getY(), 0, this.getUOffset(), this.getVOffset(),
                this.getWidth(), this.getHeight(), 512, 256);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private int getUOffset() {
        if (!this.isActive() || !this.canChangePage()) {
            return 408;
        } else if (this.isHovered()) {
            return 398;
        } else {
            return 388;
        }
    }

    private int getVOffset() { return this.increment ? 0 : 15; }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        this.defaultButtonNarrationText(narrationElementOutput);
    }

    private void onPress() {
        if (this.increment) {
            this.screen.tryRecipePageForward();
        } else {
            this.screen.tryRecipePageBack();
        }
    }

    private boolean canChangePage() {
        if (this.increment) {
            return this.screen.canPageForward();
        } else {
            return this.screen.canPageBack();
        }
    }

    @Override
    protected boolean clicked(double mouseX, double mouseY) {
        return super.clicked(mouseX, mouseY) && this.canChangePage();
    }

    @Override public void onClick(double mouseX, double mouseY) { this.onPress(); }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.active || !this.visible || !CommonInputs.selected(keyCode) || !this.canChangePage())
            return false;
        this.playDownSound(Minecraft.getInstance().getSoundManager());
        this.onPress();
        return true;
    }

}
