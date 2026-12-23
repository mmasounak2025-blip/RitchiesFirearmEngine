package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public abstract class AbstractMultiblockWorkstationBlockEntity extends AbstractWorkstationBlockEntity {

    protected @Nullable BlockPos controllerPos = null;

    protected AbstractMultiblockWorkstationBlockEntity(BlockEntityType<? extends AbstractMultiblockWorkstationBlockEntity> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override public boolean isController() { return this.controllerPos == null; }

    @Override
    protected boolean isControllerData(CompoundTag tag, HolderLookup.Provider registries) {
        return !tag.contains("ControllerPos");
    }

    @Nullable public BlockPos getControllerPos() { return this.controllerPos; }
    public void setControllerPos(@Nullable BlockPos controllerPos) { this.controllerPos = controllerPos; }

    @Nullable
    @Override
    public AbstractMultiblockWorkstationBlockEntity getControllerBlockEntity() {
        if (this.level == null || this.controllerPos == null)
            return this;
        return this.level.getBlockEntity(this.controllerPos) instanceof AbstractMultiblockWorkstationBlockEntity controller
                && controller.getType() == this.getType() ? controller : null;
    }

    @Override
    protected void writeControlledSaveData(CompoundTag tag, HolderLookup.Provider registries) {
        super.writeControlledSaveData(tag, registries);
        this.writeControllerPosToSaveData(tag);
    }

    @Override
    protected void loadControlledSaveData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadControlledSaveData(tag, registries);
        this.loadControllerPosFromSaveData(tag);
    }

    protected void writeControllerPosToSaveData(CompoundTag tag) {
        if (this.controllerPos == null)
            return;
        Tag posTag = NbtUtils.writeBlockPos(this.controllerPos);
        tag.put("ControllerPos", posTag);
    }

    protected void loadControllerPosFromSaveData(CompoundTag tag) {
        Optional<BlockPos> controllerPosOptional = NbtUtils.readBlockPos(tag, "ControllerPos");
        controllerPosOptional.ifPresent(blockPos -> this.controllerPos = blockPos);
    }

}
