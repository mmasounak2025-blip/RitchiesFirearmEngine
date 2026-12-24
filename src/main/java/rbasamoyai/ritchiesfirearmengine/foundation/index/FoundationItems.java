package rbasamoyai.ritchiesfirearmengine.foundation.index;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import rbasamoyai.ritchiesfirearmengine.RitchiesFirearmEngine;
import rbasamoyai.ritchiesfirearmengine.foundation.content.FirearmCatalogItem;
import rbasamoyai.ritchiesfirearmengine.foundation.content.RFEMultiblockItem;

public class FoundationItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RitchiesFirearmEngine.MOD_ID);

    public static final DeferredItem<FirearmCatalogItem> FIREARM_CATALOG = ITEMS.register("firearm_catalog", () ->
            new FirearmCatalogItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<BlockItem> RELOADING_STATION = ITEMS.register("reloading_station", () ->
            new BlockItem(FoundationBlocks.RELOADING_STATION.get(), new Item.Properties()));

    public static final DeferredItem<RFEMultiblockItem> AMMUNITION_LOADING_WORKBENCH = ITEMS.register("ammunition_loading_workbench", () ->
            new RFEMultiblockItem(FoundationBlocks.AMMUNITION_LOADING_WORKBENCH.get(), new Item.Properties()));

    public static final DeferredItem<RFEMultiblockItem> ASSEMBLY_WORKBENCH = ITEMS.register("assembly_workbench", () ->
            new RFEMultiblockItem(FoundationBlocks.ASSEMBLY_WORKBENCH.get(), new Item.Properties()));

    public static final DeferredItem<RFEMultiblockItem> BANDSAW = ITEMS.register("bandsaw", () ->
            new RFEMultiblockItem(FoundationBlocks.BANDSAW.get(), new Item.Properties()));

    public static final DeferredItem<RFEMultiblockItem> LATHE = ITEMS.register("lathe", () ->
            new RFEMultiblockItem(FoundationBlocks.LATHE.get(), new Item.Properties()));

    public static final DeferredItem<RFEMultiblockItem> MILL = ITEMS.register("mill", () ->
            new RFEMultiblockItem(FoundationBlocks.MILL.get(), new Item.Properties()));

    public static final DeferredItem<RFEMultiblockItem> POWER_HAMMER = ITEMS.register("power_hammer", () ->
            new RFEMultiblockItem(FoundationBlocks.POWER_HAMMER.get(), new Item.Properties()));

    public static final DeferredItem<RFEMultiblockItem> PRESS = ITEMS.register("press", () ->
            new RFEMultiblockItem(FoundationBlocks.PRESS.get(), new Item.Properties()));

}
