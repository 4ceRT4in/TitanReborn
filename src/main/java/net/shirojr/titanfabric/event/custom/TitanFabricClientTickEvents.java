package net.shirojr.titanfabric.event.custom;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.shirojr.titanfabric.effect.ImmunityEffect;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import net.shirojr.titanfabric.item.custom.TitanFabricArrowItem;
import net.shirojr.titanfabric.network.packet.ArrowSelectionPacket;
import net.shirojr.titanfabric.registry.KeyBindRegistry;
import net.shirojr.titanfabric.util.TitanFabricKeyBinds;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.items.SelectableArrow;

import java.util.List;
import java.util.Optional;

import static net.shirojr.titanfabric.util.effects.WeaponEffectType.INNATE_EFFECT;

public class TitanFabricClientTickEvents {
    private TitanFabricClientTickEvents() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(TitanFabricClientTickEvents::handleKeyBindEvent);
        ItemTooltipCallback.EVENT.register(TitanFabricClientTickEvents::handleTooltip);
    }

    private static void handleBow(ItemStack stack, List<Component> lines, Minecraft client) {
        if (stack.getItem() != TitanFabricItems.LEGEND_BOW) return;
        ItemStack selectedArrowStack = SelectableArrow.getSelectedArrowStack(stack, client.player);
        if (selectedArrowStack == null) {
            lines.add(Component.translatable("tooltip.titanfabric.legend_bow_arrow", "Normal").withStyle(ChatFormatting.GRAY));
            return;
        }
        if (!(selectedArrowStack.getItem() instanceof TitanFabricArrowItem)) {
            lines.add(Component.translatable("tooltip.titanfabric.legend_bow_arrow", "Normal").withStyle(ChatFormatting.GRAY));
            return;
        }

        Optional<WeaponEffectData> effectData = WeaponEffectData.get(selectedArrowStack, INNATE_EFFECT);
        if (effectData.isEmpty() || effectData.get().weaponEffect() == null) {
            lines.add(Component.translatable("tooltip.titanfabric.legend_bow_arrow", "Normal").withStyle(ChatFormatting.GRAY));
            return;
        }

        String effectName = switch (effectData.get().weaponEffect()) {
            case BLIND -> "Blindness";
            case FIRE -> "Fire";
            case POISON -> "Poison";
            case WEAK -> "Weakness";
            case WITHER -> "Wither";
        };

        ChatFormatting effectColor = switch (effectData.get().weaponEffect()) {
            case BLIND -> ChatFormatting.DARK_BLUE;
            case FIRE -> ChatFormatting.GOLD;
            case POISON -> ChatFormatting.DARK_GREEN;
            case WEAK -> ChatFormatting.GRAY;
            case WITHER -> ChatFormatting.DARK_GRAY;
        };

        lines.add(Component.translatable("tooltip.titanfabric.legend_bow_arrow", effectName).withStyle(effectColor));
    }


    private static void handleTooltip(ItemStack stack, Item.TooltipContext tooltipContext, TooltipFlag tooltipType, List<Component> lines) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        handleBow(stack, lines, client);
    }

    private static void handleKeyBindEvent(Minecraft client) {
        if (client.player == null) return;
        cleanupImmunityStatusDesync(client);

        KeyBindRegistry keyBinds = KeyBindRegistry.getInstance();

        if (TitanFabricKeyBinds.ARROW_SELECTION_KEY.isDown()) {
            if (!keyBinds.wasPressed(TitanFabricKeyBinds.ARROW_SELECTION_KEY)) {
                new ArrowSelectionPacket().sendPacket();
                keyBinds.setPressed(TitanFabricKeyBinds.ARROW_SELECTION_KEY, true);
            }
        } else {
            keyBinds.setPressed(TitanFabricKeyBinds.ARROW_SELECTION_KEY, false);
        }
    }

    private static void cleanupImmunityStatusDesync(Minecraft client) {
        if (client.player == null) return;

        var player = client.player;
        var playerUuid = player.getUUID();
        MobEffect blockedEffect = ImmunityEffect.getBlockedEffects(playerUuid);
        boolean hasImmunity = player.hasEffect(TitanFabricStatusEffects.IMMUNITY);

        if (!hasImmunity) {
            if (blockedEffect != null) {
                ImmunityEffect.clearBlockedEffect(playerUuid);
            }
            return;
        }
        if (blockedEffect == null) return;

        Holder<MobEffect> blockedEffectEntry = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(blockedEffect);
        if (player.hasEffect(blockedEffectEntry)) {
            player.removeEffect(blockedEffectEntry);
        }
    }
}
