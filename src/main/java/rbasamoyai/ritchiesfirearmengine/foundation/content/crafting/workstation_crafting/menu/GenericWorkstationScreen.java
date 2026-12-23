package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.ritchiesfirearmengine.RitchiesFirearmEngine;
import rbasamoyai.ritchiesfirearmengine.foundation.config.RFEConfig;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.RFERecipeUpdateListener;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.WorkstationIngredient;
import rbasamoyai.ritchiesfirearmengine.utils.RFEUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

public class GenericWorkstationScreen extends AbstractContainerScreen<GenericWorkstationMenu> implements RFERecipeUpdateListener {

    private static final int CRAFT_TEXT_MIN_X = 121;
    private static final int CRAFT_TEXT_MIN_Y = 121;
    private static final int CRAFT_TEXT_FIELD_WIDTH = 114;
    private static final int CRAFT_TEXT_MAX_X = CRAFT_TEXT_MIN_X + CRAFT_TEXT_FIELD_WIDTH;
    private static final int CRAFT_TEXT_MAX_Y = CRAFT_TEXT_MIN_Y + 8;

    private static final ResourceLocation MENU_TEXTURE = RitchiesFirearmEngine.resource("textures/gui/workstation_generic.png");
    private static final ResourceLocation FALLBACK_BG_TEXTURE = RitchiesFirearmEngine.resource("textures/gui/workstation_background_fallback.png");

    private static final Component SEARCH_HINT = Component.translatable("gui.ritchiesfirearmengine.generic_workstation.search.hint")
            .withStyle(ChatFormatting.ITALIC)
            .withStyle(ChatFormatting.GRAY);

    private final ResourceLocation backgroundTextureLocation;
    private float hoverCraftingTextTimer;
    private String lastSearch = "";
    private int currentPage = 0;
    private int availablePages = 1;

    @Nullable private EditBox searchBox = null;
    private final List<WorkstationRecipeSelectButton> recipeSelectButtons = new ArrayList<>(25);
    private final List<WorkstationStartStopButton> startStopButtons = new ArrayList<>(2);

    public GenericWorkstationScreen(GenericWorkstationMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 388;
        this.imageHeight = 238;
        this.inventoryLabelX = 116;
        this.inventoryLabelY = this.imageHeight - 94;
        this.backgroundTextureLocation = this.getBackgroundTextureLocation();
    }

    @Override
    protected void init() {
        super.init();
        this.addStartStopButtons();
        this.addRecipePageWidgets();
    }

    private void addStartStopButtons() {
        this.startStopButtons.clear();
        this.startStopButtons.add(this.addRenderableWidget(new WorkstationStartStopButton(this.menu, this.leftPos + 238, this.topPos + 120, true)));
        this.startStopButtons.add(this.addRenderableWidget(new WorkstationStartStopButton(this.menu, this.leftPos + 256, this.topPos + 120, false)));
    }

    private void addRecipePageWidgets() {
        this.initSearchBox();
        this.initRecipeButtons();
        this.initRecipePageButtons();
    }

    private void initSearchBox() {
        String previousSearchBoxValue = this.getSearchBoxValue();
        this.searchBox = this.createNewSearchBoxAndSetProperties(previousSearchBoxValue);
        this.addRenderableWidget(this.searchBox);
    }

    private String getSearchBoxValue() { return this.searchBox != null ? this.searchBox.getValue() : ""; }

    private EditBox createNewSearchBoxAndSetProperties(String previousValue) {
        EditBox searchBox = new EditBox(this.font, this.leftPos + 25, this.topPos + 21, 72, 14, Component.translatable("gui.ritchiesfirearmengine.generic_workstation.search"));
        searchBox.setMaxLength(50);
        searchBox.setVisible(true);
        searchBox.setTextColor(16777215);
        searchBox.setValue(previousValue);
        searchBox.setHint(SEARCH_HINT);
        searchBox.setResponder(this::updateRecipeButtonsFromSearchBox);
        return searchBox;
    }

    private void initRecipeButtons() {
        this.createRecipeButtonGrid();
        this.updateRecipeButtonsOutsideOfSearchBox();
    }

