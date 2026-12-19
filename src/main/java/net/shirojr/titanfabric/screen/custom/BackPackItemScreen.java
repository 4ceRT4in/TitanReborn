package net.shirojr.titanfabric.screen.custom;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.screen.handler.BackPackItemScreenHandler;

public class BackPackItemScreen extends AbstractContainerScreen<BackPackItemScreenHandler> {
    private static final Identifier TEXTURE_SMALL = TitanFabric.getId("textures/gui/backpack_small.png");
    private static final Identifier TEXTURE_MEDIUM = TitanFabric.getId("textures/gui/backpack_medium.png");
    private static final Identifier TEXTURE_BIG = TitanFabric.getId("textures/gui/backpack_big.png");
    private static final Identifier TEXTURE_POTION = TitanFabric.getId("textures/gui/potion_bundle.png");

    public BackPackItemScreen(BackPackItemScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = Math.max(0, (this.imageWidth - this.font.width(this.title)) / 2);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context) {
        super.extractBackground(context);
        Identifier texture = TEXTURE_SMALL;

        switch (menu.getBackPackItemType()) {
            case BIG -> texture = TEXTURE_BIG;
            case MEDIUM -> texture = TEXTURE_MEDIUM;
            case POTION -> {
                renderPotionGui(context, leftPos, topPos, menu.slots);
                return;
            }
        }
        context.blit(GuiPipeline.TEXTURED, texture, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }

    private void renderPotionGui(GuiGraphicsExtractor context, int x, int y, NonNullList<Slot> slots) {
        context.blit(GuiPipeline.TEXTURED, TEXTURE_POTION, x, y, 0, 0, 176, 166, 256, 256);
        int firstSlotX = x + 62;
        int firstSlotY = y + 17;
        int slotSize = 18;
        long time = minecraft != null && minecraft.level != null ? minecraft.level.getGameTime() : 0;
        boolean emptySlotSpriteSwitcher = (time / 20) % 2 != 0;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = slots.get(i).getItem();
            if (!stack.isEmpty()) continue;

            int slotU = emptySlotSpriteSwitcher ? 176 : 192;
            int slotV = 0;
            context.blit(
                    GuiPipeline.TEXTURED, TEXTURE_POTION,
                    firstSlotX + (i % 3 * slotSize),
                    firstSlotY + (i / 3 * slotSize),
                    slotU, slotV,
                    slotSize, slotSize, 256, 256
            );
        }
    }
}
