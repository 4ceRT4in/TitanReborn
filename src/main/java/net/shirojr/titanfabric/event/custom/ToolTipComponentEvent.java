package net.shirojr.titanfabric.event.custom;

import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.shirojr.titanfabric.data.BackPackPreviewData;
import net.shirojr.titanfabric.data.PotionBundleContent;

public class ToolTipComponentEvent {
    public static void register() {
        ClientTooltipComponentCallback.EVENT.register(ToolTipComponentEvent::handleComponents);
    }

    private static ClientTooltipComponent handleComponents(TooltipComponent tooltipData) {
        if (tooltipData instanceof BackPackPreviewData.ToolTipData backPackPreviewData) {
            return new BackPackPreviewData.ToolTipComponent(backPackPreviewData.previewData());
        }
        if (tooltipData instanceof PotionBundleContent.ToolTipData potionBundleToolTipData) {
            return new PotionBundleContent.ToolTipComponent(potionBundleToolTipData.content());
        }
        return null;
    }
}
