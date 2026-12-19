package net.shirojr.titanfabric.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientBundleTooltip;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import net.shirojr.titanfabric.TitanFabric;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Environment(EnvType.CLIENT)
@Mixin(ClientBundleTooltip.class)
public abstract class BundleTooltipComponentMixin {
    @Shadow @Final
    private BundleContents contents;

    @Unique private static final Identifier PROGRESS_BORDER = TitanFabric.getId("container/bundle/bundle_progressbar_border");
    @Unique private static final Identifier PROGRESS_FILL = TitanFabric.getId("container/bundle/bundle_progressbar_fill");
    @Unique private static final Identifier PROGRESS_FULL = TitanFabric.getId("container/bundle/bundle_progressbar_full");
    @Unique private static final Identifier SLOT_BACKGROUND = TitanFabric.getId("container/bundle/slot_background");

    @Inject(method = "getHeight", at = @At("HEAD"), cancellable = true)
    private void titanfabric$getHeight(Font font, CallbackInfoReturnable<Integer> cir) {
        if (!contents.isEmpty()) {
            cir.setReturnValue(Mth.positiveCeilDiv(Math.min(9, contents.size()), 3) * 24 + 21);
        }
    }

    @Inject(method = "getWidth", at = @At("HEAD"), cancellable = true)
    private void titanfabric$getWidth(Font font, CallbackInfoReturnable<Integer> cir) {
        if (!contents.isEmpty()) cir.setReturnValue(96);
    }

    @Inject(method = "extractImage", at = @At("HEAD"), cancellable = true)
    private void titanfabric$extractImage(Font font, int x, int y, int width, int height,
                                          GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (contents.isEmpty()) return;

        List<ItemStackTemplate> shown = contents.items().stream().limit(9).toList();
        int rows = Mth.positiveCeilDiv(shown.size(), 3);
        int startX = x + (width - 72) / 2;
        for (int index = 0; index < shown.size(); index++) {
            int slotX = startX + index % 3 * 24;
            int slotY = y + index / 3 * 24;
            ItemStack stack = shown.get(index).create();
            graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_BACKGROUND, slotX, slotY, 24, 24);
            graphics.item(stack, slotX + 4, slotY + 4, index + 1);
            graphics.itemDecorations(font, stack, slotX + 4, slotY + 4);
        }

        Fraction weight = contents.weight().result().orElse(Fraction.ZERO);
        int progress = Math.clamp((int) Math.floor(weight.floatValue() * 94.0f), 0, 94);
        Identifier fill = weight.compareTo(Fraction.ONE) >= 0 ? PROGRESS_FULL : PROGRESS_FILL;
        int barY = y + rows * 24;
        if (progress > 0) graphics.blitSprite(GuiPipeline.TEXTURED, fill, x + 1, barY, progress, 13);
        graphics.blitSprite(GuiPipeline.TEXTURED, PROGRESS_BORDER, x, barY, 96, 13);
        ci.cancel();
    }
}
