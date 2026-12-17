package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricGamerules;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.util.effects.DiamondAbsorptionHelper;
import net.shirojr.titanfabric.item.custom.TitanFabricShieldItem;
import net.shirojr.titanfabric.item.custom.TitanFabricSwordItem;
import net.shirojr.titanfabric.item.custom.bow.NetheriteBowItem;
import net.shirojr.titanfabric.item.custom.material.TitanFabricToolMaterials;
import net.shirojr.titanfabric.item.custom.spear.SpearTier;
import net.shirojr.titanfabric.item.custom.spear.TitanFabricSpearItem;
import net.shirojr.titanfabric.util.effects.ArmorPlateType;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import net.shirojr.titanfabric.util.handler.ArrowShootingHandler;
import net.shirojr.titanfabric.util.items.ArmorHelper;
import net.shirojr.titanfabric.util.items.SelectableArrow;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;
import java.util.Map;

@Debug(export = true)
@Mixin(Player.class)
public abstract class PlayerEntityMixin extends LivingEntity implements ArrowShootingHandler {
    @Unique
    private static final EntityDataAccessor<Boolean> SHOOTING_ARROWS = SynchedEntityData.defineId(PlayerEntityMixin.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private int titanfabric$spearMeleeCooldownEnd;

    protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Shadow
    public abstract void incrementStat(Stat<?> stat);

    @Shadow
    public abstract ItemCooldowns getItemCooldownManager();

    @Shadow
    public abstract void remove(RemovalReason reason);

    @Shadow
    public abstract Inventory getInventory();

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    private void titanfabric$appendSelectedArrowDataTracker(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(SHOOTING_ARROWS, false);
    }

    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void titanfabric$disableSwimmingState(CallbackInfo ci) {
        if (this.level().isClientSide()) return;
        if (!titanfabric$isDisableSwimmingEnabledServer()) return;

        if (this.isSwimming()) {
            this.setSwimming(false);
        }
        if ((this.isInWater() || this.isUnderWater()) && this.isSprinting()) {
            this.setSprinting(false);
        }

        ci.cancel();
    }

    @Inject(method = "readCustomDataFromNbt", at = @At(value = "TAIL"))
    private void titanfabric$readNbt(CompoundTag nbt, CallbackInfo ci) {
        titanfabric$shootsArrows(nbt.getBoolean("shoots_arrows"));
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void titanfabric$writeNbt(CompoundTag nbt, CallbackInfo ci) {
        nbt.putBoolean("shoots_arrows", titanfabric$isShootingArrows());
    }

    @Override
    public boolean titanfabric$isShootingArrows() {
        return this.entityData.get(SHOOTING_ARROWS);
    }

    @Override
    public void titanfabric$shootsArrows(boolean shootsArrows) {
        this.entityData.set(SHOOTING_ARROWS, shootsArrows);
    }

    @Unique
    private boolean titanfabric$isDisableSwimmingEnabledServer() {
        return this.level().getGameRules().getBoolean(TitanFabricGamerules.DISABLE_SWIMMING);
    }


    @Inject(method = "getProjectileType", at = @At("HEAD"), cancellable = true)
    private void titanfabric$handleArrowSelection(ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack selectedArrowStack = SelectableArrow.getSelectedArrowStack(stack, (Player) (Object) this);
        if (selectedArrowStack == null) return;
        // A selected inventory slot can change while the bow is being drawn.
        if (stack.getItem() instanceof NetheriteBowItem bow
                && !bow.getAllSupportedProjectiles().test(selectedArrowStack)) return;
        cir.setReturnValue(selectedArrowStack);
    }

    @ModifyVariable(method = "attack(Lnet/minecraft/entity/Entity;)V", at = @At("STORE"), ordinal = 2)
    private boolean attack(boolean bl3, Entity target) {
        Player self = (Player) (Object) this;
        if (!(target instanceof LivingEntity livingEntity)) return bl3;
        if (hasFullDiamondArmor(livingEntity)) return false;
        if (livingEntity.invulnerableTime > 10.0F) return bl3;

        ItemStack stack = self.getItemInHand(InteractionHand.MAIN_HAND);
        if (stack == null) return bl3;
        boolean diamondWeapon = Arrays.asList(Items.DIAMOND_SWORD, TitanFabricItems.DIAMOND_SWORD, TitanFabricItems.DIAMOND_GREATSWORD).contains(stack.getItem())
                || stack.getItem() instanceof TitanFabricSpearItem spear && spear.getTier() == SpearTier.DIAMOND;
        if (diamondWeapon) {
            if (self.getRandom().nextFloat() < 0.5f) {
                return true;
            }
        }
        return bl3;
    }

    /**
     * Spears use the complete vanilla sweep path (cooldown, enchantment damage,
     * target filtering, sound and particles). Vanilla only enables that path for
     * {@link SwordItem}, so extend that single eligibility decision to our spears.
     */
    @ModifyVariable(method = "attack(Lnet/minecraft/entity/Entity;)V", at = @At("STORE"), ordinal = 3)
    private boolean titanfabric$allowSpearSweep(boolean original) {
        return original || this.getMainHandItem().getItem() instanceof TitanFabricSpearItem;
    }

    @Unique
    private boolean hasFullDiamondArmor(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET)
                && entity.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)
                && entity.getItemBySlot(EquipmentSlot.LEGS).is(Items.DIAMOND_LEGGINGS)
                && entity.getItemBySlot(EquipmentSlot.FEET).is(Items.DIAMOND_BOOTS);
    }

