package net.shirojr.titanfabric.item.custom.bow;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.SplashPotionItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.color.TitanFabricDyeProviders;
import net.shirojr.titanfabric.config.TitanConfig;
import net.shirojr.titanfabric.util.items.Anvilable;
import net.shirojr.titanfabric.util.items.SelectableArrow;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class TitanCrossBowItem extends CrossbowItem implements SelectableArrow, Anvilable {
    public TitanCrossBowItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public List<Item> titanFabric$supportedArrows() {
        return List.of(Items.ARROW, Items.SPECTRAL_ARROW, Items.LINGERING_POTION, Items.SPLASH_POTION);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return stack -> stack.is(ItemTags.ARROWS) || stack.is(Items.LINGERING_POTION) || stack.is(Items.SPLASH_POTION);
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        int i = this.getUseDuration(stack, user) - remainingUseTicks;
        float f = Math.min(i / (float) getChargeDuration(stack, user), 1);
        if (f >= 1.0f && !isCharged(stack) && tryLoadProjectiles(user, stack)) {
            SoundSource soundCategory = user instanceof Player ? SoundSource.PLAYERS : SoundSource.HOSTILE;
            world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.CROSSBOW_LOADING_END, soundCategory, 1.0f, 1.0f / (world.getRandom().nextFloat() * 0.5f + 1.0f) + 0.2f);
        }
        return f >= 1.0f && isCharged(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        super.appendHoverText(stack, context, display, tooltip, type);
        List<Component> extra = new ArrayList<>();
        TitanFabricDyeProviders.applyExtendedTooltip(extra, "tooltip.titanfabric.legendCrossBowKeybind");
        extra.forEach(tooltip);
    }

    private static boolean tryLoadProjectiles(LivingEntity shooter, ItemStack crossbow) {
        List<ItemStack> list = draw(crossbow, shooter.getProjectile(crossbow), shooter);
        if (!list.isEmpty()) {
            crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.ofNonEmpty(list));
            return true;
        }
        return false;
    }

    public static List<ItemStack> getLoadedProjectiles(ItemStack stack) {
        ChargedProjectiles component = stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        return component.itemCopies().toList();
    }

    @Override
    protected Projectile createProjectile(Level world, LivingEntity shooter, ItemStack weaponStack, ItemStack projectileStack, boolean critical) {
        Item projectileItem = projectileStack.getItem();
        if (projectileItem instanceof SplashPotionItem || projectileItem instanceof LingeringPotionItem) {
            return projectileItem instanceof LingeringPotionItem
                    ? new ThrownLingeringPotion(world, shooter, projectileStack)
                    : new ThrownSplashPotion(world, shooter, projectileStack);
        }
        return super.createProjectile(world, shooter, weaponStack, projectileStack, critical);
    }

    public static float getPotionSpeed() {
        return TitanConfig.getCrossbowPotionProjectileSpeed();
    }
}
