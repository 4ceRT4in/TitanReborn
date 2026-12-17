package net.shirojr.titanfabric.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.shirojr.titanfabric.access.AnvilScreenHandlerAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> {
    @Unique
    private static final Component REQUIRES_NETHERITE_ANVIL_TEXT = Component.translatable("message.requires_netherite_anvil");
    @Unique
    private static final Component HAS_PLATING_TEXT = Component.translatable("message.has_plating_anvil");

    public AnvilScreenMixin(AnvilMenu handler, Inventory playerInventory, Component title, Identifier texture) {
        super(handler, playerInventory, title, texture);
    }

    @Inject(method = "drawForeground", at = @At("TAIL"))
    protected void drawForeground(GuiGraphics context, int mouseX, int mouseY, CallbackInfo ci) {
        boolean netherite = ((AnvilScreenHandlerAccessor) this.menu).titanfabric$requiresNetherite();
        if (netherite && !this.menu.getSlot(this.menu.getResultSlot()).hasItem()) {
            int k = this.imageWidth - 8 - this.font.width(REQUIRES_NETHERITE_ANVIL_TEXT) - 2;
            context.fill(k - 2, 67, this.imageWidth - 8, 79, 1325400064);
            context.drawString(this.font, REQUIRES_NETHERITE_ANVIL_TEXT, k, 69, 0xFFFFFF);
            return;
        }
        boolean plating = ((AnvilScreenHandlerAccessor) this.menu).titanfabric$hasPlating();
        if (plating && !this.menu.getSlot(this.menu.getResultSlot()).hasItem()) {
            int k = this.imageWidth - 8 - this.font.width(HAS_PLATING_TEXT) - 2;
            context.fill(k - 2, 67, this.imageWidth - 8, 79, 1325400064);
            context.drawString(this.font, HAS_PLATING_TEXT, k, 69, 0xFFFFFF);
        }
    }
}