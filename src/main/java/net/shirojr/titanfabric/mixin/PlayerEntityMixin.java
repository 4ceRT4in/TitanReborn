package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
    public abstract void awardStat(Stat<?> stat);

    @Shadow
    public abstract ItemCooldowns getCooldowns();

    @Shadow
    public abstract Inventory getInventory();

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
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

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void titanfabric$readNbt(ValueInput input, CallbackInfo ci) {
        titanfabric$shootsArrows(input.getBooleanOr("shoots_arrows", false));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void titanfabric$writeNbt(ValueOutput output, CallbackInfo ci) {
        output.putBoolean("shoots_arrows", titanfabric$isShootingArrows());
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
        return this.level() instanceof ServerLevel serverLevel
                && serverLevel.getGameRules().get(TitanFabricGamerules.DISABLE_SWIMMING);
    }


    @Inject(method = "getProjectile", at = @At("HEAD"), cancellable = true)
    private void titanfabric$handleArrowSelection(ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack selectedArrowStack = SelectableArrow.getSelectedArrowStack(stack, (Player) (Object) this);
        if (selectedArrowStack == null) return;
        // A selected inventory slot can change while the bow is being drawn.
        if (stack.getItem() instanceof NetheriteBowItem bow
                && !bow.getAllSupportedProjectiles().test(selectedArrowStack)) return;
        cir.setReturnValue(selectedArrowStack);
    }

    @Inject(method = "canCriticalAttack", at = @At("RETURN"), cancellable = true)
    private void titanfabric$diamondCriticalAttack(Entity target, CallbackInfoReturnable<Boolean> cir) {
        Player self = (Player) (Object) this;
        if (!(target instanceof LivingEntity livingEntity)) return;
        if (hasFullDiamondArmor(livingEntity)) {
            cir.setReturnValue(false);
            return;
        }
        if (livingEntity.getInvulnerableTime() > 10) return;

        ItemStack stack = self.getItemInHand(InteractionHand.MAIN_HAND);
        if (stack == null) return;
        boolean diamondWeapon = Arrays.asList(Items.DIAMOND_SWORD, TitanFabricItems.DIAMOND_SWORD, TitanFabricItems.DIAMOND_GREATSWORD).contains(stack.getItem())
                || stack.getItem() instanceof TitanFabricSpearItem spear && spear.getTier() == SpearTier.DIAMOND;
        if (diamondWeapon && self.getRandom().nextFloat() < 0.5F) {
            cir.setReturnValue(true);
        }
    }

    /**
     * Spears use the complete vanilla sweep path (cooldown, enchantment damage,
     * target filtering, sound and particles). Vanilla only enables that path for
     * swords, so extend that single eligibility decision to our spears.
     */
    @WrapOperation(method = "isSweepAttack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean titanfabric$allowSpearSweep(ItemStack stack, TagKey<net.minecraft.world.item.Item> tag,
                                                 Operation<Boolean> original) {
        return original.call(stack, tag) || tag == ItemTags.SWORDS && stack.getItem() instanceof TitanFabricSpearItem;
    }

    @Unique
    private boolean hasFullDiamondArmor(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET)
                && entity.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)
                && entity.getItemBySlot(EquipmentSlot.LEGS).is(Items.DIAMOND_LEGGINGS)
                && entity.getItemBySlot(EquipmentSlot.FEET).is(Items.DIAMOND_BOOTS);
    }

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void titanfabric$damageMixin(ServerLevel level, DamageSource source, float amount,
                                         CallbackInfoReturnable<Boolean> cir) {
        if (amount > 0.00001f && (this.getInvulnerableTime() <= 10 || amount > this.lastHurt)) {
            Player player = (Player) (Object) this;
            if (source.is(DamageTypes.WITHER) || source.is(DamageTypes.MAGIC)) {
                int citrinArmorCount = Math.min(4, ArmorHelper.getCitrinArmorCount(player));
                if (citrinArmorCount > 0) {
                    if (citrinArmorCount == 4) {
                        cir.setReturnValue(false);
                    } else {
                        if (EffectHelper.shouldEffectApply(player.level().getRandom(), citrinArmorCount)) {
                            this.setInvulnerableTime(20);
                            this.lastHurt = amount;
                            cir.setReturnValue(false);
                        }
                    }
                }
            }
        }
    }

    @ModifyConstant(method = "attack", constant = @Constant(floatValue = 1.5f))
    private float titanfabric$critChanges(float constant, Entity target) {
        Player player = (Player) (Object) this;
        ItemStack stack = player.getMainHandItem();
        float crit;
        if (stack.getItem() instanceof TitanFabricSwordItem titanFabricSwordItem) {
            crit = titanFabricSwordItem.getCritMultiplier();
        } else if (stack.getItem() instanceof TitanFabricSpearItem) {
            crit = 1.2f;
        } else if (stack.is(ItemTags.SWORDS)) {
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
            if (this.getCooldowns().isOnCooldown(stack)) {
                ci.cancel();
                return;
            }
            if (target.level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(TitanFabricGamerules.GREATSWORD_COOLDOWN)) {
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
        this.getCooldowns().addCooldown(stack, cooldown);
    }

    @Inject(method = "getAttackStrengthScale", at = @At("HEAD"), cancellable = true)
    private void titanfabric$getAttackCooldownProgressPerTickMixin(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (this.level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(TitanFabricGamerules.LEGACY_COMBAT)) {
            cir.setReturnValue(1.0F);
        }
    }

    @ModifyArg(method = "blockUsingItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/BlocksAttacks;disable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;FLnet/minecraft/world/item/ItemStack;)V"), index = 2)
    private float titanfabric$customShieldCooldown(float vanillaSeconds) {
        ItemStack blocking = ((Player) (Object) this).getItemBlockingWith();
        if (blocking != null && blocking.getItem() instanceof TitanFabricShieldItem shield) {
            return shield.getCooldown() / 20.0F;
        }
        return vanillaSeconds;
    }

    @Inject(method = "blockUsingItem", at = @At("HEAD"))
    private void titanfabric$criticalHitDisablesShield(ServerLevel level, LivingEntity attacker,
                                                        DamageSource source, float amount, boolean blocked,
                                                        CallbackInfo ci) {
        if (NetheriteBowItem.isNetheriteBowArrow(source)
                || !(source.getEntity() instanceof Player attackingPlayer)) return;
        boolean critical = attackingPlayer.fallDistance > 0.0F
                && !attackingPlayer.onGround()
                && !attackingPlayer.onClimbable()
                && !attackingPlayer.isInWater()
                && !attackingPlayer.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)
                && !attackingPlayer.isPassenger()
                && !attackingPlayer.isSprinting();
        if (!critical) return;
        Player target = (Player) (Object) this;
        ItemStack blockingItem = target.getItemBlockingWith();
        if (blockingItem == null || blockingItem.isEmpty()) return;
        target.getCooldowns().addCooldown(blockingItem, 100);
        target.stopUsingItem();
    }

    @Debug(export = true)
    @WrapOperation(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAbsorptionAmount()F", ordinal = 0))
    private float titanfabric$countConvertedDiamondAbsorption(Player instance, Operation<Float> original,
                                                             @Local(argsOnly = true) DamageSource source) {
        return DiamondAbsorptionHelper.getDamageableAbsorption(instance, source);
    }

    @WrapOperation(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setAbsorptionAmount(F)V"))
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
