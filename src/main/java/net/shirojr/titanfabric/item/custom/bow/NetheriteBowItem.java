package net.shirojr.titanfabric.item.custom.bow;

import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.data.BackPackContent;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.item.custom.TitanFabricBowItem;
import net.shirojr.titanfabric.item.custom.misc.BackPackItem;
import net.shirojr.titanfabric.util.items.FireEnchantmentBanHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public class NetheriteBowItem extends TitanFabricBowItem {
    public NetheriteBowItem(Properties settings) {
        super(settings.repairable(ItemTags.NETHERITE_TOOL_MATERIALS));
    }

    @Override
    public List<Item> titanFabric$supportedArrows() {
        return List.of(Items.ARROW, Items.SPECTRAL_ARROW);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return stack -> stack.is(Items.ARROW) || stack.is(Items.SPECTRAL_ARROW);
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        if (!world.isClientSide() && user instanceof Player player) {
            Integer bagSlot = getSelectedIndexOfBag(stack);
            if (bagSlot != null) {
                ItemStack bag = bagSlot == -1 ? player.getOffhandItem()
                        : bagSlot >= 0 && bagSlot < player.getInventory().getNonEquipmentItems().size()
                        ? player.getInventory().getNonEquipmentItems().get(bagSlot) : ItemStack.EMPTY;
                BackPackContent contents = bag.get(TitanFabricDataComponents.BACKPACK_CONTENT);
                if (bag.getItem() instanceof BackPackItem && contents != null) {
                    // Vanilla consumes the selected stack in place. Detach the contents first,
                    // so inventory sync snapshots keep the old count and detect the change.
                    bag.set(TitanFabricDataComponents.BACKPACK_CONTENT,
                            new BackPackContent(contents.items().stream().map(ItemStack::copy).toList()));
                }
            }
        }
        return super.releaseUsing(stack, world, user, remainingUseTicks);
    }

    @Override
    protected Projectile createProjectile(Level world, LivingEntity shooter, ItemStack weaponStack,
                                                 ItemStack projectileStack, boolean critical) {
        // Sanitize only the projectile's weapon copy; durability must affect the real bow.
        return super.createProjectile(world, shooter,
                FireEnchantmentBanHelper.getSanitizedCombatStackForEffects(world, weaponStack), projectileStack, critical);
    }

    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float speed,
                         float divergence, float yaw, @Nullable LivingEntity target) {
        // BowItem supplies the vanilla charge curve and RangedWeaponItem handles enchantments,
        // consumption, critical hits and durability. Only the launch speed changes.
        super.shootProjectile(shooter, projectile, index, speed * 1.25F, divergence, yaw, target);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, display, tooltip, type);
        tooltip.accept(Component.translatable("tooltip.titanfabric.MultiBowKeybind"));
    }

    public static boolean isNetheriteBowArrow(DamageSource source) {
        if (!(source.getDirectEntity() instanceof AbstractArrow arrow)) return false;
        // Vanilla copies the firing weapon into the projectile and saves/loads it as NBT.
        ItemStack weapon = arrow.getWeaponItem();
        return weapon != null && weapon.getItem() instanceof NetheriteBowItem;
    }
}
