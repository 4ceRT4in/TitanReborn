package net.shirojr.titanfabric.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.shirojr.titanfabric.effect.ImmunityEffect;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

@Environment(EnvType.CLIENT)
@Mixin(EffectsInInventory.class)
public abstract class AbstractInventoryScreenMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private AbstractContainerScreen<?> screen;

    @ModifyReturnValue(method = "getEffectName", at = @At("RETURN"))
    private Component titanfabric$effectName(Component original, MobEffectInstance effect) {
        if (effect.getEffect().equals(TitanFabricStatusEffects.FROSTBURN)) {
            return effect.getEffect().value().getDisplayName();
        }
        if (minecraft.player == null || !effect.getEffect().equals(TitanFabricStatusEffects.IMMUNITY)) return original;
        MobEffect blocked = ImmunityEffect.getBlockedEffects(minecraft.player.getUUID());
        if (blocked == null) return original;
        return Component.empty().append(original).append(Component.literal(" ("))
                .append(blocked.getDisplayName().copy().withStyle(ChatFormatting.RED))
                .append(Component.literal(")"));
    }

    @Inject(method = "extractEffects", at = @At("TAIL"))
    private void titanfabric$blockedImmunityIcon(GuiGraphicsExtractor graphics, Collection<MobEffectInstance> effects,
                                                  int x, int spacing, int width, CallbackInfo ci) {
        if (minecraft.player == null) return;
        MobEffect blocked = ImmunityEffect.getBlockedEffects(minecraft.player.getUUID());
        if (blocked == null) return;

        Holder<MobEffect> blockedHolder = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(blocked);
        int y = ((ContainerScreenPositionAccessor) screen).titanfabric$getTopPos();
        for (MobEffectInstance effect : effects.stream().sorted().toList()) {
            if (effect.getEffect().equals(TitanFabricStatusEffects.IMMUNITY)) {
                graphics.blitSprite(GuiPipeline.TEXTURED, Hud.getMobEffectSprite(blockedHolder),
                        x + 17, y + 17, 10, 10);
                return;
            }
            y += spacing;
        }
    }
}
