package net.shirojr.titanfabric.mixin.client;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.shirojr.titanfabric.effect.ImmunityEffect;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(EffectRenderingInventoryScreen.class)
public abstract class AbstractInventoryScreenMixin<T extends AbstractContainerMenu>
        extends AbstractContainerScreen<T> {

    private AbstractInventoryScreenMixin(T handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Definition(id = "getAmplifier", method = "Lnet/minecraft/entity/effect/StatusEffectInstance;getAmplifier()I")
    @Definition(id = "statusEffect", local = @Local(type = MobEffectInstance.class, argsOnly = true))
    @Expression("statusEffect.getAmplifier() >= 1")
    @ModifyExpressionValue(method = "getStatusEffectDescription", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean preventFrostburnEffectAmplifierRendering(boolean original, @Local(argsOnly = true) MobEffectInstance statusEffectInstance) {
        if (minecraft == null || minecraft.player == null) return original;
        if (!statusEffectInstance.getEffect().equals(TitanFabricStatusEffects.FROSTBURN)) return original;
        return false;
    }

    @ModifyReturnValue(method = "getStatusEffectDescription", at = @At("RETURN"))
    private Component appendBlockedImmunityText(Component original, MobEffectInstance effect) {
        if (minecraft == null || minecraft.player == null) return original;
        if (!effect.getEffect().equals(TitanFabricStatusEffects.IMMUNITY)) {
            return original;
        }
        MobEffect blocked = ImmunityEffect.getBlockedEffects(minecraft.player.getUUID());
        if (blocked == null) return original;
        return Component.empty()
                .append(original)
                .append(Component.literal(" ("))
                .append(blocked.getDisplayName().copy().withStyle(ChatFormatting.RED))
                .append(Component.literal(")"));
    }

    @Inject(method = "drawStatusEffectSprites", at = @At("TAIL"))
    private void drawBlockedImmunityIcon(GuiGraphics context, int x, int height, Iterable<MobEffectInstance> effects,
                                         boolean wide, CallbackInfo ci) {
        if (minecraft == null || minecraft.player == null) return;

        MobEffect blocked = ImmunityEffect.getBlockedEffects(minecraft.player.getUUID());
        if (blocked == null) return;

        MobEffectTextureManager spriteManager = minecraft.getMobEffectTextures();
        Holder<MobEffect> blockedEntry = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(blocked);
        TextureAtlasSprite blockedSprite = spriteManager.get(blockedEntry);

        int currentY = this.topPos;
        int iconX = x + (wide ? 6 : 7);
        for (MobEffectInstance effect : effects) {
            if (effect.getEffect().equals(TitanFabricStatusEffects.IMMUNITY)) {
                int iconY = currentY + 7;
                context.blit(iconX + 10, iconY + 10, 1, 10, 10, blockedSprite);
                return;
            }
            currentY += height;
        }
    }
}
