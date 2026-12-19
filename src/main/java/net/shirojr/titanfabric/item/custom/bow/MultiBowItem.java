package net.shirojr.titanfabric.item.custom.bow;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.color.TitanFabricDyeProviders;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.item.custom.TitanFabricBowItem;
import net.shirojr.titanfabric.util.handler.ArrowShootingHandler;
import net.shirojr.titanfabric.util.items.ArrowSelectionHelper;
import net.shirojr.titanfabric.util.items.MultiBowHelper;
import net.shirojr.titanfabric.util.items.SelectableArrow;

import java.util.List;
import java.util.function.Consumer;

public class MultiBowItem extends TitanFabricBowItem implements SelectableArrow {
    private final int maxArrowCount;
    private final int coolDownTicks;
    private float pullProgress;

    public MultiBowItem(Item.Properties settings, int maxArrowCount, int tickCooldown) {
        super(settings.repairable(TagKey.create(Registries.ITEM, TitanFabric.getId("repair_materials/ember")))
                .component(TitanFabricDataComponents.MULTI_BOW_MAX_ARROWS_COUNT, maxArrowCount)
                .component(TitanFabricDataComponents.MULTI_BOW_ARROWS_COUNT, 0)
        );
        this.maxArrowCount = maxArrowCount;
        this.coolDownTicks = tickCooldown;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack defaultStack = super.getDefaultInstance();
        defaultStack.set(TitanFabricDataComponents.MULTI_BOW_MAX_ARROWS_COUNT, this.maxArrowCount);
        defaultStack.set(TitanFabricDataComponents.MULTI_BOW_ARROWS_COUNT, 0);
        return defaultStack;
    }

    @Override
    public List<Item> titanFabric$supportedArrows() {
        return List.of(Items.ARROW, Items.SPECTRAL_ARROW);
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof Player player)) return false;

        int maxUseTime = this.getUseDuration(stack, user);
        this.pullProgress = BowItem.getPowerForTime(maxUseTime - remainingUseTicks);
        if (pullProgress < 0.2f) return false;
        if (world.isClientSide()) return true;

        player.getCooldowns().addCooldown(stack, this.coolDownTicks);
        int possibleArrowCount = Math.min(MultiBowHelper.searchValidArrowStack(player, stack).getCount(), MultiBowHelper.getFullArrowCount(stack));
        if (player.hasInfiniteMaterials()) {
            possibleArrowCount = MultiBowHelper.getFullArrowCount(stack);
        }

        MultiBowHelper.setArrowsLeft(stack, possibleArrowCount);
        ((ArrowShootingHandler) player).titanfabric$shootsArrows(true);
        stack.set(TitanFabricDataComponents.MULTI_BOW_PROJECTILE_TICK, 10 * possibleArrowCount);
        return true;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, EquipmentSlot slot) {
        super.inventoryTick(stack, world, entity, slot);
        if (!(entity instanceof Player player)) return;
        boolean isInHand = player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof MultiBowItem ||
                player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof MultiBowItem;
        if (!isInHand) {
            ((ArrowShootingHandler) player).titanfabric$shootsArrows(false);
            return;
        }
        int projectileTick = stack.getOrDefault(TitanFabricDataComponents.MULTI_BOW_PROJECTILE_TICK, 0);
        if (projectileTick < 1) return;
        stack.set(TitanFabricDataComponents.MULTI_BOW_PROJECTILE_TICK, projectileTick - 1);
        if (!validTick(projectileTick + 1)) return;
        ((ArrowShootingHandler) player).titanfabric$shootsArrows(true);
        handleArrowShots(player, stack, MultiBowHelper.searchValidArrowStack(player, stack), this.pullProgress);
        handleAfterShotValues(stack, player);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (!world.isClientSide()) {
            ArrowSelectionHelper.cleanUpProjectileSelection(user, user.getItemInHand(hand));

            ItemStack stack = user.getItemInHand(hand);
            var comp = stack.get(TitanFabricDataComponents.MULTI_BOW_ARROWS_COUNT);
            if(comp == null) return super.use(world, user, hand);

            if(comp.doubleValue() > 0) return InteractionResult.FAIL;
        }
        return super.use(world, user, hand);
    }

    private static boolean validTick(int tick) {
        return tick % 10 == 0;
    }

    private static void handleAfterShotValues(ItemStack bowStack, Player player) {
        if (MultiBowHelper.hasArrowsLeft(bowStack)) {
            int newArrowCount = MultiBowHelper.getArrowsLeft(bowStack) - 1;
            MultiBowHelper.setArrowsLeft(bowStack, newArrowCount);
            if (newArrowCount <= 0) {
                ((ArrowShootingHandler) player).titanfabric$shootsArrows(false);
                ArrowSelectionHelper.cleanUpProjectileSelection(player, bowStack);
            }
        }
        if (player instanceof ServerPlayer serverPlayer) {
            bowStack.hurtAndBreak(1, serverPlayer.level(), serverPlayer, item -> {
            });
        }
    }

    private static void handleArrowShots(Player player, ItemStack weaponStack, ItemStack arrowStack, double pullProgress) {
        Level world = player.level();
        ItemStack stackForProjectile = arrowStack.copy();
        if (!MultiBowHelper.handleArrowConsumption(player, weaponStack, arrowStack)) {
            MultiBowHelper.setArrowsLeft(weaponStack, 0);
            ((ArrowShootingHandler)player).titanfabric$shootsArrows(false);
            return;
        }

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS,
                1.0f, 1.0f / (world.getRandom().nextFloat() * 0.4f + 1.2f) + (float) pullProgress * 0.5f);
        AbstractArrow projectile = MultiBowHelper.prepareArrow(world, player, stackForProjectile,
                player.getXRot(), player.getYRot(), pullProgress, weaponStack);
        if (player.getAbilities().instabuild) {
            projectile.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        }
        world.addFreshEntity(projectile);
    }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
            super.appendHoverText(stack, context, display, tooltip, type);
            TitanFabricDyeProviders.applyExtendedTooltip(tooltip, "tooltip.titanfabric.MultiBowKeybind");
        }
    }