    @ModifyVariable(method = "damage", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float damage(float amount, DamageSource source) {
        Player player = (Player) (Object) this;
        if (!player.level().isClientSide()) {
            if (source != null && source.getDirectEntity() != null && source.getDirectEntity() instanceof LivingEntity attacker) {
                ItemStack mainIs = attacker.getMainHandItem();

                if (mainIs != null && mainIs.getItem() instanceof TieredItem) {
                    Tier toolMaterial = ((TieredItem) mainIs.getItem()).getTier();

                    Map<Tier, ArmorPlateType> armorPlateTypes = Map.of(
                            Tiers.DIAMOND, ArmorPlateType.DIAMOND,
                            Tiers.NETHERITE, ArmorPlateType.NETHERITE,
                            TitanFabricToolMaterials.CITRIN, ArmorPlateType.CITRIN,
                            TitanFabricToolMaterials.EMBER, ArmorPlateType.EMBER,
                            TitanFabricToolMaterials.LEGEND, ArmorPlateType.LEGEND
                    );
                    ArmorPlateType plateType = armorPlateTypes.get(toolMaterial);
                    if (plateType != null) {
                        int armorProb = 0;
                        if (armorProb > 0) {
                            float damageReduction = 0.025f * armorProb;
                            amount = amount * (1.0f - damageReduction);
                        }
                    }
                }
            }
        }

        return amount;
    }

    @Inject(method = "damage", at = @At(value = "TAIL", shift = At.Shift.BEFORE), cancellable = true)
    private void titanfabric$damageMixin(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (amount > 0.00001f && (this.invulnerableTime <= 10 || amount > this.lastHurt)) {
            Player player = (Player) (Object) this;
            if (source.is(DamageTypes.WITHER) || source.is(DamageTypes.MAGIC)) {
                int citrinArmorCount = Math.min(4, ArmorHelper.getCitrinArmorCount(player));
                if (citrinArmorCount > 0) {
                    if (citrinArmorCount == 4) {
                        cir.setReturnValue(false);
                    } else {
                        if (EffectHelper.shouldEffectApply(player.level().getRandom(), citrinArmorCount)) {
                            this.invulnerableTime = 20;
                            this.lastHurt = amount;
                            cir.setReturnValue(false);
                        }
                    }
                }
            }
        }
    }

    @ModifyConstant(method = "attack",
            constant = @Constant(floatValue = 1.5f),
            slice = @Slice(
                    to = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;getMovementSpeed()F")
            )
    )
    private float titanfabric$critChanges(float constant, Entity target) {
        Player player = (Player) (Object) this;
        ItemStack stack = player.getMainHandItem();
        float crit;
        if (stack.getItem() instanceof TitanFabricSwordItem titanFabricSwordItem) {
            crit = titanFabricSwordItem.getCritMultiplier();
        } else if (stack.getItem() instanceof TitanFabricSpearItem) {
            crit = 1.2f;
        } else if (stack.getItem() instanceof SwordItem) {
            crit = 1.2f;
        } else {
            crit = constant;
        }
        int pieces = 0;
        if (target instanceof LivingEntity living) {
            if (living.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET)) pieces++;
            if (living.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)) pieces++;
            if (living.getItemBySlot(EquipmentSlot.LEGS).is(Items.DIAMOND_LEGGINGS)) pieces++;
            if (living.getItemBySlot(EquipmentSlot.FEET).is(Items.DIAMOND_BOOTS)) pieces++;
        }
        float reduction = Math.max(0f, 1f - 0.25f * pieces);
        float endCrit = Math.max(0f, crit - 1f);
        return 1f + endCrit * reduction;
    }

    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void titanfabric$coolDownChanges(Entity target, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        ItemStack stack = player.getMainHandItem();

        int cooldown = 0;
        if (stack.getItem() instanceof TitanFabricSwordItem titanFabricSwordItem) {
            if (this.getItemCooldownManager().isOnCooldown(titanFabricSwordItem)) {
                ci.cancel();
                return;
            }
            if (!target.level().isClientSide() && target.level().getGameRules().getBoolean(TitanFabricGamerules.GREATSWORD_COOLDOWN)) {
                cooldown = titanFabricSwordItem.getCooldownTicks();
            }
        } else if (stack.getItem() instanceof TitanFabricSpearItem) {
            if (this.tickCount < this.titanfabric$spearMeleeCooldownEnd) {
                ci.cancel();
                return;
            }
            this.titanfabric$spearMeleeCooldownEnd = this.tickCount + 6;
            if (!player.level().isClientSide()) {
                // Keep the six-tick melee cooldown visible without shortening an active throw cooldown.
                if (!TitanFabricSpearItem.hasSpearCooldown(player)) {
                    TitanFabricSpearItem.setSpearCooldown(player, 6);
                }
            }
            return;
        }
        if (cooldown <= 0) return;
        this.getItemCooldownManager().addCooldown(stack.getItem(), cooldown);
    }

    @Inject(method = "getAttackCooldownProgressPerTick", at = @At("HEAD"), cancellable = true)
    private void titanfabric$getAttackCooldownProgressPerTickMixin(CallbackInfoReturnable<Float> cir) {
        if (this.level().getGameRules().getBoolean(TitanFabricGamerules.LEGACY_COMBAT)) {
            cir.setReturnValue(Float.MIN_NORMAL);
        }
    }

    @Inject(method = "damageShield", at = @At("HEAD"))
    private void titanfabric$damageShield(float amount, CallbackInfo ci) {
        if (!(this.useItem.getItem() instanceof TitanFabricShieldItem)) return;
        if (amount < 3.0f) return;
        if (!level().isClientSide()) this.incrementStat(Stats.ITEM_USED.get(this.useItem.getItem()));
        int i = 1 + Mth.floor(amount);
        InteractionHand hand = this.getUsedItemHand();
        this.useItem.hurtAndBreak(i, this, LivingEntity.getSlotForHand(hand));
        if (!this.useItem.isEmpty()) return;

        if (hand == InteractionHand.MAIN_HAND) this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        else this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        this.useItem = ItemStack.EMPTY;
        this.playSound(SoundEvents.SHIELD_BREAK, 0.8F, 0.8F + level().random.nextFloat() * 0.4F);
    }

    @Inject(method = "disableShield", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/ItemCooldownManager;set(Lnet/minecraft/item/Item;I)V"))
    public void titanfabric$disableNeMuelchShield(CallbackInfo ci) {
        this.getItemCooldownManager().addCooldown(TitanFabricItems.DIAMOND_SHIELD.asItem(), 80);
        this.getItemCooldownManager().addCooldown(TitanFabricItems.LEGEND_SHIELD.asItem(), 60);
        this.getItemCooldownManager().addCooldown(TitanFabricItems.NETHERITE_SHIELD.asItem(), 40);
    }

    @Debug(export = true)
    @WrapOperation(method = "applyDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;getAbsorptionAmount()F", ordinal = 0))
    private float titanfabric$countConvertedDiamondAbsorption(Player instance, Operation<Float> original,
                                                             @Local(argsOnly = true) DamageSource source) {
        return DiamondAbsorptionHelper.getDamageableAbsorption(instance, source);
    }

    @WrapOperation(method = "applyDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;setAbsorptionAmount(F)V"))
    private void titanfabric$trackAbsorptionDamage(Player instance, float amount, Operation<Void> original,
                                                   @Local(argsOnly = true) DamageSource source) {
        float before = instance.getAbsorptionAmount();
        float convertedAmount = DiamondAbsorptionHelper.preserveConvertedDiamondAbsorption(
                instance, source, before, amount
        );
        original.call(instance, convertedAmount);
        DiamondAbsorptionHelper.recordAbsorptionDamage(instance, source, before, amount);
    }
}
