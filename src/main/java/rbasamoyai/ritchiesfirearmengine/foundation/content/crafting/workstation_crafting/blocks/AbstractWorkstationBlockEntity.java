package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.WorkstationIngredient;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.WorkstationInput;
import rbasamoyai.ritchiesfirearmengine.utils.RFEItemUtils;
import rbasamoyai.ritchiesfirearmengine.utils.RFEUtils;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public abstract class AbstractWorkstationBlockEntity extends BlockEntity implements Container {

    protected NonNullList<ItemStack> items = NonNullList.withSize(94, ItemStack.EMPTY);
    protected boolean isCraftingRecipe;
    protected int recipeProgress;
    protected @Nullable ResourceLocation currentRecipeId;

    public AbstractWorkstationBlockEntity(BlockEntityType<? extends AbstractWorkstationBlockEntity> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    protected abstract RecipeType<? extends AbstractWorkstationRecipe> getRecipeType();

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.isController()) {
            this.writeControllerSaveData(tag, registries);
        } else {
            this.writeControlledSaveData(tag, registries);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (this.isControllerData(tag, registries)) {
            this.loadControllerSaveData(tag, registries);
        } else {
            this.loadControlledSaveData(tag, registries);
        }
    }

    protected void writeControllerSaveData(CompoundTag tag, HolderLookup.Provider registries) {
        this.writeItemsToSaveData(tag, registries);
        this.writeCraftingStateToSaveData(tag, registries);
    }

    protected void loadControllerSaveData(CompoundTag tag, HolderLookup.Provider registries) {
        this.loadItemsFromSaveData(tag, registries);
        if (!this.tryLoadingCraftingStateFromSaveData(tag, registries))
            this.clearCraftingStateAndStop();
    }

    protected void writeItemsToSaveData(CompoundTag tag, HolderLookup.Provider registries) {
        ContainerHelper.saveAllItems(tag, this.items, registries);
    }

    protected void loadItemsFromSaveData(CompoundTag tag, HolderLookup.Provider registries) {
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
    }

    protected void writeCraftingStateToSaveData(CompoundTag tag, HolderLookup.Provider registries) {
        if (this.isCraftingRecipe)
            tag.putBoolean("IsCraftingRecipe", true);
        if (this.currentRecipeId != null) {
            tag.putString("Recipe", this.currentRecipeId.toString());
            tag.putInt("RecipeProgress", Math.max(this.recipeProgress, 0));
        }
    }

    protected boolean tryLoadingCraftingStateFromSaveData(CompoundTag tag, HolderLookup.Provider registries) {
        if (!tag.contains("Recipe", Tag.TAG_STRING))
            return false;
        this.currentRecipeId = ResourceLocation.tryParse(tag.getString("Recipe"));
        this.isCraftingRecipe = tag.contains("IsCraftingRecipe");
        this.recipeProgress = Math.max(0, tag.getInt("RecipeProgress"));
        return true;
    }

    protected void writeControlledSaveData(CompoundTag tag, HolderLookup.Provider registries) {
    }

    protected void loadControlledSaveData(CompoundTag tag, HolderLookup.Provider registries) {
        this.items.clear();
        this.clearCraftingStateAndStop();
    }

    protected void clearCraftingStateAndStop() {
        this.currentRecipeId = null;
        this.isCraftingRecipe = false;
        this.recipeProgress = 0;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    protected void sendData() {
        if (this.level instanceof ServerLevel slevel)
            slevel.getChunkSource().blockChanged(this.worldPosition);
    }

    public boolean isController() { return true; }

    protected boolean isControllerData(CompoundTag tag, HolderLookup.Provider registries) { return true; }

    @Nullable public AbstractWorkstationBlockEntity getControllerBlockEntity() { return this; }

    public void tick() {
        if (this.level.isClientSide || !this.isController()) {
            return;
        }
        this.tickRecipe();
    }

    protected void tickRecipe() {
        this.getCurrentRecipe()
                .filter(this::recipeMatchesInput)
                .filter(this::canInsertRecipeResultIntoOutputStorage)
                .ifPresentOrElse(this::advanceRecipeProgress, this::resetCraftingProgress);
        if (this.isCraftingRecipe)
            this.setChanged();
    }

    protected void resetCraftingProgress() {
        boolean refresh = this.isCraftingRecipe;
        this.recipeProgress = 0;
        this.isCraftingRecipe = false; // TODO automation
        if (refresh)
            this.setChanged();
    }

    protected void advanceRecipeProgress(AbstractWorkstationRecipe recipe) {
        if (!this.isCraftingRecipe)
            return;
        ++this.recipeProgress;
        if (this.recipeProgress >= recipe.getCraftingTime()) {
            this.assembleRecipeAndModifyItemStorage(recipe);
            this.resetCraftingProgress();
        }
    }

    protected boolean recipeMatchesInput(AbstractWorkstationRecipe recipe) {
        WorkstationInput input = this.createCraftingInputView();
        return recipe.matches(input, this.level);
    }

    protected boolean canInsertRecipeResultIntoOutputStorage(AbstractWorkstationRecipe recipe) {
        ItemStack output = this.createAssembledOutputItemStack(recipe);
        return this.canInsertItemIntoOutputStorage(output);
    }

    protected boolean canInsertItemIntoOutputStorage(ItemStack itemStack) {
        if (itemStack.isEmpty())
            return false;
        int count = itemStack.getCount();
        for (int i = 64; i < 94 && count > 0; ++i) {
            ItemStack outputStack = this.items.get(i);
            count -= RFEItemUtils.countAddableItems(outputStack, itemStack, count);
        }
        return count <= 0;
    }

    protected void assembleRecipeAndModifyItemStorage(AbstractWorkstationRecipe recipe) {
        ItemStack resultStack = this.createAssembledOutputItemStack(recipe);
        this.addItemStackToOutput(resultStack);
        this.consumeRecipeInputsOnFinish(recipe);
    }

    protected ItemStack createAssembledOutputItemStack(AbstractWorkstationRecipe recipe) {
        WorkstationInput input = this.createCraftingInputView();
        RegistryAccess registryAccess = this.level.registryAccess();
        return recipe.assemble(input, registryAccess);
    }

    protected WorkstationInput createCraftingInputView() { return new WorkstationInput(this.items.subList(0, 64)); }

    protected void addItemStackToOutput(ItemStack itemStack) {
        for (int i = 64; i < 94 && !itemStack.isEmpty(); ++i) {
            ItemStack outputStack = this.items.get(i);
            int addCount = RFEItemUtils.countAddableItems(outputStack, itemStack, itemStack.getCount());
            if (addCount <= 0)
                continue;
            this.insertItemIntoSlot(outputStack, itemStack, i, addCount);
            itemStack.shrink(addCount);
        }
    }

    private void insertItemIntoSlot(ItemStack destinationStack, ItemStack insertStack, int slotIndex, int addCount) {
        if (destinationStack.isEmpty()) {
            ItemStack copy = insertStack.copyWithCount(addCount);
            this.items.set(slotIndex, copy);
        } else {
            destinationStack.grow(addCount);
        }
    }

    protected void consumeRecipeInputsOnFinish(AbstractWorkstationRecipe recipe) {
        Iterator<WorkstationIngredient> ingredientIterator = createRecipeIngredientsIterator(recipe);
        Iterator<ItemStack> inputStacksIterator = this.createInputStacksIteratorForRecipe(recipe);
        while (ingredientIterator.hasNext() && inputStacksIterator.hasNext()) {
            WorkstationIngredient ingredient = ingredientIterator.next();
            ItemStack inputStack = inputStacksIterator.next();
            consumeSingleIngredientInput(ingredient, inputStack);
        }
    }

    private static void consumeSingleIngredientInput(WorkstationIngredient ingredient, ItemStack inputStack) {
        if (!ingredient.catalyst())
            inputStack.shrink(ingredient.consumedCount());
    }

    private static Iterator<WorkstationIngredient> createRecipeIngredientsIterator(AbstractWorkstationRecipe recipe) {
        List<WorkstationIngredient> ingredients = recipe.getWorkstationIngredients();
        return ingredients.iterator();
    }

    private Iterator<ItemStack> createInputStacksIteratorForRecipe(AbstractWorkstationRecipe recipe) {
        List<WorkstationIngredient> ingredients = recipe.getWorkstationIngredients();
        int recipeIngredientCount = Math.min(ingredients.size(), 64);
        List<ItemStack> inputStacks = this.items.subList(0, recipeIngredientCount);
        return inputStacks.iterator();
    }

    public int getRecipeProgress() { return this.recipeProgress; }

    public int getRecipeCraftingTime() {
        return this.getCurrentRecipe().map(AbstractWorkstationRecipe::getCraftingTime).orElse(-1);
    }

    public int getRemainingCraftingTime() {
        int recipeProgress = this.getRecipeProgress();
        int recipeCraftingTime = this.getRecipeCraftingTime();
        if (!this.isCraftingRecipe && recipeProgress <= 0 || recipeCraftingTime < 0)
            return -1;
        int timeRemaining = recipeCraftingTime - recipeProgress;
        return Math.max(timeRemaining, 0);
    }

    public boolean isCraftingRecipe() { return this.isCraftingRecipe; }

    public void setCurrentRecipe(@Nullable ResourceLocation recipeId) { this.currentRecipeId = recipeId; }
    public @Nullable ResourceLocation getCurrentRecipeId() { return this.currentRecipeId; }

    public void setCurrentRecipeAndResetCraftingProgress(@Nullable ResourceLocation recipeId) {
        this.setCurrentRecipe(recipeId);
        this.resetCraftingProgress();
        this.setChanged();
        this.sendData();
    }

    public Optional<? extends RecipeHolder<? extends AbstractWorkstationRecipe>> getCurrentRecipeHolder() {
        if (this.currentRecipeId == null)
            return Optional.empty();
        RecipeManager manager = this.level.getRecipeManager();
        RecipeType<? extends AbstractWorkstationRecipe> type = this.getRecipeType();
        return RFEUtils.getTypedRecipeByKey(manager, type, this.currentRecipeId);
    }

    public Optional<AbstractWorkstationRecipe> getCurrentRecipe() {
        return this.getCurrentRecipeHolder().map(RecipeHolder::value);
    }

    public void setRunningStatusAndClearCraftingIfStopped(boolean start) {
        if (start) {
            this.isCraftingRecipe = this.canCraftItemRightNow();
        } else {
            this.pauseStopOrClearRecipe();
        }
        this.setChanged();
        this.sendData();
    }

    public boolean canCraftItemRightNow() {
        return this.getCurrentRecipe().map(this::recipeMatchesInput).orElse(false);
    }

    private void pauseStopOrClearRecipe() {
        boolean canCraft = this.canCraftItemRightNow();
        boolean oldIsCraftingRecipe = this.isCraftingRecipe;
        if (!oldIsCraftingRecipe && this.recipeProgress > 0) {
            this.resetCraftingProgress();
        } else if (!canCraft || !oldIsCraftingRecipe) {
            this.clearCraftingStateAndStop();
        } else {
            this.isCraftingRecipe = false;
        }
    }

    @Override public int getContainerSize() { return 94; }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty())
                return false;
        }
        return true;
    }

    @Override public ItemStack getItem(int slot) { return this.items.get(slot); }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack itemstack = ContainerHelper.removeItem(this.items, slot, amount);
        if (!itemstack.isEmpty())
            this.setChanged();
        return itemstack;
    }

    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(this.items, slot); }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        int maxSize = this.getMaxStackSize(stack);
        stack.limitSize(maxSize);
        this.setChanged();
    }

    @Override public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }

    @Override public void clearContent() { this.items.clear(); }

}
