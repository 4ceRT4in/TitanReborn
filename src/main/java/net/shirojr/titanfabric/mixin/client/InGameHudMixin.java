package net.shirojr.titanfabric.mixin.client;

import com.google.common.collect.Ordering;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.effect.ImmunityEffect;
import net.shirojr.titanfabric.init.TitanFabricGamerules;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import net.shirojr.titanfabric.network.packet.ArmorHudOverlayPacket;
import net.shirojr.titanfabric.util.items.ArmorHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Environment(EnvType.CLIENT)
@Mixin(Hud.class)
public abstract class InGameHudMixin {
    @Final
    @Shadow
    private Minecraft minecraft;


    @Shadow
    @Final
    private static Identifier EFFECT_BACKGROUND_SPRITE;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    public void render(GuiGraphicsExtractor context, CallbackInfo ci) {
        renderArmorPlatingOverlay(context);
    }

    @Inject(method = "extractEffects", at = @At("TAIL"))
    private void renderBlockedImmunityEffectIcon(GuiGraphicsExtractor context, CallbackInfo ci) {
        var player = minecraft.player;
        if (player == null) return;

        MobEffect blockedEffect = ImmunityEffect.getBlockedEffects(player.getUUID());
        if (blockedEffect == null) return;

        var effects = player.getActiveEffects();
        if (effects.isEmpty()) return;

        Holder<MobEffect> blockedEffectEntry = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(blockedEffect);
        Identifier blockedEffectSprite = Hud.getMobEffectSprite(blockedEffectEntry);

        int beneficialEffects = 0;
        int harmfulEffects = 0;

        for (MobEffectInstance effect : Ordering.natural().reverse().sortedCopy(effects)) {
            if (!effect.showIcon()) continue;

            Holder<MobEffect> effectType = effect.getEffect();
            int x = context.guiWidth();
            int y = 1;
            if (minecraft.isDemo()) y += 15;

            if (effectType.value().isBeneficial()) {
                beneficialEffects++;
                x -= 25 * beneficialEffects;
            } else {
                harmfulEffects++;
                x -= 25 * harmfulEffects;
                y += 26;
            }

            if (!effectType.equals(TitanFabricStatusEffects.IMMUNITY)) continue;

            context.blitSprite(GuiPipeline.TEXTURED, blockedEffectSprite, x + 13, y + 13, 10, 10);
            return;
        }
    }

    @SuppressWarnings("unused")
    @Unique
    private void renderArmorPlatingOverlay(GuiGraphicsExtractor context) {
        var player = minecraft.player;
        if (player == null) return;
        if (!titanfabric$shouldRenderArmorHudOverlay()) return;

        List<ItemStack> armorToRender = new ArrayList<>();

        Iterator<ItemStack> armorItems = ArmorHelper.getArmorStacks(player).iterator();
        ItemStack[] orderedArmor = new ItemStack[4];

        int idx = 3;
        while (armorItems.hasNext() && idx >= 0) {
            orderedArmor[idx] = armorItems.next();
            idx--;
        }

        for (ItemStack armorItem : orderedArmor) {
            if (armorItem.isEmpty() || !armorItem.has(DataComponents.EQUIPPABLE)) continue;
            armorToRender.add(armorItem);
        }

        if (armorToRender.isEmpty()) return;

        int y = 1;
        for (ItemStack armorItem : armorToRender) {
            int x = 1;

            context.blitSprite(GuiPipeline.TEXTURED, EFFECT_BACKGROUND_SPRITE, x, y, 24, 24);

            if (armorItem.isBarVisible()) {
                int itemBarStep = armorItem.getBarWidth();
                int itemBarColor = armorItem.getBarColor();

                context.fill(x + 6, y + 17, x + 6 + 13, y + 17 + 2, 0xFF000000);
                context.fill(x + 6, y + 17, x + 6 + itemBarStep, y + 17 + 1, 0xFF000000 | itemBarColor);
            }

            context.item(armorItem, x + 4, y + 4);

            y += 25;
        }

    }

    @Unique
    private boolean titanfabric$shouldRenderArmorHudOverlay() {
        if (minecraft.getSingleplayerServer() != null) {
            return minecraft.getSingleplayerServer().getGameRules().get(TitanFabricGamerules.ARMOR_HUD_OVERLAY);
        }
        return ArmorHudOverlayPacket.isClientEnabled();
    }

    /*@Definition(id = "lines", local = @Local(argsOnly = true, ordinal = 2, type = int.class))
    @Expression("? - @(?) * lines")
    @ModifyExpressionValue(method = "renderHealthBar", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int captureYHeartOffset(int original, @Share("n")LocalIntRef n) {
        n.set(original);
        return original;
    }

    @WrapOperation(
            method = "renderHealthBar",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/hud/InGameHud;drawHeart(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/gui/hud/InGameHud$HeartType;IIZZZ)V",
                    ordinal = 0
            )
    )
    private void applyHeartWobbleOffsetToFrostburnHearts(InGameHud instance, DrawContext context, InGameHud.HeartType type,
                                                         int x, int y, boolean hardcore, boolean blinking, boolean half,
                                                         Operation<Void> original, @Share("n")LocalIntRef n) {
        int sharedValueN = n.get();

        original.call(instance, context, type, x, y, half, blinking, half);
        if (!FrostburnHudRenderer.isInstantiated()) {
            return;
        }
        FrostburnHudRenderer.getInstance().setYWobbleOffset(sharedValueN);
    }*/
}
