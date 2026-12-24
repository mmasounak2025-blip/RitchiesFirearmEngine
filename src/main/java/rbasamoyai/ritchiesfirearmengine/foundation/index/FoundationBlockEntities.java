package rbasamoyai.ritchiesfirearmengine.foundation.index;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import rbasamoyai.ritchiesfirearmengine.RitchiesFirearmEngine;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.assembly_workbench.AssemblyWorkbenchBlockEntity;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.lathe.LatheBlockEntity;

public class FoundationBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RitchiesFirearmEngine.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblyWorkbenchBlockEntity>> ASSEMBLY_WORKBENCH =
            BLOCK_ENTITIES.register("assembly_workbench", () -> BlockEntityType.Builder.of(AssemblyWorkbenchBlockEntity::new, FoundationBlocks.ASSEMBLY_WORKBENCH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LatheBlockEntity>> LATHE =
            BLOCK_ENTITIES.register("lathe", () -> BlockEntityType.Builder.of(LatheBlockEntity::new, FoundationBlocks.LATHE.get()).build(null));

}
