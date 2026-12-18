package net.shirojr.titanfabric.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientBundleTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.shirojr.titanfabric.TitanFabric;
import org.apache.commons.lang3.math.Fraction;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Objects;

@Environment(EnvType.CLIENT)
@Mixin(ClientBundleTooltip.class)
public abstract class BundleTooltipComponentMixin implements ClientTooltipComponent {
    @Shadow @Final
    private BundleContents bundleContents;

    @Unique
    private static final Identifier BUNDLE_PROGRESS_BAR_BORDER_TEXTURE = TitanFabric.getId("container/bundle/bundle_progressbar_border");
    @Unique
    private static final Identifier BUNDLE_PROGRESS_BAR_FILL_TEXTURE = TitanFabric.getId("container/bundle/bundle_progressbar_fill");
    @Unique
    private static final Identifier BUNDLE_PROGRESS_BAR_FULL_TEXTURE = TitanFabric.getId("container/bundle/bundle_progressbar_full");
    @Unique
    private static final Identifier BUNDLE_SLOT_BACKGROUND_TEXTURE = TitanFabric.getId("container/bundle/slot_background");

    public int getHeight() {
        return this.bundleContents.isEmpty() ? 39 : this.getHeightOfNonEmpty();
    }

    public int getWidth(Font textRenderer) {
        return 96;
    }

    @Unique
    private int getHeightOfNonEmpty() {
        return this.getFixedRowsHeight() + 13 + 8;
    }

    @Unique
    private int getFixedRowsHeight() {
        return this.getRows() * 24;
    }

    @Unique
    private int getRows() {
        return Mth.positiveCeilDiv(this.getNumVisibleSlots(), 3);
    }

    @Unique
    private int getNumVisibleSlots() {
        return Math.min(9, this.bundleContents.size());
    }

    @Inject(method = "drawItems", at = @At("HEAD"), cancellable = true)
    public void drawItems(Font textRenderer, int x, int y, GuiGraphics context, CallbackInfo ci) {
        if (!this.bundleContents.isEmpty()) {
            this.drawNonEmptyTooltip(textRenderer, x, y, this.getWidth(textRenderer), this.getHeight(), context);
        }
        ci.cancel();
    }

    @Unique
    private void drawEmptyTooltip(Font textRenderer, int x, int y, int width, int height, GuiGraphics context) {
        drawEmptyDescription(x + this.getItemsXMargin(width), y, textRenderer, context);
        this.drawProgressBar(x, y + getDescriptionHeight(textRenderer) + 4, textRenderer, context);
    }

    @Unique
    private void drawNonEmptyTooltip(Font textRenderer, int x, int y, int width, int height, GuiGraphics context) {
        boolean hasMore = this.bundleContents.size() > 12;
        List<ItemStack> list = this.firstStacksInContents(this.getNumberOfStacksShown());
        int startX = x + this.getItemsXMargin(width);
        int startY = y;
        int k = 1;
        for (int row = 0; row < this.getRows(); ++row) {
            for (int col = 0; col < 3; ++col) {
                int slotX = startX + col * 24;
                int slotY = startY + row * 24;
                if (shouldDrawExtraItemsCount(hasMore, col, row)) {
                    drawExtraItemsCount(slotX, slotY, this.numContentItemsAfter(list), textRenderer, context);
                } else if (shouldDrawItem(list, k)) {
                    this.drawItem(k, slotX, slotY, list, k, textRenderer, context);
                    ++k;
                }
            }
        }
        int gap = this.bundleContents.size() >= 9 ? 2 : 4;
        this.drawProgressBar(x, y + this.getFixedRowsHeight(), textRenderer, context);
    }

    @Unique
    private static boolean shouldDrawItem(List<ItemStack> items, int itemIndex) {
        return items.size() >= itemIndex;
    }

    @Unique
    private static boolean shouldDrawExtraItemsCount(boolean hasMoreItems, int column, int row) {
        return false;
    }

    @Unique
    private List<ItemStack> firstStacksInContents(int numberOfStacksShown) {
        int i = Math.min(this.bundleContents.size(), numberOfStacksShown);
        return this.bundleContents.itemCopyStream().toList().subList(0, i);
    }

    @Unique
    private static void drawEmptyDescription(int x, int y, Font textRenderer, GuiGraphics context) {
        context.drawStringWithBackdrop(textRenderer, Component.empty(), x, y, 96, 0xAAAAAA);
    }

    @Unique
    private static void drawExtraItemsCount(int x, int y, int numExtra, Font textRenderer, GuiGraphics context) {
        context.drawString(textRenderer, "+" + numExtra, x + 12, y + 10, 0xFFFFFF);
    }

    @Unique
    private int getItemsXMargin(int width) {
        return (width - 72) / 2;
    }

    @Unique
    private void drawItem(int index, int x, int y, List<ItemStack> stacks, int seed, Font textRenderer, GuiGraphics context) {
        int i = index - 1;
        ItemStack stack = stacks.get(i);
        context.blitSprite(BUNDLE_SLOT_BACKGROUND_TEXTURE, x, y, 24, 24);
        context.renderItem(stack, x + 4, y + 4, seed);
        context.renderItemDecorations(textRenderer, stack, x + 4, y + 4);
    }

    @Unique
    private static int getDescriptionHeight(Font textRenderer) {
        int lines = textRenderer.split(Component.empty(), 96).size();
        Objects.requireNonNull(textRenderer);
        return lines * 9;
    }

    @Unique
    private void drawProgressBar(int x, int y, Font textRenderer, GuiGraphics context) {
        context.blitSprite(this.getProgressBarFillTexture(), x + 1, y, this.getProgressBarFill(), 13);
        context.blitSprite(BUNDLE_PROGRESS_BAR_BORDER_TEXTURE, x, y, 96, 13);
        Component text = this.getProgressBarLabel();
        if (text != null) {
            context.drawCenteredString(textRenderer, text, x + 48, y + 3, 0xFFFFFF);
        }
    }

    @Unique
    private Identifier getProgressBarFillTexture() {
        return this.bundleContents.weight().compareTo(Fraction.ONE) >= 0 ? BUNDLE_PROGRESS_BAR_FULL_TEXTURE : BUNDLE_PROGRESS_BAR_FILL_TEXTURE;
    }

    @Unique
    private int getProgressBarFill() {
        return Math.clamp((int)Math.floor(this.bundleContents.weight().floatValue() * 94.0F), 0, 94);
    }

    @Unique
    private int numContentItemsAfter(List<ItemStack> items) {
        return this.bundleContents.itemCopyStream().skip(items.size()).mapToInt(ItemStack::getCount).sum();
    }

    @Unique
    private @Nullable Component getProgressBarLabel() {
        if (this.bundleContents.isEmpty()) {
            return Component.empty();
        } else {
            return this.bundleContents.weight().compareTo(Fraction.ONE) >= 0 ? Component.empty() : null;
        }
    }

    @Unique
    public int getNumberOfStacksShown() {
        return Math.min(this.bundleContents.size(), 9);
    }
}