package net.shirojr.titanfabric.item.custom.misc;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.shirojr.titanfabric.color.TitanFabricDyeProviders;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.sound.TitanFabricSoundHandler;

import java.util.function.Consumer;

public class ParachuteItem extends Item {

    public ParachuteItem(Properties settings) {
        super(settings.repairable(ItemTags.WOOL));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, EquipmentSlot slot) {
        super.inventoryTick(stack, world, entity, slot);
        boolean isActive = stack.getOrDefault(TitanFabricDataComponents.ACTIVATED, false);
        if (!(entity instanceof Player playerEntity)) return;
        boolean shouldReset = playerEntity.onGround() || playerEntity.isFallFlying() || playerEntity.isInWater() || playerEntity.isInLava();
        if (shouldReset) {
            stack.set(TitanFabricDataComponents.ACTIVATED, false);
            if (playerEntity.getCooldowns().isOnCooldown(stack)) {
                playerEntity.getCooldowns().removeCooldown(BuiltInRegistries.ITEM.getKey(this));
                return;
            }
        }
        if (!isActive) return;
        if (slot != EquipmentSlot.MAINHAND && !playerEntity.getOffhandItem().getItem().equals(this)) {
            removeParachute(stack, playerEntity);
        }
        if (shouldReset) {
            stack.set(TitanFabricDataComponents.ACTIVATED, false);
            return;
        }
        Vec3 rotationVec3d = playerEntity.getLookAngle().multiply(0.01, 0, 0.01);
        Vec3 newVec3d = playerEntity.getDeltaMovement().add(rotationVec3d);
        double x = Math.clamp(newVec3d.x(), -1.5, 1.5);
        double y = newVec3d.y();
        double z = Math.clamp(newVec3d.z(), -1.5, 1.5);
        double horizontalSpeedMultiplier = 0.95;
        playerEntity.setDeltaMovement(new Vec3(x, y, z).multiply(horizontalSpeedMultiplier, 1, horizontalSpeedMultiplier));
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if(user.isInWater() || user.onGround() || user.isPassenger()) {
            user.sendOverlayMessage(Component.translatable("actionbar.titanfabric.parachute_warning"));
            return super.use(world, user, hand);
        }
        user.sendOverlayMessage(Component.empty());
        if (user.isShiftKeyDown()) {
            if (removeParachute(user.getItemInHand(hand), user)) {
                return super.use(world, user, hand);
            }
        }
        if (isParachuteActivated(user)) {
            return super.use(world, user, hand);
        }
        Vec3 velocity = new Vec3(user.getDeltaMovement().x(), user.getDeltaMovement().y() * 0.05D, user.getDeltaMovement().z());
        user.setDeltaMovement(velocity);
        ItemStack stack = user.getItemInHand(hand);
        stack.set(TitanFabricDataComponents.ACTIVATED, true);
        if (world.isClientSide()) {
            TitanFabricSoundHandler.playParachuteSoundInstance((LocalPlayer) user);
        } else {
            world.playSound(null, user.blockPosition(), SoundEvents.ARMOR_EQUIP_ELYTRA.value(), SoundSource.PLAYERS, 1.0f, 1.0f);
        }
        return super.use(world, user, hand);

    }

    public boolean removeParachute(ItemStack stack, Player user) {
        boolean isActive = stack.getOrDefault(TitanFabricDataComponents.ACTIVATED, false);
        if (isActive) {
            stack.set(TitanFabricDataComponents.ACTIVATED, false);
            user.getCooldowns().addCooldown(stack, 80);
            if (!user.level().isClientSide()) {
                user.level().playSound(null, user.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1f, 0.8f);
                user.level().playSound(null, user.blockPosition(), SoundEvents.ARMOR_EQUIP_ELYTRA.value(), SoundSource.PLAYERS, 1f, 0.8f);
            }
            return true;
        }
        return false;
    }

    public static boolean isParachuteActivated(LivingEntity entity) {
        if (entity.getMainHandItem().is(TitanFabricItems.PARACHUTE)) {
            return entity.getMainHandItem().getOrDefault(TitanFabricDataComponents.ACTIVATED, false);
        }
        if (entity.getOffhandItem().is(TitanFabricItems.PARACHUTE)) {
            return entity.getOffhandItem().getOrDefault(TitanFabricDataComponents.ACTIVATED, false);
        }
        return false;
    }


    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, display, tooltip, type);
        tooltip.accept(Component.translatable("tooltip.titanfabric.parachute_line1"));
        tooltip.accept(Component.translatable("tooltip.titanfabric.parachute_line2"));
        TitanFabricDyeProviders.applyColorTooltip(tooltip, stack);
    }
}
