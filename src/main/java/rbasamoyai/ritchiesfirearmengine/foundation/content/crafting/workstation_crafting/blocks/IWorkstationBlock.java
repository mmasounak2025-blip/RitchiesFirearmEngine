package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu.GenericWorkstationMenu;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu.WorkstationContainerDataWrapper;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe.AbstractWorkstationRecipe;

import java.util.Optional;
import java.util.function.Consumer;

public interface IWorkstationBlock<WBE extends AbstractWorkstationBlockEntity, RECIPE extends AbstractWorkstationRecipe> extends EntityBlock {

    BlockEntityType<WBE> blockEntityType();

    RecipeType<RECIPE> recipeType();

    Component workstationMenuTitle();

    @Override
    default @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.blockEntityType().create(pos, state);
    }

    @Override
    default @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, this.blockEntityType(), IWorkstationBlock::serverTicker);
    }

    @Nullable
    static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(
            BlockEntityType<A> serverType, BlockEntityType<E> clientType, BlockEntityTicker<? super E> ticker
    ) {
        return clientType == serverType ? (BlockEntityTicker<A>)ticker : null;
    }

    static void serverTicker(Level level, BlockPos pos, BlockState state, AbstractWorkstationBlockEntity blockEntity) {
        blockEntity.tick();
    }

    default void executeIfBlockEntityPresent(Level level, BlockPos pos, Consumer<WBE> cons) {
        this.getBlockEntityOptional(level, pos)
                .ifPresent(cons);
    }

    @SuppressWarnings("unchecked")
    default Optional<WBE> getBlockEntityOptional(Level level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null || blockEntity.getType() != this.blockEntityType())
            return Optional.empty();
        return Optional.of((WBE) blockEntity);
    }

    default Optional<AbstractWorkstationBlockEntity> getControllerBlockEntityOptional(Level level, BlockPos pos) {
        return this.getBlockEntityOptional(level, pos)
                .map(WBE::getControllerBlockEntity);
    }

    default InteractionResult openMenuOnUseWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        final RecipeHolder<? extends AbstractWorkstationRecipe> recipeHolder = this.getControllerBlockEntityOptional(level, pos)
                .flatMap(AbstractWorkstationBlockEntity::getCurrentRecipeHolder).orElse(null);
        if (player instanceof ServerPlayer splayer)
            splayer.openMenu(state.getMenuProvider(level, pos), buf ->
                    GenericWorkstationMenu.writeExtraDataToBuf((Block & IWorkstationBlock<?, ?>) this, pos, recipeHolder, buf));
        return InteractionResult.CONSUME;
    }

    default @Nullable MenuProvider getGenericWorkstationMenuProvider(BlockState state, Level level, BlockPos pos) {
        return this.getControllerBlockEntityOptional(level, pos)
                .map(be -> new SimpleMenuProvider((id, inventory, player) ->
                        GenericWorkstationMenu.server(id, inventory, ContainerLevelAccess.create(level, pos),
                                be, new WorkstationContainerDataWrapper(be), this.recipeType(),
                                be.getCurrentRecipeHolder().orElse(null)), this.workstationMenuTitle()))
                .orElse(null);
    }

    default void dropItemsIfControllerBlock(BlockState state, BlockState newState, Level level, BlockPos pos) {
        Optional<WBE> wbeOp = this.getBlockEntityOptional(level, pos);
        if (wbeOp.map(WBE::isController).orElse(false))
            Containers.dropContentsOnDestroy(state, newState, level, pos);
    }

}
