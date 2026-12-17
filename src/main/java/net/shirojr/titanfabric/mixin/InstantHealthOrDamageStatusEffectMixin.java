package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.HealOrHarmMobEffect;
import net.minecraft.world.effect.InstantenousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.item.custom.armor.CitrinArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.IntStream;

@Mixin(HealOrHarmMobEffect.class)
public abstract class InstantHealthOrDamageStatusEffectMixin extends InstantenousMobEffect {

    @Unique
    private static final Map<LivingEntity, Long> ticks = Collections.synchronizedMap(new WeakHashMap<>());

    public InstantHealthOrDamageStatusEffectMixin(MobEffectCategory statusEffectCategory, int i) {
        super(statusEffectCategory, i);
    }

    @Inject(method = "applyInstantEffect", at = @At("HEAD"), cancellable = true)
    public void applyInstantEffect(Entity source, Entity attacker, LivingEntity target, int amplifier, double proximity, CallbackInfo ci) {
        long time = target.level().getGameTime();
        Long last = ticks.put(target, time);
        if (last != null && last == time) ci.cancel();
    }

    @WrapOperation(method = "applyInstantEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"))
    private boolean adjustDamage(LivingEntity instance, DamageSource source, float amount, Operation<Boolean> original) {
        float newAmount = amount;

        if (instance instanceof Player player) {
            List<Item> armorSet = IntStream.rangeClosed(0, 3)
                    .mapToObj(player.getInventory()::getArmor)
                    .map(ItemStack::getItem).toList();
            int itemCount = 0;
            for (Item armorItem : armorSet) {
                if (armorItem instanceof CitrinArmorItem) itemCount++;
            }

            float chance = (float) itemCount / armorSet.size();
            newAmount = newAmount - (newAmount * chance);

            if (armorSet.stream().allMatch(item -> item instanceof CitrinArmorItem)) {
                newAmount = 0;
            }
        }

        return original.call(instance, source, newAmount);
    }
}
