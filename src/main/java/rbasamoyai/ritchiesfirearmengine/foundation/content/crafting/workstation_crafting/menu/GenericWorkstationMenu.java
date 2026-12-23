package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.AbstractWorkstationBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.IWorkstationBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.WorkstationIngredient;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationMenus;
import rbasamoyai.ritchiesfirearmengine.foundation.index.FoundationRecipeTypes;
import rbasamoyai.ritchiesfirearmengine.network.RFENetwork;
import rbasamoyai.ritchiesfirearmengine.network.ServerboundSetWorkstationRecipePacket;
import rbasamoyai.ritchiesfirearmengine.network.ServerboundSetWorkstationRunningPacket;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;

public class GenericWorkstationMenu extends AbstractContainerMenu {

    public static final int MIN_SLOT_X = 0;
    public static final int MIN_SLOT_Y = 0;
    public static final int MAX_SLOT_X = MIN_SLOT_X + 141;
    public static final int MAX_SLOT_Y = MIN_SLOT_Y + 77;

    public static GenericWorkstationMenu client(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        final Level level = inventory.player.level();
        final BlockPos blockPos = BlockPos.STREAM_CODEC.decode(buf);
        final RecipeType<? extends AbstractWorkstationRecipe> recipeType = readRecipeTypeFromBuf(buf);
        final RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder = readOptionalRecipeHolderFromBuf(level, recipeType, buf);
        return new GenericWorkstationMenu(FoundationMenus.GENERIC_WORKSTATION.get(), containerId, inventory, inventory.player,
                ContainerLevelAccess.create(inventory.player.level(), blockPos), new SimpleContainer(94),
                new SimpleContainerData(4), recipeType, recipeHolder);
    }

    public static <BLOCK extends Block & IWorkstationBlock<?, ?>> void writeExtraDataToBuf(
            BLOCK workstationBlock, BlockPos pos, @Nullable RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder, RegistryFriendlyByteBuf buf) {
        BlockPos.STREAM_CODEC.encode(buf, pos);
        writeRecipeTypeToBuf(workstationBlock.recipeType(), buf);
        writeOptionalRecipeToBuf(recipeHolder, buf);
    }

    private static void writeRecipeTypeToBuf(RecipeType<? extends AbstractWorkstationRecipe> recipeType, RegistryFriendlyByteBuf buf) {
        Registry<RecipeType<?>> reg = buf.registryAccess().registryOrThrow(Registries.RECIPE_TYPE);
        ResourceLocation recipeTypeLoc = reg.getKey(recipeType);
        if (recipeTypeLoc == null)
            throw new IllegalStateException("Attempted to write unregistered recipe type to workstation menu data");
        buf.writeResourceLocation(recipeTypeLoc);
    }

    private static void writeOptionalRecipeToBuf(@Nullable RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder, RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(recipeHolder != null);
        if (recipeHolder != null)
            buf.writeResourceLocation(recipeHolder.id());
    }

    @SuppressWarnings("unchecked")
    private static RecipeType<? extends AbstractWorkstationRecipe> readRecipeTypeFromBuf(RegistryFriendlyByteBuf buf) {
        final ResourceLocation typeLoc = buf.readResourceLocation();
        RecipeType<?> recipeType = buf.registryAccess().registry(Registries.RECIPE_TYPE)
                .flatMap(reg -> reg.getOptional(typeLoc))
                .orElse(FoundationRecipeTypes.ASSEMBLY_WORKBENCH.get());
        return (RecipeType<? extends AbstractWorkstationRecipe>) recipeType;
    }

    @SuppressWarnings("unchecked")
    private static RecipeHolder<? extends AbstractWorkstationRecipe> readOptionalRecipeHolderFromBuf(
            Level level, RecipeType<? extends AbstractWorkstationRecipe> recipeType, RegistryFriendlyByteBuf buf) {
        if (!buf.readBoolean())
            return null;
        final ResourceLocation holderLoc = buf.readResourceLocation();
        final RecipeHolder<?> recipeHolder = level.getRecipeManager().byKey(holderLoc).orElse(null);
        if (recipeHolder == null || recipeHolder.value().getType() != recipeType)
            return null;
        return (RecipeHolder<? extends AbstractWorkstationRecipe>) recipeHolder;
    }

