package net.shirojr.titanfabric.event.custom;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.cca.component.FrostburnComponent;
import net.shirojr.titanfabric.item.custom.armor.LegendArmorItem;
import net.shirojr.titanfabric.network.packet.ArmorDamageTiltFixPacket;
import net.shirojr.titanfabric.util.items.ArmorHelper;

public class TitanFabricServerEntityEvents {
    public static class ArmorEvents implements ServerEntityEvents.EquipmentChange {
        @Override
        public void onChange(LivingEntity user, EquipmentSlot slot, ItemStack oldStack, ItemStack newStack) {
            handleLegendArmor(user, oldStack, newStack);
            handleNetheriteArmor(user);
        }

        private void handleNetheriteArmor(LivingEntity user) {
            if(!(user instanceof ServerPlayer player)) return;

            int count = ArmorHelper.getNetheriteArmorCount(player);
            boolean full = (count == 4);

            if (full) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, -1, 0, false, false, true));
            } else {
                MobEffectInstance statusEffectInstance = player.getEffect(MobEffects.DAMAGE_RESISTANCE);
                if(statusEffectInstance == null) return;
                if(statusEffectInstance.getDuration() <= -1) {
                    player.removeEffect(statusEffectInstance.getEffect());
                }
            }
        }

        private void handleLegendArmor(LivingEntity user, ItemStack oldStack, ItemStack newStack) {
            Item oldItem = oldStack.getItem();
            Item newItem = newStack.getItem();
            if (oldItem instanceof LegendArmorItem ^ newItem instanceof LegendArmorItem) {
                FrostburnComponent frostburnComponent = FrostburnComponent.get(user);
                frostburnComponent.equipmentChange(user, oldStack, newStack);
            }

            if (newItem instanceof LegendArmorItem) {
                return;
            }
            if (!(oldItem instanceof LegendArmorItem oldLegendArmorItem)) {
                return;
            }
            float currentHealth = user.getHealth();
            float maxHealth = user.getMaxHealth();

            if (currentHealth > (maxHealth - oldLegendArmorItem.getExtraValue())) {
                user.setHealth(maxHealth - oldLegendArmorItem.getExtraValue());
            }
            if (user instanceof ServerPlayer player) {
                new ArmorDamageTiltFixPacket(oldStack).sendPacket(player);
            }
        }
    }
}
