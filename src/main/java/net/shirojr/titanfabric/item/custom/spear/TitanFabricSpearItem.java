package net.shirojr.titanfabric.item.custom.spear;

import net.shirojr.titanfabric.entity.SpearEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.item.custom.material.TitanFabricToolMaterials;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.entity.attribute.ExtendedEntityAttributes;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import net.shirojr.titanfabric.util.effects.WeaponEffect;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.effects.WeaponEffectType;
import net.shirojr.titanfabric.util.items.Anvilable;
import net.shirojr.titanfabric.util.items.WeaponEffectCrafting;
import net.shirojr.titanfabric.util.items.ToolTipHelper;

import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public class TitanFabricSpearItem extends TridentItem implements WeaponEffectCrafting, Anvilable {
    public static final int MIN_THROW_CHARGE = 10;
    private static final Identifier BASE_CRIT_MODIFIER_ID = TitanFabric.getId("base_crit_modifier");
    private final SpearTier tier;

    public TitanFabricSpearItem(SpearTier tier, Item.Properties settings) {
        super(settings(tier, settings));
        this.tier = tier;
    }

    private static Item.Properties settings(SpearTier tier, Item.Properties settings) {
        settings.stacksTo(1)
                .component(DataComponents.TOOL, TridentItem.createToolProperties())
                .enchantable(tier.material().getEnchantmentValue())
                .attributes(attributes(tier.material(), tier.damage()));
        if (tier.durability() > 0) {
            settings.durability(tier.durability())
                    .repairable(tier.material().toToolMaterial().repairItems());
        }
        if (tier.innateEffect() != null) {
            settings.component(TitanFabricDataComponents.WEAPON_EFFECTS, new HashSet<>(Set.of(
                    new WeaponEffectData(WeaponEffectType.INNATE_EFFECT, tier.innateEffect(), 2)
            )));
        }
        return settings;
    }

    private static ItemAttributeModifiers attributes(TitanFabricToolMaterials material, int damage) {
        return ItemAttributeModifiers.builder()
                // Attribute tooltips include the player's intrinsic one attack-damage point.
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, damage - 1.0 + material.getAttackDamageBonus(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -3.2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(ExtendedEntityAttributes.GENERIC_CRIT_MODIFIER, new AttributeModifier(BASE_CRIT_MODIFIER_ID, 1.2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override public ItemUseAnimation getUseAnimation(ItemStack stack) { return ItemUseAnimation.SPEAR; }
    @Override public int getUseDuration(ItemStack stack, LivingEntity user) { return 72000; }
    public SpearTier getTier() { return tier; }

    public static boolean isThrowLocked(Player player, ItemStack stack) {
        return stack.getItem() instanceof TitanFabricSpearItem && hasSpearCooldown(player);
    }

    public static boolean hasSpearCooldown(Player player) {
        for (Item item : TitanFabricItems.ALL_ITEMS) {
            if (item instanceof TitanFabricSpearItem && player.getCooldowns().isOnCooldown(item.getDefaultInstance())) return true;
        }
        return false;
    }

    public static void setSpearCooldown(Player player, int ticks) {
        for (Item item : TitanFabricItems.ALL_ITEMS) {
            if (item instanceof TitanFabricSpearItem) player.getCooldowns().addCooldown(item.getDefaultInstance(), ticks);
        }
    }

    public static void clearSpearCooldown(Player player) {
        for (Item item : TitanFabricItems.ALL_ITEMS) {
            if (item instanceof TitanFabricSpearItem) player.getCooldowns().removeCooldown(BuiltInRegistries.ITEM.getKey(item));
        }
    }

    @Override public List<WeaponEffect> supportedEffects() { return tier.supportedEffects(); }
    @Override public WeaponEffectData getBaseEffect() { return tier.innateEffect() == null ? null : new WeaponEffectData(WeaponEffectType.INNATE_EFFECT, tier.innateEffect(), 2); }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        if (tier.innateEffect() != null) EffectHelper.applyEffectToStack(stack, getBaseEffect(), false);
        return stack;
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (hasSpearCooldown(user)) return InteractionResult.FAIL;
        user.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof Player player) || getUseDuration(stack, user) - remainingUseTicks < MIN_THROW_CHARGE
                || hasSpearCooldown(player)) return false;
        if (world.isClientSide()) return true;
        ItemStack thrown = stack.copy();
        thrown.setCount(1);
        SpearEntity entity = new SpearEntity(world, player, thrown, tier, player.getUsedItemHand());
        // Calculate the direction directly from the player's rotation. The generic
        // trident helper is unreliable at the lower end of the pitch range because
        // it also mixes in the owner's movement before the projectile is spawned.
        Vec3 throwVelocity = player.getViewVector(1.0f).normalize().scale(2.5f);
        if (!player.onGround()) {
            throwVelocity = throwVelocity.add(player.getDeltaMovement());
        }
        entity.setDeltaMovement(throwVelocity);
        world.addFreshEntity(entity);
        world.playSound(null, entity, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0f, 1.0f);
        setSpearCooldown(player, tier.throwCooldown());
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(tier.nameColor());
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.level().isClientSide()) {
            target.level().playSound(null, target, SoundEvents.TRIDENT_HIT,
                    SoundSource.PLAYERS, 1.0f, 1.0f);
        }
        EffectHelper.applyWeaponEffectsOnTarget(target.level(), stack, target);
        super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag type) {
        if (tier.innateEffect() != null) {
            tooltip.accept(Component.translatable("tooltip.titanfabric.spear.innate." + tier.innateEffect().getId()));
        } else if (tier == SpearTier.DIAMOND) {
            tooltip.accept(Component.translatable("tooltip.titanfabric.spear.innate.crit"));
        }
        List<Component> effectLines = new ArrayList<>();
        ToolTipHelper.appendSwordToolTip(effectLines, stack);
        effectLines.forEach(tooltip);
        tooltip.accept(Component.empty());
        tooltip.accept(Component.translatable(
                "tooltip.titanfabric.spear.cooldown",
                Component.literal(Integer.toString(tier.throwCooldown() / 20)).withStyle(ChatFormatting.WHITE)
        ).withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.empty());
        super.appendHoverText(stack, context, display, tooltip, type);
    }

    public boolean isLegendary() {
        return this.tier == SpearTier.LEGEND;
    }
}
