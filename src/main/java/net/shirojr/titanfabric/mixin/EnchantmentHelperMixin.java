package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.shirojr.titanfabric.util.items.FireEnchantmentBanHelper;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.shirojr.titanfabric.util.effects.OverpoweredEnchantmentsHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @Inject(
            method = "selectEnchantment",
            at = @At("RETURN")
    )
    private static void titanfabric$capGeneratedEnchantments(
            RandomSource random, ItemStack stack, int level, Stream<Holder<Enchantment>> possibleEnchantments,
            CallbackInfoReturnable<List<EnchantmentInstance>> cir
    ) {
        cir.getReturnValue().replaceAll(entry -> new EnchantmentInstance(
                entry.enchantment(), Math.min(entry.level(), OverpoweredEnchantmentsHelper.getNormalMaximum(entry.enchantment()))
        ));
    }

    @WrapOperation(
            method = "doPostAttackEffectsWithItemSource",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;doPostAttackEffectsWithItemSourceOnBreak(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/item/ItemStack;Ljava/util/function/Consumer;)V"
            )
    )
    private static void titanfabric$removeFireEnchantmentDamageEffects(
            ServerLevel world,
            Entity target,
            DamageSource source,
            ItemStack stack,
            Consumer<ItemStack> onBreak,
            Operation<Void> original
    ) {
        ItemStack sanitized = stack == null ? null : FireEnchantmentBanHelper.getSanitizedCombatStackForEffects(world, stack);
        original.call(world, target, source, sanitized, onBreak);
    }
}
