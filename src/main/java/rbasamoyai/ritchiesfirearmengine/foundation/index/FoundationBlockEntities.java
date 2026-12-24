package rbasamoyai.ritchiesfirearmengine.foundation.index;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import rbasamoyai.ritchiesfirearmengine.RitchiesFirearmEngine;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.ammunition_loading_workbench.AmmunitionLoadingWorkbenchBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.assembly_workbench.AssemblyWorkbenchBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.bandsaw.BandsawBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.lathe.LatheBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.mill.MillBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.power_hammer.PowerHammerBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.press.PressBlockEntity;

public class FoundationBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RitchiesFirearmEngine.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AmmunitionLoadingWorkbenchBlockEntity>> AMMUNITION_LOADING_WORKBENCH =
            BLOCK_ENTITIES.register("ammunition_loading_workbench", () -> BlockEntityType.Builder.of(AmmunitionLoadingWorkbenchBlockEntity::new, FoundationBlocks.AMMUNITION_LOADING_WORKBENCH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblyWorkbenchBlockEntity>> ASSEMBLY_WORKBENCH =
            BLOCK_ENTITIES.register("assembly_workbench", () -> BlockEntityType.Builder.of(AssemblyWorkbenchBlockEntity::new, FoundationBlocks.ASSEMBLY_WORKBENCH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BandsawBlockEntity>> BANDSAW =
            BLOCK_ENTITIES.register("bandsaw", () -> BlockEntityType.Builder.of(BandsawBlockEntity::new, FoundationBlocks.BANDSAW.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LatheBlockEntity>> LATHE =
            BLOCK_ENTITIES.register("lathe", () -> BlockEntityType.Builder.of(LatheBlockEntity::new, FoundationBlocks.LATHE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MillBlockEntity>> MILL =
            BLOCK_ENTITIES.register("mill", () -> BlockEntityType.Builder.of(MillBlockEntity::new, FoundationBlocks.MILL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerHammerBlockEntity>> POWER_HAMMER =
            BLOCK_ENTITIES.register("power_hammer", () -> BlockEntityType.Builder.of(PowerHammerBlockEntity::new, FoundationBlocks.POWER_HAMMER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PressBlockEntity>> PRESS =
            BLOCK_ENTITIES.register("press", () -> BlockEntityType.Builder.of(PressBlockEntity::new, FoundationBlocks.PRESS.get()).build(null));

}