    public static GenericWorkstationMenu server(int containerId, Inventory inventory, ContainerLevelAccess access,
                                                Container workstationContainer, ContainerData workstationContainerData,
                                                RecipeType<? extends AbstractWorkstationRecipe> recipeType,
                                                @Nullable RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder) {
        return new GenericWorkstationMenu(FoundationMenus.GENERIC_WORKSTATION.get(), containerId, inventory,
                inventory.player, access, workstationContainer, workstationContainerData, recipeType, recipeHolder);
    }

    private final ContainerLevelAccess access;
    private final Container workstationContainer;
    private final ContainerData workstationContainerData;
    final List<WorkstationInputSlot> inputSlots = new ArrayList<>(64);
    private final Player player;
    private final RecipeType<? extends AbstractWorkstationRecipe> recipeType;
    private final List<RecipeHolder<? extends AbstractWorkstationRecipe>> availableRecipes = new ArrayList<>();

    @Nullable
    private RecipeHolder<? extends AbstractWorkstationRecipe> currentRecipeHolder;

    protected GenericWorkstationMenu(MenuType<? extends GenericWorkstationMenu> type, int containerId, Inventory inventory,
                                     Player player, ContainerLevelAccess access, Container workstationContainer,
                                     ContainerData workstationContainerData,
                                     RecipeType<? extends AbstractWorkstationRecipe> recipeType,
                                     RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder) {
        super(type, containerId);
        this.access = access;
        this.workstationContainer = workstationContainer;
        this.workstationContainerData = workstationContainerData;
        this.player = player;
        this.recipeType = recipeType;
        this.currentRecipeHolder = recipeHolder;

        this.addDataSlots(this.workstationContainerData);
        this.initInventorySlots(inventory);
        this.initResultSlots();
        this.initInputSlots();
        this.refreshInputSlotsFromRecipe();
        this.refreshAvailableRecipes();
    }

    protected void initInventorySlots(Inventory inventory) {
        for (int rowIdx = 0; rowIdx < 3; rowIdx++) {
            for (int colIdx = 0; colIdx < 9; colIdx++)
                this.addSlot(new Slot(inventory, colIdx + rowIdx * 9 + 9, 116 + colIdx * 18, 156 + rowIdx * 18));
        }
        for (int hotbarIdx = 0; hotbarIdx < 9; hotbarIdx++)
            this.addSlot(new Slot(inventory, hotbarIdx, 116 + hotbarIdx * 18, 214));
    }

    protected void initResultSlots() {
        for (int rowIdx = 0; rowIdx < 6; ++rowIdx) {
            for (int colIdx = 0; colIdx < 5; ++colIdx)
                this.addSlot(new WorkstationResultSlot(this, this.workstationContainer, 64 + colIdx + rowIdx * 5, 292 + colIdx * 18, 18 + rowIdx * 18));
        }
    }

    protected void initInputSlots() {
        for (int i = 0; i < 64; ++i) {
            WorkstationInputSlot slot = new WorkstationInputSlot(this.workstationContainer, i, 117, 19);
            this.addSlot(slot);
            this.inputSlots.add(slot);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem())
            return ItemStack.EMPTY;
        ItemStack moveStack = slot.getItem();
        ItemStack returnStack = moveStack.copy();
        if (!this.tryQuickMoveStackToSlots(moveStack, index))
            return ItemStack.EMPTY;
        setSlotFromMoveStack(slot, moveStack);
        if (moveStack.getCount() == returnStack.getCount())
            return ItemStack.EMPTY;
        slot.onTake(player, returnStack);
        return returnStack;
    }

