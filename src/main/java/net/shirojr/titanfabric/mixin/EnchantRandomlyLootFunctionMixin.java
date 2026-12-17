package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.shirojr.titanfabric.util.items.FireEnchantmentBanHelper;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.shirojr.titanfabric.util.effects.OverpoweredEnchantmentsHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(EnchantRandomlyFunction.class)
public abstract class EnchantRandomlyLootFunctionMixin extends LootItemConditionalFunction {

    protected EnchantRandomlyLootFunctionMixin(List<LootItemCondition> conditions) {
        super(conditions);
    }

    @Inject(method = "process", at = @At("RETURN"))
    private void titanfabric$capGeneratedLevels(
            ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir
    ) {
        OverpoweredEnchantmentsHelper.capGeneratedLevels(cir.getReturnValue());
    }

    @WrapOperation(
            method = "process",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/Util;getRandomOrEmpty(Ljava/util/List;Lnet/minecraft/util/math/random/Random;)Ljava/util/Optional;"
            )
    )
    private Optional<Holder<Enchantment>> titanfabric$removeFireEnchantmentsFromRandomLoot(
            List<Holder<Enchantment>> enchantments,
            RandomSource random,
            Operation<Optional<Holder<Enchantment>>> original,
            @Local(argsOnly = true) ItemStack stack,
            @Local(argsOnly = true) LootContext lootContext
    ) {
        if (!FireEnchantmentBanHelper.shouldRestrictLootEnchantmentGeneration(lootContext.getLevel(), stack)) {
            return original.call(enchantments, random);
        }

        List<Holder<Enchantment>> filteredEnchantments = enchantments.stream()
                .filter(entry -> !FireEnchantmentBanHelper.isFireEnchantment(entry))
                .toList();
        return original.call(filteredEnchantments, random);
    }
}