    private void createRecipeButtonGrid() {
        this.recipeSelectButtons.clear();
        for (int row = 0; row < 5; ++row) {
            for (int col = 0; col < 5; ++col) {
                WorkstationRecipeSelectButton button = new WorkstationRecipeSelectButton(this.menu,
                        this.leftPos + 9 + col * 18, this.topPos + 47 + row * 18);
                this.addRenderableWidget(button);
                this.recipeSelectButtons.add(button);
            }
        }
    }

    private void initRecipePageButtons() {
        this.addRenderableWidget(new WorkstationRecipePageButton(this, this.leftPos + 17, this.topPos + 140, false));
        this.addRenderableWidget(new WorkstationRecipePageButton(this, this.leftPos + 81, this.topPos + 140, true));
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics guiGraphics, int x, int y) {
        this.renderTooltipOverSlots(guiGraphics, x,  y);
        this.renderTooltipOverHoveredRecipeButton(guiGraphics, x, y);
        this.renderTooltipOverProgressBar(guiGraphics, x, y);
        this.renderTooltipOverStartStopButtons(guiGraphics, x, y);
    }

    private void renderTooltipOverSlots(GuiGraphics guiGraphics, int x, int y) {
        if (!this.menu.getCarried().isEmpty() || this.hoveredSlot == null || !this.hoveredSlot.hasItem() && this.hoveredSlot.index < 66)
            return;
        ItemStack itemstack = this.hoveredSlot.getItem();
        int inputSlotIndex = Math.max(-1, this.hoveredSlot.index - 66);
        List<Component> tooltip = this.getTooltipFromContainerItemAndSlot(itemstack, inputSlotIndex);
        guiGraphics.renderTooltip(this.font, tooltip, itemstack.getTooltipImage(), itemstack, x, y);
    }

    private List<Component> getTooltipFromContainerItemAndSlot(ItemStack itemStack, int inputSlotIndex) {
        List<Component> tooltip = new ArrayList<>();
        this.addItemTooltip(tooltip, itemStack);
        this.addInputSlotTooltip(tooltip, inputSlotIndex);
        return tooltip;
    }

    private void addItemTooltip(List<Component> tooltip, ItemStack itemStack) {
        if (!itemStack.isEmpty())
            tooltip.addAll(this.getTooltipFromContainerItem(itemStack));
    }

    private void addInputSlotTooltip(List<Component> tooltip, int inputSlotIndex) {
        if (inputSlotIndex <= -1 || this.menu.inputSlots.size() <= inputSlotIndex)
            return;
        WorkstationInputSlot slot = this.menu.inputSlots.get(inputSlotIndex);
        slot.addTextToTooltip(tooltip);
    }

    private void renderTooltipOverHoveredRecipeButton(GuiGraphics guiGraphics, int x, int y) {
        for (WorkstationRecipeSelectButton button : this.recipeSelectButtons) {
            if (!button.isActive() || !button.isHovered())
                continue;
            List<Component> buttonTooltip = button.getRecipeTooltip();
            if (!buttonTooltip.isEmpty())
                guiGraphics.renderTooltip(this.font, buttonTooltip, Optional.empty(), x, y);
        }
    }

    private void renderTooltipOverProgressBar(GuiGraphics guiGraphics, int x, int y) {
        if (!this.isHoveringOverProgressBar(x, y) || !this.isCurrentlyCraftingRecipe())
            return;
        MutableComponent timeRemainingComponent = this.createCraftingTimeRemainingComponent();
        guiGraphics.renderTooltip(this.font, timeRemainingComponent, x, y);
    }

    private MutableComponent createCraftingTimeRemainingComponent() {
        int timeRemaining = this.menu.getRemainingCraftingTime();
        MutableComponent craftingTimeComponent = RFEUtils.createTimeComponent(timeRemaining, false);
        return Component.translatable("gui.ritchiesfirearmengine.generic_workstation.crafting_time.remaining", craftingTimeComponent);
    }

    private boolean isHoveringOverProgressBar(int x, int y) {
        int xLocal = x - this.leftPos;
        int yLocal = y - this.topPos;
        return 120 <= xLocal && xLocal < 236 && 131 <= yLocal && yLocal < 136;
    }

    private boolean isCurrentlyCraftingRecipe() { return this.menu.getRemainingCraftingTime() != -1; }

