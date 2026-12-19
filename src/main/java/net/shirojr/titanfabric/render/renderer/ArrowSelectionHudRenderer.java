package net.shirojr.titanfabric.render.renderer;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.util.items.SelectableArrow;

public class ArrowSelectionHudRenderer implements HudElement {
    @Override
    public void extractRenderState(GuiGraphicsExtractor drawContext) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) return;
        ItemStack weaponStack;
        if (player.getMainHandItem().getItem() instanceof SelectableArrow) {
            weaponStack = player.getMainHandItem();
        } else if (player.getOffhandItem().getItem() instanceof SelectableArrow) {
            weaponStack = player.getOffhandItem();
        } else {
            return;
        }

        ItemStack selectedArrowStack = SelectableArrow.getSelectedArrowStack(weaponStack, player);
        if (selectedArrowStack == null) return;
        int x = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2 - 118;
        int y = Minecraft.getInstance().getWindow().getGuiScaledHeight() - 19;
        if (!player.getOffhandItem().isEmpty()) {
            y -= 25;
        }
        drawContext.item(selectedArrowStack, x, y);
        drawContext.itemDecorations(Minecraft.getInstance().font, selectedArrowStack, x, y);
    }
}
