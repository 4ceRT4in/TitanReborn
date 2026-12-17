package net.shirojr.titanfabric.mixin.client;

import com.google.common.collect.Ordering;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ArmorItem;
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
@Mixin(Gui.class)
public abstract class InGameHudMixin {
    @Final
    @Shadow
    private Minecraft client;


    @Shadow
    @Final
    private static Identifier EFFECT_BACKGROUND_TEXTURE;

    @Inject(method = "render", at = @At("HEAD"))
    public void render(GuiGraphics context, DeltaTracker tickCounter, CallbackInfo ci) {
        renderArmorPlatingOverlay(context, tickCounter);
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("TAIL"))
    private void renderBlockedImmunityEffectIcon(GuiGraphics context, DeltaTracker tickCounter, CallbackInfo ci) {
        var player = client.player;
        if (player == null) return;

        MobEffect blockedEffect = ImmunityEffect.getBlockedEffects(player.getUUID());
        if (blockedEffect == null) return;

        var effects = player.getActiveEffects();
        if (effects.isEmpty()) return;

        Screen currentScreen = client.screen;
        if (currentScreen instanceof EffectRenderingInventoryScreen<?> inventoryScreen && inventoryScreen.canSeeEffects()) {
            return;
        }

        MobEffectTextureManager spriteManager = client.getMobEffectTextures();
        Holder<MobEffect> blockedEffectEntry = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(blockedEffect);
        TextureAtlasSprite blockedEffectSprite = spriteManager.get(blockedEffectEntry);

        int beneficialEffects = 0;
        int harmfulEffects = 0;

        for (MobEffectInstance effect : Ordering.natural().reverse().sortedCopy(effects)) {
            if (!effect.showIcon()) continue;

            Holder<MobEffect> effectType = effect.getEffect();
            int x = context.guiWidth();
            int y = 1;
            if (client.isDemo()) y += 15;

            if (effectType.value().isBeneficial()) {
                beneficialEffects++;
                x -= 25 * beneficialEffects;
            } else {
                harmfulEffects++;
                x -= 25 * harmfulEffects;
                y += 26;
            }

            if (!effectType.equals(TitanFabricStatusEffects.IMMUNITY)) continue;

            RenderSystem.enableBlend();
            context.pose().pushPose();
            context.pose().translate(0.0F, 0.0F, 300.0F);
            context.blit(x + 13, y + 13, 0, 10, 10, blockedEffectSprite);
            context.pose().popPose();
            RenderSystem.disableBlend();
            return;
        }
    }

    @SuppressWarnings("unused")
    @Unique
    private void renderArmorPlatingOverlay(GuiGraphics context, DeltaTracker tickCounter) {
        var player = client.player;
        if (player == null) return;
        if (!titanfabric$shouldRenderArmorHudOverlay()) return;

        Screen currentScreen = this.client.screen;
        if (currentScreen instanceof EffectRenderingInventoryScreen) {
            return;
        }

        List<ItemStack> armorToRender = new ArrayList<>();

        Iterator<ItemStack> armorItems = ArmorHelper.getArmorStacks(player).iterator();
        ItemStack[] orderedArmor = new ItemStack[4];

        int idx = 3;
        while (armorItems.hasNext() && idx >= 0) {
            orderedArmor[idx] = armorItems.next();
            idx--;
        }

        for (ItemStack armorItem : orderedArmor) {
            if (armorItem.isEmpty() || !(armorItem.getItem() instanceof ArmorItem)) continue;
            armorToRender.add(armorItem);
        }

        if (armorToRender.isEmpty()) return;

        RenderSystem.enableBlend();

        int y = 1;
        for (ItemStack armorItem : armorToRender) {
            int x = 1;

            context.blitSprite(EFFECT_BACKGROUND_TEXTURE, x, y, 24, 24);

            if (armorItem.isBarVisible()) {
                int itemBarStep = armorItem.getBarWidth();
                int itemBarColor = armorItem.getBarColor();

                context.pose().pushPose();
                context.pose().translate(0, 0, 200);

                context.fill(x + 6, y + 17, x + 6 + 13, y + 17 + 2, 0xFF000000);
                context.fill(x + 6, y + 17, x + 6 + itemBarStep, y + 17 + 1, 0xFF000000 | itemBarColor);

                context.pose().popPose();
            }

            context.renderItem(armorItem, x + 4, y + 4);

            y += 25;
        }

        RenderSystem.disableBlend();
    }

    @Unique
    private boolean titanfabric$shouldRenderArmorHudOverlay() {
        if (client.getSingleplayerServer() != null) {
            return client.getSingleplayerServer().getGameRules().get(TitanFabricGamerules.ARMOR_HUD_OVERLAY);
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
