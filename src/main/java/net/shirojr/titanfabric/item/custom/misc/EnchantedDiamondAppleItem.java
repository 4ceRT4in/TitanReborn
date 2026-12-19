package net.shirojr.titanfabric.item.custom.misc;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class EnchantedDiamondAppleItem extends DiamondAppleItem {
    private static final int REGENERATION_DURATION = 200;

    public EnchantedDiamondAppleItem(Properties settings) {
        super(settings, 0, 1800);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        consumeFood(world, user, stack);

        int useIndex = Math.min(2, stack.getDamageValue());
        if (!world.isClientSide()) {
            applyDiamondAbsorption(user, getAmplifierForUse(useIndex), getDurationForUse(useIndex));
            user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGENERATION_DURATION, 2));
        }

        if (user instanceof Player player && player.getAbilities().instabuild) {
            return stack;
        }

        int newDamage = stack.getDamageValue() + 1;
        if (newDamage >= stack.getMaxDamage()) {
            return ItemStack.EMPTY;
        }

        stack.setDamageValue(newDamage);
        return stack;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x4ACBFF;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, display, tooltip, type);
        int remainingUses = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
        tooltip.accept(Component.translatable("tooltip.titanfabric.enchanted_diamond_apple.uses", remainingUses).withStyle(ChatFormatting.GRAY));
    }

    private static int getAmplifierForUse(int useIndex) {
        return switch (useIndex) {
            case 0 -> 1;
            case 1 -> 2;
            default -> 3;
        };
    }

    private static int getDurationForUse(int useIndex) {
        return switch (useIndex) {
            case 0 -> 4800;
            case 1 -> 6000;
            default -> 7200;
        };
    }
}
