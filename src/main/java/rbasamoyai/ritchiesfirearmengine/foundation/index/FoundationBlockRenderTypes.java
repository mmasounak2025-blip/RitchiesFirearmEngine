package rbasamoyai.ritchiesfirearmengine.foundation.index;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;

public class FoundationBlockRenderTypes {

    @SuppressWarnings("deprecation")
    public static void registerRenderTypes() {
        ItemBlockRenderTypes.setRenderLayer(FoundationBlocks.RELOADING_STATION.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(FoundationBlocks.AMMUNITION_LOADING_WORKBENCH.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(FoundationBlocks.ASSEMBLY_WORKBENCH.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(FoundationBlocks.BANDSAW.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(FoundationBlocks.LATHE.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(FoundationBlocks.MILL.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(FoundationBlocks.POWER_HAMMER.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(FoundationBlocks.PRESS.get(), RenderType.cutoutMipped());
    }

}
