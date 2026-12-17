package net.shirojr.titanfabric.util.items;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricTags;
import net.shirojr.titanfabric.item.custom.TitanFabricArrowItem;

import java.util.function.Predicate;

/**
 * Utillity Class to clean up {@linkplain net.shirojr.titanfabric.item.custom.bow.MultiBowItem MultiBowItem class} a bit.
 */
public final class MultiBowHelper {
    private MultiBowHelper() {
    }


    public static float getArrowCount(LivingEntity entity) {
        if(!(entity instanceof Player player)) return 0.0f;
        if(player.isCreative()) return 3.0f;
        float count = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.getItem() instanceof ArrowItem && !(stack.getItem() instanceof TitanFabricArrowItem)) count += stack.getCount();
        }
        return Math.min(count, 3.0f);
    }


    /**
     * Set the arrow count, which will be shot at the same time.
     *
     * @param bowStack for editing the NBT information
     * @param arrows   count of concurrent arrows
     */
    @SuppressWarnings("unused")
    public static void setFullArrowCount(ItemStack bowStack, int arrows) {
        bowStack.set(TitanFabricDataComponents.MULTI_BOW_MAX_ARROWS_COUNT, arrows);
    }

    /**
     * Get the concurrent arrow count, which is currently saved in the ItemStack's NBT information
     *
     * @param itemStack Bow ItemStack to get the necessary information
     * @return amount of arrows, which will be shot at the same time
     */
    public static int getFullArrowCount(ItemStack itemStack) {
        return itemStack.getOrDefault(TitanFabricDataComponents.MULTI_BOW_MAX_ARROWS_COUNT, 1);
    }

    public static int getArrowsLeft(ItemStack itemStack) {
        return itemStack.getOrDefault(TitanFabricDataComponents.MULTI_BOW_ARROWS_COUNT, 0);
    }

    /**
     * Set the currently loaded arrow ammount in the NBT values of the ItemStack
     *
     * @param bowStack original Bow ItemStack
     * @param arrows   new value of arrows
     */
    public static void setArrowsLeft(ItemStack bowStack, int arrows) {
        bowStack.set(TitanFabricDataComponents.MULTI_BOW_ARROWS_COUNT, arrows);
    }

    public static boolean hasArrowsLeft(ItemStack bowStack) {
        return bowStack.getOrDefault(TitanFabricDataComponents.MULTI_BOW_ARROWS_COUNT, 0) > 0;
    }

    /**
     * Handles Arrow management for the {@linkplain net.shirojr.titanfabric.item.custom.bow.MultiBowItem MultiBow}.
     * Only if the player has enough Arrow items, specified in {@linkplain TitanFabricTags} the Arrow ItemStack will be removed.
     *
     * @param player     for inventory management
     * @param bowStack   for reading concurrent arrow consumption information
     * @param arrowStack for consuming the correct arrow item
     * @return false, if not enough arrows were found in the inventory
     */
    public static boolean handleArrowConsumption(Player player, ItemStack bowStack, ItemStack arrowStack) {
        if (!(player.level() instanceof ServerLevel serverWorld)) return false;
        int ammoUseAmount = EnchantmentHelper.processAmmoUse(serverWorld, bowStack, arrowStack, 1);
        if (ammoUseAmount <= 0 || player.isCreative()) {
            return true;
        }
        if (!player.getInventory().contains(arrowStack) || arrowStack.getCount() < ammoUseAmount) {
            return false;
        }
        arrowStack.consume(ammoUseAmount, player);
        return true;
    }

    /**
     * Finds the first possible ArrowStack in an inventory, defined in {@linkplain TitanFabricTags}
     *
     * @param player used to get access to the inventory
     * @return returns either an Empty ItemStack or the first possible Arrow ItemStack
     */
    public static ItemStack searchValidArrowStack(Player player, ItemStack weaponStack) {
        if (!(weaponStack.getItem() instanceof SelectableArrow selectionHandler)) {
            throw new IllegalArgumentException("Weapon ItemStack is not allowed to choose Projectile Stacks");
        }
        Predicate<ItemStack> isSelectableArrow = itemStack -> selectionHandler.titanFabric$supportedArrows().contains(itemStack.getItem());

        ItemStack outputStack = ItemStack.EMPTY;
        ItemStack selectedArrowStack = SelectableArrow.getSelectedArrowStack(weaponStack, player);
        if (selectedArrowStack != null) {
            if (isSelectableArrow.test(selectedArrowStack)) {
                outputStack = selectedArrowStack;
            }
        }
        if (outputStack.isEmpty()) {
            for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
                if (!isSelectableArrow.test(stack)) continue;
                outputStack = stack;
                break;
            }
        }
        // Creative players still need to fire the explicitly selected projectile.
        // Falling back to a normal arrow here used to silently disable spectral
        // arrows for the MultiBow in creative mode.
        if (player.isCreative() && outputStack.isEmpty()) {
            outputStack = new ItemStack(Items.ARROW);
        }
        return outputStack;
    }

    public static AbstractArrow prepareArrow(Level world, Player player, ItemStack arrowStack,
                                                          float pitch, float yaw, double pullProgress, ItemStack bowStack) {
        ArrowItem arrowItem = (ArrowItem) (arrowStack.getItem() instanceof ArrowItem ? arrowStack.getItem() : Items.ARROW);
        AbstractArrow persistentProjectileEntity = arrowItem.createArrow(world, arrowStack, player, bowStack);
        persistentProjectileEntity.shootFromRotation(player, pitch, yaw, 0.0f, (float) pullProgress * 3.0f, 1.0f);
        if (pullProgress == 1.0f) persistentProjectileEntity.setCritArrow(true);

        return persistentProjectileEntity;
    }
}