    private void renderTooltipOverStartStopButtons(GuiGraphics guiGraphics, int x, int y) {
        for (WorkstationStartStopButton button : this.startStopButtons) {
            if (button.isHovered())
                button.getHoveredText().ifPresent(text -> guiGraphics.renderTooltip(this.font, text, x, y));
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        AbstractWorkstationRecipe recipe = this.menu.getCurrentWorkstationRecipe().orElse(null);
        boolean hasRecipe = recipe != null;
        this.renderCraftingWindowBackground(guiGraphics, hasRecipe);
        guiGraphics.blit(MENU_TEXTURE, this.leftPos, this.topPos, 0, 0, 0, this.imageWidth, this.imageHeight, 512, 256);
        if (hasRecipe)
            this.renderRecipeInputSlots(guiGraphics, recipe);
        this.renderCraftingProgressBar(guiGraphics);
    }

    protected void renderCraftingWindowBackground(GuiGraphics guiGraphics, boolean hasRecipe) {
        int vOffset = hasRecipe ? 0 : 96;
        guiGraphics.blit(this.backgroundTextureLocation, this.leftPos + 116, this.topPos + 18, 0, vOffset, 160, 96);
    }

    protected ResourceLocation getBackgroundTextureLocation() {
        ResourceLocation blockTextureLocation = this.getBackgroundTextureLocationFromBlock();
        if (isValidTexture(blockTextureLocation))
            return blockTextureLocation;
        return FALLBACK_BG_TEXTURE;
    }

    protected ResourceLocation getBackgroundTextureLocationFromBlock() {
        Block block = this.menu.getWorkstationBlockState().getBlock();
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
        return blockId.withPrefix("textures/gui/rfe_workstation_backgrounds/").withSuffix(".png");
    }

    protected static boolean isValidTexture(ResourceLocation textureLocation) {
        Minecraft mc = Minecraft.getInstance();
        return mc.getResourceManager().getResource(textureLocation).isPresent();
    }

    protected void renderRecipeInputSlots(GuiGraphics guiGraphics, AbstractWorkstationRecipe recipe) {
        List<WorkstationIngredient> ingredients = recipe.getWorkstationIngredients();
        for (WorkstationIngredient ingredient : ingredients) {
            int slotX = this.leftPos + 116 + ingredient.displayX();
            int slotY = this.topPos + 18 + ingredient.displayY();
            guiGraphics.blit(MENU_TEXTURE, slotX, slotY, 0, 18, 238, 18, 18, 512, 256);
        }
    }

    protected void renderCraftingProgressBar(GuiGraphics guiGraphics) {
        float visualProgress = this.menu.getVisualRecipeProgress();
        int barProgress = Mth.floor(visualProgress * 116);
        guiGraphics.blit(MENU_TEXTURE, this.leftPos + 120, this.topPos + 131, 0, 132, 243, 116, 5, 512, 256);
        guiGraphics.blit(MENU_TEXTURE, this.leftPos + 120, this.topPos + 131, 0, 132, 238, barProgress, 5, 512, 256);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        this.renderValidSlotHighlightsAfterHoveredSlotSet(guiGraphics, mouseX, mouseY);
        this.renderTitles(guiGraphics, mouseX, mouseY);
        this.renderCurrentRecipeTextIfPossible(guiGraphics, mouseX, mouseY);
        this.renderRecipePageNumbers(guiGraphics, mouseX, mouseY);
    }

    protected void renderValidSlotHighlightsAfterHoveredSlotSet(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (!this.menu.getCarried().isEmpty()) {
            this.renderValidInputSlotsMatchingItem(guiGraphics, mouseX, mouseY, this.menu.getCarried());
        } else if (this.hoveredSlot instanceof WorkstationInputSlot inputSlot) {
            this.renderValidInventorySlotsMatchingInputSlot(guiGraphics, mouseX, mouseY, inputSlot);
        } else if (this.hoveredSlot != null) {
            ItemStack hoveredItem = this.hoveredSlot.getItem();
            this.renderValidInputSlotsMatchingItem(guiGraphics, mouseX, mouseY, hoveredItem);
        }
    }

    protected void renderValidInventorySlotsMatchingInputSlot(GuiGraphics guiGraphics, int mouseX, int mouseY, WorkstationInputSlot inputSlot) {
        final int VALID_SLOT_COLOR = RFEConfig.CLIENT.workstationScreenValidSlotColor.getAsInt();
        final boolean VALID_SLOT_GRADIENT = RFEConfig.CLIENT.workstationScreenValidSlotGradient.getAsBoolean();
        for (Slot slot : this.menu.slots.subList(0, 66))
            tryHighlightingSlot(guiGraphics, slot, inputSlot::shouldHighlightItem, VALID_SLOT_COLOR, VALID_SLOT_GRADIENT);
    }

    protected void renderValidInputSlotsMatchingItem(GuiGraphics guiGraphics, int mouseX, int mouseY, ItemStack itemStack) {
        if (itemStack.isEmpty())
            return;
        final int VALID_SLOT_COLOR = RFEConfig.CLIENT.workstationScreenValidSlotColor.getAsInt();
        final boolean VALID_SLOT_GRADIENT = RFEConfig.CLIENT.workstationScreenValidSlotGradient.getAsBoolean();
        for (WorkstationInputSlot slot : this.menu.inputSlots) {
            if (slot.shouldHighlightItem(itemStack))
                renderSlotHighlight(guiGraphics, slot, VALID_SLOT_COLOR, VALID_SLOT_GRADIENT);
        }
    }

    private static void tryHighlightingSlot(GuiGraphics guiGraphics, Slot slot, Predicate<ItemStack> test,
                                            int validSlotColor, boolean validSlotGradient) {
        ItemStack slotItem = slot.getItem();
        if (!slotItem.isEmpty() && test.test(slotItem))
            renderSlotHighlight(guiGraphics, slot, validSlotColor, validSlotGradient);
    }

    private static void renderSlotHighlight(GuiGraphics guiGraphics, Slot slot, int validSlotColor, boolean validSlotGradient) {
        int slotX = slot.x;
        int slotY = slot.y;
        if (validSlotGradient) {
            guiGraphics.fillGradient(slotX, slotY, slotX + 16, slotY + 16, 100, 0, validSlotColor);
        } else {
            guiGraphics.fill(slotX, slotY, slotX + 16, slotY + 16, 100, validSlotColor);
        }
    }

    protected void renderTitles(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        Component recipesText = Component.translatable("gui.ritchiesfirearmengine.generic_workstation.recipes");
        Component outputText = Component.translatable("gui.ritchiesfirearmengine.generic_workstation.output");
        guiGraphics.drawString(this.font, this.title, 196 - this.font.width(this.title) / 2, 6, 4210752, false);
        guiGraphics.drawString(this.font, recipesText, 54 - this.font.width(recipesText) / 2, 6, 4210752, false);
        guiGraphics.drawString(this.font, outputText, 336 - this.font.width(outputText) / 2, 6, 4210752, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
    }

    protected void renderCurrentRecipeTextIfPossible(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        Optional<AbstractWorkstationRecipe> recipeOp = this.menu.getCurrentWorkstationRecipe();
        if (recipeOp.isEmpty()) {
            this.hoverCraftingTextTimer = 0;
            return;
        }
        Component itemText = getRecipeOutputName(recipeOp.get());
        this.renderCurrentRecipeText(guiGraphics, itemText, mouseX, mouseY);
    }

    private static Component getRecipeOutputName(AbstractWorkstationRecipe recipe) {
        return recipe.getResultItemRaw().getHoverName();
    }

    protected void renderCurrentRecipeText(GuiGraphics guiGraphics, Component itemText, int mouseX, int mouseY) {
        guiGraphics.enableScissor(this.leftPos + CRAFT_TEXT_MIN_X, this.topPos + CRAFT_TEXT_MIN_Y, this.leftPos + CRAFT_TEXT_MAX_X, this.topPos + CRAFT_TEXT_MAX_Y);
        guiGraphics.pose().pushPose();
        this.updateHoverTimer(itemText, mouseX, mouseY);
        if (this.isRecipeTextHovered(mouseX, mouseY)) {
            this.applyScrollRecipeTextTransform(guiGraphics, itemText);
        } else {
            itemText = this.getShortenedTextWithEllipsis(itemText);
        }
        guiGraphics.drawString(this.font, itemText, CRAFT_TEXT_MIN_X, CRAFT_TEXT_MIN_Y, 0xFFFFFF, false);
        guiGraphics.pose().popPose();
        guiGraphics.disableScissor();
    }

    private boolean isRecipeTextHovered(int mouseX, int mouseY) {
        mouseX = mouseX - this.leftPos;
        mouseY = mouseY - this.topPos;
        return CRAFT_TEXT_MIN_X <= mouseX && mouseX < CRAFT_TEXT_MAX_X && CRAFT_TEXT_MIN_Y <= mouseY && mouseY < CRAFT_TEXT_MAX_Y;
    }

    private int getCraftingTextOversizeLength(Component itemText) {
        return Math.max(0, this.font.width(itemText) - CRAFT_TEXT_FIELD_WIDTH);
    }

    private void applyScrollRecipeTextTransform(GuiGraphics guiGraphics, Component itemText) {
        int oversizeLength = this.getCraftingTextOversizeLength(itemText);
        int textShift = this.getHoverCraftingTextShift(oversizeLength);
        if (textShift > 0)
            guiGraphics.pose().translate(-textShift, 0, 0);
    }

    private void updateHoverTimer(Component itemText, int mouseX, int mouseY) {
        if (this.minecraft == null || !this.isRecipeTextHovered(mouseX, mouseY)) {
            this.hoverCraftingTextTimer = 0;
            return;
        }
        int overSizeLength = this.getCraftingTextOversizeLength(itemText);
        this.hoverCraftingTextTimer += 1.25f * this.minecraft.getTimer().getRealtimeDeltaTicks();
        this.hoverCraftingTextTimer %= (2 * overSizeLength) + 40;
    }

    private int getHoverCraftingTextShift(int oversizeLength) {
        float shift;
        if (this.hoverCraftingTextTimer < oversizeLength + 10) {
            shift = this.hoverCraftingTextTimer;
        } else {
            shift = 2 * oversizeLength + 20 - this.hoverCraftingTextTimer;
        }
        return Mth.floor(Mth.clamp(shift, 0, oversizeLength));
    }

    private Component getShortenedTextWithEllipsis(Component itemText) {
        int overSizeLength = this.getCraftingTextOversizeLength(itemText);
        if (overSizeLength <= 0)
            return itemText;
        FormattedText modifiedText = this.font.substrByWidth(itemText, CRAFT_TEXT_FIELD_WIDTH - 6);
        MutableComponent shortenedComponent = Component.literal(modifiedText.getString());
        shortenedComponent.append(CommonComponents.ELLIPSIS);
        return shortenedComponent;
    }

    private void renderRecipePageNumbers(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        Component text = Component.literal(String.format("%d/%d", this.currentPage + 1, this.availablePages));
        guiGraphics.drawString(this.font, text, 53 - this.font.width(text) / 2, 143, 0xFFFFFF, false);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.canSearchBoxConsumeKeyPress(keyCode, scanCode, modifiers))
            return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean canSearchBoxConsumeKeyPress(int keyCode, int scanCode, int modifiers) {
        if (this.searchBox == null)
            return false;
        if (this.searchBox.keyPressed(keyCode, scanCode, modifiers))
            return true;
        return this.searchBox.isFocused() && this.searchBox.isVisible() && keyCode != 256;
    }

    private void updateRecipeButtonsOutsideOfSearchBox() {
        String searchValue = this.getSearchBoxValue();
        this.updateRecipeButtonsFromSearchValue(searchValue);
    }

    private void updateRecipeButtonsFromSearchBox(String searchValue) {
        if (searchValue.equals(this.lastSearch))
            return;
        this.updateRecipeButtonsFromSearchValue(searchValue);
        this.lastSearch = searchValue;
    }

    private void updateRecipeButtonsFromSearchValue(String searchValue) {
        List<RecipeHolder<? extends AbstractWorkstationRecipe>> availableRecipes = new ArrayList<>(this.menu.getAvailableRecipes());
        this.filterRecipesBySearch(availableRecipes, searchValue);
        this.updateRecipeButtonsWithRecipes(availableRecipes);
    }

    private void filterRecipesBySearch(List<RecipeHolder<? extends AbstractWorkstationRecipe>> recipes, String searchValue) {
        if (searchValue.isEmpty())
            return;
        ClientPacketListener connection = this.minecraft.getConnection();
        if (connection == null)
            return;
        ObjectOpenHashSet<RecipeHolder<?>> searchResults = this.getSearchResultRecipeSet(connection, searchValue);
        recipes.removeIf(Predicate.not(searchResults::contains));
    }

    private ObjectOpenHashSet<RecipeHolder<?>> getSearchResultRecipeSet(ClientPacketListener connection, String searchValue) {
        String sanitizedSearch = searchValue.toLowerCase(Locale.ROOT);
        List<RecipeCollection> recipeCollections = connection.searchTrees().recipes().search(sanitizedSearch);
        ObjectOpenHashSet<RecipeHolder<?>> results = new ObjectOpenHashSet<>();
        for (RecipeCollection recipeCollection : recipeCollections)
            results.addAll(recipeCollection.getRecipes());
        return results;
    }

    private void updateRecipeButtonsWithRecipes(List<RecipeHolder<? extends AbstractWorkstationRecipe>> recipes) {
        this.setAvailablePagesFromRecipeCountAndClampCurrentPage(recipes);
        int startingIndex = this.currentPage * 25;
        int endingIndex = Math.min(startingIndex + 25, recipes.size());
        int hideButtonIndex = endingIndex - startingIndex;
        this.setButtonsForAvailableRecipes(recipes, startingIndex, endingIndex);
        this.hideExtraRecipeButtons(hideButtonIndex);
    }

    private void setButtonsForAvailableRecipes(List<RecipeHolder<? extends AbstractWorkstationRecipe>> recipes,
                                               int startingIndex, int endingIndex) {
        for (int recipeIndex = startingIndex; recipeIndex < endingIndex; ++recipeIndex) {
            RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder = recipes.get(recipeIndex);
            int buttonIndex = recipeIndex - startingIndex;
            WorkstationRecipeSelectButton button = this.recipeSelectButtons.get(buttonIndex);
            activateRecipeSelectButtonAndSetRecipe(button, recipeHolder);
        }
    }

    private static void activateRecipeSelectButtonAndSetRecipe(WorkstationRecipeSelectButton button,
                                                               RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder) {
        button.active = true;
        button.visible = true;
        button.setButtonRecipe(recipeHolder);
    }

    private void hideExtraRecipeButtons(int hideIndex) {
        for (int i = hideIndex; i < 25; ++i) {
            WorkstationRecipeSelectButton button = this.recipeSelectButtons.get(i);
            hideRecipeButton(button);
        }
    }

    private static void hideRecipeButton(WorkstationRecipeSelectButton button) {
        button.active = false;
        button.visible = false;
        button.setButtonRecipe(null);
    }

    private void setAvailablePagesFromRecipeCountAndClampCurrentPage(List<RecipeHolder<? extends AbstractWorkstationRecipe>> recipes) {
        this.availablePages = Math.max(1, Math.ceilDiv(recipes.size(), 25));
        if (this.currentPageIsOutOfBounds())
            this.currentPage = 0;
    }

    private boolean currentPageIsOutOfBounds() { return this.currentPage < 0 || this.availablePages <= this.currentPage; }

    public boolean canPageForward() { return this.currentPage < this.availablePages - 1; }
    public boolean canPageBack() { return this.currentPage > 0; }

    public void tryRecipePageForward() {
        int oldPage = this.currentPage;
        if (this.currentPageIsOutOfBounds()) {
            this.currentPage = 0;
        } else if (this.currentPage < this.availablePages - 1) {
            ++this.currentPage;
        }
        if (oldPage != this.currentPage)
            this.updateRecipeButtonsOutsideOfSearchBox();
    }

    public void tryRecipePageBack() {
        int oldPage = this.currentPage;
        if (this.currentPageIsOutOfBounds()) {
            this.currentPage = 0;
        } else if (this.currentPage > 0) {
            --this.currentPage;
        }
        if (oldPage != this.currentPage)
            this.updateRecipeButtonsOutsideOfSearchBox();
    }

    @Override
    public void recipesUpdated() {
        this.menu.refreshRecipeSlots();
        this.updateRecipeButtonsOutsideOfSearchBox();
    }

    @Override
    protected void containerTick() {
        this.menu.refreshRecipeChangesFromBlockEntityIfAble();
    }

}
