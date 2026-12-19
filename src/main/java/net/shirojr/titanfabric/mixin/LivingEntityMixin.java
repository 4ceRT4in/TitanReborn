package net.shirojr.titanfabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.shirojr.titanfabric.access.HealthAccessor;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Containers;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.shirojr.titanfabric.access.EntityAccessor;
import net.shirojr.titanfabric.access.StatusEffectInstanceAccessor;
import net.shirojr.titanfabric.cca.component.DiamondAbsorptionComponent;
import net.shirojr.titanfabric.cca.component.ExtendedInventoryComponent;
import net.shirojr.titanfabric.effect.ImmunityEffect;
import net.shirojr.titanfabric.effect.RecoveryStatusEffect;
import net.shirojr.titanfabric.init.TitanFabricDamageTypes;
import net.shirojr.titanfabric.init.TitanFabricGamerules;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import net.shirojr.titanfabric.item.custom.TitanFabricSwordItem;
import net.shirojr.titanfabric.item.custom.bow.NetheriteBowItem;
import net.shirojr.titanfabric.item.custom.spear.TitanFabricSpearItem;
import net.shirojr.titanfabric.item.custom.misc.ParachuteItem;
import net.shirojr.titanfabric.util.effects.DiamondAbsorptionHelper;
import net.shirojr.titanfabric.util.items.ArmorHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements HealthAccessor {
    @Shadow
    public abstract boolean canHaveStatusEffect(MobEffectInstance effect);

    @WrapOperation(
            method = "damage",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;hasStatusEffect(Lnet/minecraft/registry/entry/RegistryEntry;)Z"
            )
    )
    private boolean titanfabric$normalFireResistanceDoesNotBlockSoulFire(
            LivingEntity instance, Holder<MobEffect> effect, Operation<Boolean> original
    ) {
        boolean hasEffect = original.call(instance, effect);
        if (!hasEffect || !effect.equals(MobEffects.FIRE_RESISTANCE)
                || !((EntityAccessor) instance).titanfabric$isSoulBurning()) {
            return hasEffect;
        }
        MobEffectInstance fireResistance = instance.getEffect(MobEffects.FIRE_RESISTANCE);
        return fireResistance != null && fireResistance.getAmplifier() > 0;
    }

    @Shadow
    protected abstract void onStatusEffectUpgraded(MobEffectInstance effect, boolean reapplyEffect, @Nullable Entity source);

    @Shadow
    @Final
    private Map<Holder<MobEffect>, MobEffectInstance> activeStatusEffects;

    @Shadow
    protected abstract void onStatusEffectApplied(MobEffectInstance effect, @Nullable Entity source);

    @Shadow
    public abstract void setHealth(float health);

    @Shadow
    public abstract float getHealth();

    @Shadow
    public abstract float getMaxHealth();

    @Inject(method = "onStatusEffectApplied", at = @At("TAIL"), cancellable = true)
    private void onStatusEffectApplied(MobEffectInstance effect, Entity source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        MobEffect statusEffect = effect.getEffect().value();
        if (statusEffect.getCategory() != MobEffectCategory.HARMFUL) return;
        ImmunityEffect.checkAndBlockNegativeEffect(self, effect);
        if (ImmunityEffect.getBlockedEffects(self.getUUID()) == statusEffect) {
            self.removeEffect(effect.getEffect());
            ci.cancel();
        }
    }

    @Unique
    @Nullable
    private Float titanfabric$restorePoint = null;

    @Override
    public void titanfabric$setRestorePoint(Float restorePoint) {
        this.titanfabric$restorePoint = restorePoint;
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void titanfabric$tick(CallbackInfo callback) {
        if (this.titanfabric$restorePoint != null) {
            if (this.titanfabric$restorePoint > 0 && this.titanfabric$restorePoint > this.getHealth()) {
                this.setHealth(this.titanfabric$restorePoint);
            }
            this.titanfabric$setRestorePoint(null);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
    private void titanfabric$readAdditionalSaveData(ValueInput input, CallbackInfo ci) {
        float savedHealth = input.getFloatOr("Health", 0.0F);
        if (savedHealth > this.getMaxHealth()) {
            titanfabric$restorePoint = savedHealth;
        }
    }

    @Inject(method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z", cancellable = true, at = @At("HEAD"))
    private void titanfabric$addStatusEffect(MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (LivingEntity) (Object) this;
        if (effect.getEffect().value() instanceof RecoveryStatusEffect incomingRecovery) {
            for (MobEffectInstance activeEffect : List.copyOf(activeStatusEffects.values())) {
                if (!(activeEffect.getEffect().value() instanceof RecoveryStatusEffect activeRecovery)) continue;
                if (incomingRecovery.getProfile().getMaxBufferAmount() <= activeRecovery.getProfile().getMaxBufferAmount()) continue;
                ((LivingEntity) (Object) this).removeEffect(activeEffect.getEffect());
            }
        }
        if (!(entity instanceof Player player))
            return;
        if (!canHaveStatusEffect(effect))
            return;

        List<Holder<MobEffect>> blockedEffectList = List.of(MobEffects.BLINDNESS, MobEffects.POISON, MobEffects.WEAKNESS, MobEffects.WITHER, MobEffects.SLOWNESS);

        if (!blockedEffectList.contains(effect.getEffect())) return;


        int effectDuration = switch (ArmorHelper.getCitrinArmorCount(player)) {
            case 1 -> (int) (effect.getDuration() * 0.75);
            case 2 -> (int) (effect.getDuration() * 0.5);
            case 3 -> (int) (effect.getDuration() * 0.25);
            case 4 -> 0;
            default -> effect.getDuration();
        };

        MobEffectInstance newStatusEffectInstance = new MobEffectInstance(
                effect.getEffect(),
                effectDuration,
                effect.getAmplifier(),
                effect.isAmbient(),
                effect.isVisible(),
                effect.showIcon()
        );

        // Copy over the previous effect data if it exists
        StatusEffectInstanceAccessor originalAccessor = (StatusEffectInstanceAccessor) effect;
        StatusEffectInstanceAccessor newAccessor = (StatusEffectInstanceAccessor) newStatusEffectInstance;
        if (originalAccessor.titanfabric$getPreviousStatusEffect() != null) {
            newAccessor.titanfabric$setPreviousStatusEffect(
                    new MobEffectInstance(originalAccessor.titanfabric$getPreviousStatusEffect())
            );
        }

        MobEffectInstance statusEffectInstance = activeStatusEffects.get(effect.getEffect());

        if (statusEffectInstance == null) {
            activeStatusEffects.put(newStatusEffectInstance.getEffect(), newStatusEffectInstance);
            onStatusEffectApplied(newStatusEffectInstance, source);
            cir.setReturnValue(true);
            return;
        }
        if (newStatusEffectInstance != null && statusEffectInstance.update(newStatusEffectInstance)) {
            onStatusEffectUpgraded(statusEffectInstance, true, source);
            cir.setReturnValue(true);
        } else if (statusEffectInstance.update(effect)) {
            onStatusEffectUpgraded(statusEffectInstance, true, source);
            cir.setReturnValue(true);
        }
        cir.setReturnValue(false);
    }

    @WrapOperation(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getFinalGravity()D"))
    private double modifyGravityForParachute(LivingEntity instance, Operation<Double> original) {
        if (instance.isInWater() || instance.getDeltaMovement().y() >= 0 || !ParachuteItem.isParachuteActivated(instance)) {
            return original.call(instance);
        }
        instance.resetFallDistance();
        return 0.002;
    }

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void titanfabric$reduceEmberDamageTickChance(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.level() == null || entity.level().isClientSide()) return;
        if (amount <= 0) return;

        int emberArmorCount = ArmorHelper.getEmberArmorCount(entity);
        if (emberArmorCount <= 0) return;
        if (!titanfabric$isEmberTickAffectedDamage(source)) return;

        float avoidChance = Math.min(1.0f, 0.25f * emberArmorCount);
        if (entity.getRandom().nextFloat() < avoidChance) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "onStatusEffectRemoved", at = @At("TAIL"))
    private void titanfabric$onStatusEffectRemoved(MobEffectInstance effect, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide()) return;
        if (effect.getEffect().equals(TitanFabricStatusEffects.DIAMOND_ABSORPTION)) {
            DiamondAbsorptionComponent diamondAbsorptionComponent = DiamondAbsorptionComponent.get(self);
            boolean preserveConvertedAbsorption = diamondAbsorptionComponent.consumePreserveAbsorptionOnRemoval();
            float preservedAbsorption = preserveConvertedAbsorption
                    ? self.getAbsorptionAmount()
                    : titanfabric$getVanillaAbsorptionToPreserve(self);

            diamondAbsorptionComponent.setDiamondAbsorptionAmount(0.0f, true);
            diamondAbsorptionComponent.setEffectAbsorptionAmount(0.0f, true);
            self.setAbsorptionAmount(preservedAbsorption);

            if (preservedAbsorption <= 0.01f) {
                DiamondAbsorptionHelper.clearMaxAbsorptionModifier(self);
            } else {
                DiamondAbsorptionHelper.applyMaxAbsorptionModifier(self.getAttributes(), preservedAbsorption);
            }
            return;
        }
        if (!effect.getEffect().equals(TitanFabricStatusEffects.IMMUNITY)) return;
        ImmunityEffect.resetImmunity(self);
    }

    @ModifyVariable(method = "damage", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float modifyDamageAmount(float amount, DamageSource source) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.level() == null || entity.level().isClientSide() || source == null) return amount;

        if (source.is(DamageTypeTags.IS_FIRE)) {
            double[] totalArmor = {0};
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
                entity.getItemBySlot(slot).forEachModifier(slot, (attribute, modifier) -> {
                    if (attribute.equals(Attributes.ARMOR)) totalArmor[0] += modifier.amount();
                });
            }
            if (totalArmor[0] > 0) {
                float multiplier = 1.0F - (float) (totalArmor[0] * 0.04F);
                multiplier = Math.max(0.0F, multiplier);
                amount = (amount * multiplier) + 0.5F;
            }
        }

        int emberArmorCount = ArmorHelper.getEmberArmorCount(entity);
        if (emberArmorCount <= 0) return amount;
        if (!source.is(net.minecraft.world.damagesource.DamageTypes.LAVA)) return amount;

        float damageMultiplier = Math.max(0.0f, 1.0f - (0.25f * emberArmorCount));
        return amount * damageMultiplier;
    }

    @Unique
    private boolean titanfabric$isEmberTickAffectedDamage(@Nullable DamageSource source) {
        if (source == null) return false;
        return source.is(net.minecraft.world.damagesource.DamageTypes.LAVA)
                || source.is(net.minecraft.world.damagesource.DamageTypes.HOT_FLOOR)
                || source.is(DamageTypeTags.IS_FIRE);
    }

    @Unique
    private static float titanfabric$getVanillaAbsorptionToPreserve(LivingEntity entity) {
        MobEffectInstance absorptionEffect = entity.getEffect(MobEffects.ABSORPTION);
        if (absorptionEffect == null) return 0.0f;
        return Math.min(entity.getAbsorptionAmount(), DiamondAbsorptionHelper.getVanillaAbsorptionAmount(absorptionEffect.getAmplifier()));
    }

    @ModifyVariable(method = "applyMovementInput", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private Vec3 titanfabric$applyMovementInputMixin(Vec3 original) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.getDeltaMovement().y() < 0 && ParachuteItem.isParachuteActivated(entity)) {
            return new Vec3(original.x(), original.y(), 0.98D);
        }
        return original;
    }

    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void titanfabric$matchHandSwingWithItemCooldown(CallbackInfoReturnable<Integer> cir) {
        if (!((LivingEntity) (Object) this instanceof Player player)) return;
        ItemStack stack = player.getMainHandItem();
        int defaultCooldown = cir.getReturnValue();
        if (stack.getItem() instanceof TitanFabricSwordItem titanFabricSwordItem) {
            cir.setReturnValue(defaultCooldown + titanFabricSwordItem.getCooldownTicks());
        } else if (stack.getItem() instanceof TitanFabricSpearItem) {
            cir.setReturnValue(defaultCooldown + 6);
        }
    }

    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
    private void isPushable(CallbackInfoReturnable<Boolean> cir) {
        if (((LivingEntity) (Object) this) instanceof Player) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
    private void pushAwayFrom(Entity entity, CallbackInfo ci) {
        if (entity instanceof Player player) {
            if (player.level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(TitanFabricGamerules.LEGACY_COMBAT)) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "blockedByShield", at = @At("HEAD"))
    private void blockedByShield(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (NetheriteBowItem.isNetheriteBowArrow(source)) return;
        LivingEntity self = (LivingEntity) (Object) this;

        if (source.getEntity() instanceof Player attacker) {
            if (self instanceof Player target) {
                // If the target is blocking and holding a shield
                boolean isCrit = attacker.fallDistance > 0.0F
                        && !attacker.onGround()
                        && !attacker.onClimbable()
                        && !attacker.isInWater()
                        && !attacker.hasEffect(MobEffects.BLINDNESS)
                        && !attacker.isPassenger()
                        && !attacker.isSprinting();
                if (isCrit) {
                    if (target.isBlocking()) {
                        ItemStack blockingItem = target.getItemBlockingWith();
                        if (!blockingItem.isEmpty()) {
                            target.getCooldowns().addCooldown(blockingItem, 100);
                            target.stopUsingItem();
                        }
                    }
                }

            }
        }
    }

    @ModifyVariable(method = "setOnFireForTicks", at = @At("HEAD"), argsOnly = true)
    private int handleFireTicksForArmor(int ticks) {
        if (ticks <= 0) return ticks;

        int emberArmorCount = ArmorHelper.getEmberArmorCount((LivingEntity) (Object) this);
        if (emberArmorCount <= 0) return ticks;

        float durationMultiplier = Math.max(0.0f, 1.0f - (0.25f * emberArmorCount));
        return Math.max(0, Math.round(ticks * durationMultiplier));
    }

    @Inject(method = "dropInventory", at = @At("HEAD"))
    private void dropExtendedInventories(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        ExtendedInventoryComponent entityExtendedInventory = ExtendedInventoryComponent.getEntity(entity);
        if (entityExtendedInventory.shouldDropInventory()) {
            Containers.dropContents(entity.level(), entity, entityExtendedInventory.getInventory());
            entityExtendedInventory.getInventory().clearContent();
            entityExtendedInventory.sync();
        }

        PlayerTeam team = entity.getTeam();
        if (team == null) return;
        ExtendedInventoryComponent teamExtendedInventory = ExtendedInventoryComponent.getTeam(team);
        if (teamExtendedInventory.shouldDropInventory()) {
            Containers.dropContents(entity.level(), entity, teamExtendedInventory.getInventory());
            teamExtendedInventory.getInventory().clearContent();
            teamExtendedInventory.sync();
        }
    }

    @ModifyConstant(method = "modifyAppliedDamage", constant = @Constant(intValue = 5))
    private int modifyAppliedDamageInt5(int original) {
        return 3;
    }

    @ModifyConstant(method = "modifyAppliedDamage", constant = @Constant(intValue = 25))
    private int modifyAppliedDamageInt25(int original) {
        return 20;
    }

    @ModifyConstant(method = "modifyAppliedDamage", constant = @Constant(floatValue = 25.0F))
    private float modifyAppliedDamageFloat25(float original) {
        return 20.0F;
    }

    @WrapOperation(method = "applyDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getAbsorptionAmount()F", ordinal = 0))
    private float titanfabric$countConvertedDiamondAbsorption(LivingEntity instance, Operation<Float> original,
                                                             @Local(argsOnly = true) DamageSource source) {
        return DiamondAbsorptionHelper.getDamageableAbsorption(instance, source);
    }

    @WrapOperation(method = "applyDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;setAbsorptionAmount(F)V", ordinal = 0))
    private void titanfabric$trackAbsorptionDamage(LivingEntity instance, float absorptionAmount, Operation<Void> original,
                                                   @Local(argsOnly = true) DamageSource source) {
        float before = instance.getAbsorptionAmount();
        float convertedAmount = DiamondAbsorptionHelper.preserveConvertedDiamondAbsorption(
                instance, source, before, absorptionAmount
        );
        original.call(instance, convertedAmount);
        DiamondAbsorptionHelper.recordAbsorptionDamage(instance, source, before, absorptionAmount);
    }

    @WrapOperation(method = "applyDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;setAbsorptionAmount(F)V", ordinal = 1))
    private void titanfabric$keepDiamondAbsorptionAfterHealthDamage(LivingEntity instance, float absorptionAmount,
                                                                    Operation<Void> original,
                                                                    @Local(argsOnly = true) DamageSource source) {
        boolean trackedDiamondAbsorption = DiamondAbsorptionComponent.get(instance).getEffectAbsorptionAmount() > 0.01f;
        if (DiamondAbsorptionHelper.isFrostburn(source) || trackedDiamondAbsorption) return;
        original.call(instance, absorptionAmount);
    }

    @Debug(export = true)
    @Inject(method = "getEquipmentChanges",
            at = @At(
                    value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;applyAttributeModifiers(Lnet/minecraft/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V",
                    ordinal = 0,
                    shift = At.Shift.AFTER
            )
    )
    private void afterEquipmentChanges(CallbackInfoReturnable<Map<EquipmentSlot, ItemStack>> cir) {
        /*LivingEntity livingEntity = (LivingEntity) (Object) this;
        FrostburnComponent frostburnComponent = FrostburnComponent.get(livingEntity);
        frostburnComponent.setPhase(FrostburnComponent.Phase.INCREASE);*/
    }
}
