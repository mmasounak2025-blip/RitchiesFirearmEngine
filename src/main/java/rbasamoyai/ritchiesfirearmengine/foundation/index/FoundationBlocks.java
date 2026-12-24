package rbasamoyai.ritchiesfirearmengine.foundation.index;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import rbasamoyai.ritchiesfirearmengine.RitchiesFirearmEngine;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.reloading.ReloadingStationBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.ammunition_loading_workbench.AmmunitionLoadingWorkbenchBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.assembly_workbench.AssemblyWorkbenchBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.bandsaw.BandsawBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.lathe.LatheBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.mill.MillBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.power_hammer.PowerHammerBlock;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.blocks.press.PressBlock;

public class FoundationBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RitchiesFirearmEngine.MOD_ID);

    public static final DeferredBlock<ReloadingStationBlock> RELOADING_STATION = BLOCKS.register("reloading_station", () ->
            new ReloadingStationBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()));

    public static final DeferredBlock<AmmunitionLoadingWorkbenchBlock> AMMUNITION_LOADING_WORKBENCH = BLOCKS.register("ammunition_loading_workbench", () ->
            new AmmunitionLoadingWorkbenchBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()));

    public static final DeferredBlock<AssemblyWorkbenchBlock> ASSEMBLY_WORKBENCH = BLOCKS.register("assembly_workbench", () ->
            new AssemblyWorkbenchBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()));

    public static final DeferredBlock<BandsawBlock> BANDSAW = BLOCKS.register("bandsaw", () ->
            new BandsawBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final DeferredBlock<LatheBlock> LATHE = BLOCKS.register("lathe", () ->
            new LatheBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(2.5F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final DeferredBlock<MillBlock> MILL = BLOCKS.register("mill", () ->
            new MillBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final DeferredBlock<PowerHammerBlock> POWER_HAMMER = BLOCKS.register("power_hammer", () ->
            new PowerHammerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

    public static final DeferredBlock<PressBlock> PRESS = BLOCKS.register("press", () ->
            new PressBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(5.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));

}