    private boolean tryQuickMoveStackToSlots(ItemStack moveStack, int sourceIndex) {
        if (sourceIndex < 36) {
            return this.tryQuickMoveInventorySlotIntoInput(moveStack);
        } else {
            return this.tryQuickMoveWorkstationSlotIntoInventory(moveStack);
        }
    }

    private boolean tryQuickMoveInventorySlotIntoInput(ItemStack moveStack) {
        int slotsActive = this.getActiveInputSlotCount();
        return this.moveItemStackTo(moveStack, 66, 66 + slotsActive, false);
    }

    private boolean tryQuickMoveWorkstationSlotIntoInventory(ItemStack moveStack) {
        return this.moveItemStackTo(moveStack, 0, 36, true);
    }

    private static void setSlotFromMoveStack(Slot slot, ItemStack moveStack) {
        if (moveStack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return !this.getWorkstationBlockState().isAir() && this.workstationContainer.stillValid(player);
    }

    protected BlockState getWorkstationBlockState() {
        return this.access.evaluate(Level::getBlockState).orElse(Blocks.AIR.defaultBlockState());
    }

    protected RecipeType<? extends AbstractWorkstationRecipe> getRecipeType() { return this.recipeType; }

    public void refreshAvailableRecipes() {
        this.availableRecipes.clear();
        if (!this.canBuildRecipes())
            return;
        this.access.execute((level, pos) -> this.addRecipesFromLevelRecipeManager(level));
    }

    private boolean canBuildRecipes() {
        return this.access.evaluate((level, pos) -> level.isClientSide).orElse(false);
    }

    private void addRecipesFromLevelRecipeManager(Level level) {
        RecipeManager recipeManager = level.getRecipeManager();
        List<? extends RecipeHolder<? extends AbstractWorkstationRecipe>> recipes = recipeManager.getAllRecipesFor(this.recipeType);
        this.availableRecipes.addAll(recipes);
    }

    public List<RecipeHolder<? extends AbstractWorkstationRecipe>> getAvailableRecipes() { return this.availableRecipes; }

    public void refreshInputSlotsFromRecipe() {
        Optional<AbstractWorkstationRecipe> recipeOp = this.getCurrentWorkstationRecipe();
        if (recipeOp.isPresent()) {
            this.setInputSlotsFromRecipeAndReturnItems(recipeOp.get());
        } else {
            this.deactivateInputSlotsAndReturnItems(0);
        }
    }

    public Optional<? extends RecipeHolder<? extends AbstractWorkstationRecipe>> getCurrentWorkstationRecipeHolder() {
        return Optional.ofNullable(this.currentRecipeHolder);
    }

    public Optional<AbstractWorkstationRecipe> getCurrentWorkstationRecipe() {
        return this.getCurrentWorkstationRecipeHolder().map(RecipeHolder::value);
    }

    private Optional<AbstractWorkstationBlockEntity> getWorkstationBlockEntity(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof AbstractWorkstationBlockEntity workstation
                ? Optional.ofNullable(workstation.getControllerBlockEntity()) : Optional.empty();
    }

    private Optional<AbstractWorkstationBlockEntity> getOptionalWorkstationBlockEntity() {
        return this.access.evaluate(this::getWorkstationBlockEntity, Optional.empty());
    }

    private int getActiveInputSlotCount() {
        return this.getCurrentWorkstationRecipe()
                .map(AbstractWorkstationRecipe::getWorkstationIngredients)
                .map(List::size).orElse(0);
    }

    protected void setInputSlotsFromRecipeAndReturnItems(AbstractWorkstationRecipe recipe) {
        List<WorkstationIngredient> ingredients = recipe.getWorkstationIngredients();
        this.setInputSlotsFromRecipeIngredients(ingredients);
        this.deactivateInputSlotsAndReturnItems(ingredients.size());
    }

    protected void setInputSlotsFromRecipeIngredients(List<WorkstationIngredient> ingredients) {
        for (ListIterator<WorkstationIngredient> iter = ingredients.listIterator(); iter.hasNext(); ) {
            int index = iter.nextIndex();
            if (this.inputSlots.size() <= index)
                return;
            WorkstationInputSlot slot = this.inputSlots.get(index);
            WorkstationIngredient ingredient = iter.next();
            slot.configureFromIngredient(ingredient);
        }
    }

    protected void deactivateInputSlotsAndReturnItems(int startingSlot) {
        if (startingSlot < 0 || this.inputSlots.size() <= startingSlot)
            return;
        for (ListIterator<WorkstationInputSlot> iter = this.inputSlots.listIterator(startingSlot); iter.hasNext(); ) {
            WorkstationInputSlot slot = iter.next();
            ItemStack item = slot.getItem();
            this.returnItemsOnSlotDeactivation(item);
            slot.resetSlot();
        }
    }

    protected void returnItemsOnSlotDeactivation(ItemStack itemStack) {
        if (!this.player.addItem(itemStack))
            this.player.drop(itemStack, false);
    }

    protected int getRecipeProgress() { return this.workstationContainerData.get(0); }
    protected int getCraftingTime() { return this.workstationContainerData.get(1); }
    protected int getRemainingCraftingTime() { return this.workstationContainerData.get(2); }
    protected boolean isCraftingRecipe() { return this.workstationContainerData.get(3) == 1; }

    public float getVisualRecipeProgress() {
        int craftingTime = this.getCraftingTime();
        if (craftingTime < 0)
            return 0;
        if (craftingTime == 0)
            return 1;
        int recipeProgress = this.getRecipeProgress();
        return Math.max(0, (float) recipeProgress / craftingTime);
    }

    private boolean isOnClient() {
        return this.access.evaluate((level, pos) -> level.isClientSide).orElse(false);
    }

    public void requestToSetRecipeOnClient(@Nullable RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder) {
        if (this.isOnClient())
            RFENetwork.sendToServer(ServerboundSetWorkstationRecipePacket.fromRecipeHolder(recipeHolder));
    }

    public void setCurrentRecipeOnServer(@Nullable ResourceLocation recipeId) {
        this.getOptionalWorkstationBlockEntity()
                .ifPresent(be -> be.setCurrentRecipeAndResetCraftingProgress(recipeId));
        this.refreshRecipeChangesFromBlockEntityIfAble();
    }

    public void refreshRecipeChangesFromBlockEntityIfAble() {
        RecipeHolder<? extends AbstractWorkstationRecipe> worldRecipeHolder = this.getWorldRecipeHolder().orElse(null);
        if (this.worldRecipeMatchesCurrentRecipe(worldRecipeHolder))
            return;
        this.currentRecipeHolder = worldRecipeHolder;
        this.refreshInputSlotsFromRecipe();
    }

    private Optional<? extends RecipeHolder<? extends AbstractWorkstationRecipe>> getWorldRecipeHolder() {
        return this.getOptionalWorkstationBlockEntity()
                .flatMap(AbstractWorkstationBlockEntity::getCurrentRecipeHolder);
    }

    private boolean worldRecipeMatchesCurrentRecipe(@Nullable RecipeHolder<?> worldRecipeHolder) {
        if (worldRecipeHolder == null) {
            return this.currentRecipeHolder == null;
        } else {
            return worldRecipeHolder.equals(this.currentRecipeHolder);
        }
    }

    public void refreshRecipeSlots() {
        this.refreshAvailableRecipes();
        this.refreshInputSlotsFromRecipe();
    }

    public void requestToSetWorkstationRunningOnClient(boolean start) {
        if (this.isOnClient())
            RFENetwork.sendToServer(new ServerboundSetWorkstationRunningPacket(start));
    }

    public void setWorkstationRunningOnServer(boolean start) {
        this.getOptionalWorkstationBlockEntity()
                .ifPresent(be -> be.setRunningStatusAndClearCraftingIfStopped(start));
        this.refreshRecipeChangesFromBlockEntityIfAble();
    }

}
