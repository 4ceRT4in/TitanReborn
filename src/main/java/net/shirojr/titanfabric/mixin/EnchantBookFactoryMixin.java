package net.shirojr.titanfabric.mixin;

import net.shirojr.titanfabric.util.items.FireEnchantmentBanHelper;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.MerchantOffer;
import net.shirojr.titanfabric.util.effects.OverpoweredEnchantmentsHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerTrades.EnchantBookForEmeralds.class)
public abstract class EnchantBookFactoryMixin implements VillagerTrades.ItemListing {

    @Inject(method = "create", at = @At("RETURN"), cancellable = true)
    public void create(Entity entity, RandomSource random, CallbackInfoReturnable<MerchantOffer> cir) {
        MerchantOffer offer = cir.getReturnValue();
        if (offer == null) return;
        ItemStack sell = offer.getResult();
        OverpoweredEnchantmentsHelper.capGeneratedLevels(sell);

        if (!FireEnchantmentBanHelper.isFireEnchantmentBanEnabled(entity.level())) return;
        if (!sell.is(Items.ENCHANTED_BOOK)) return;

        var enchantments = EnchantmentHelper.getEnchantmentsForCrafting(sell);

        for (Holder<Enchantment> enchantmentEntry : enchantments.keySet()) {
            if (FireEnchantmentBanHelper.isFireEnchantment(enchantmentEntry)) {
                cir.setReturnValue(null);
                return;
            }
        }
    }
}
