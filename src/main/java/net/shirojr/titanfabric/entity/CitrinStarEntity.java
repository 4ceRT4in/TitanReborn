package net.shirojr.titanfabric.entity;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.shirojr.titanfabric.access.StatusEffectInstanceAccessor;
import net.shirojr.titanfabric.init.TitanFabricEntities;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.util.BiDirectionalLookup;
import net.shirojr.titanfabric.util.effects.WeaponEffect;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CitrinStarEntity extends ThrowableItemProjectile {

    private final List<Holder<MobEffect>> changedEffects = new ArrayList<>();

    public CitrinStarEntity(EntityType<? extends ThrowableItemProjectile> type, Level world) {
        super(type, world);
    }

    public CitrinStarEntity(Level world, LivingEntity owner) {
        super(TitanFabricEntities.CITRIN_STAR, owner, world, TitanFabricItems.CITRIN_STAR.getDefaultInstance());
    }

    @Override
    protected Item getDefaultItem() {
        return TitanFabricItems.CITRIN_STAR;
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            if (!this.isRemoved()) {
                this.discard();
            }
        }
    }

    private Holder<MobEffect> updateStatusEffects(LivingEntity livingEntity, Holder<MobEffect> statusEffect) {
        if (!level().isClientSide()) {
            boolean unchanged = livingEntity.hasEffect(statusEffect) && !this.changedEffects.contains(statusEffect);
            if (unchanged) {
                Holder<MobEffect> oppositeEffect = getEffectOpposites().getOpposite(statusEffect);
                if (oppositeEffect == null) return null;

                MobEffectInstance oldEffectInstance = livingEntity.getEffect(statusEffect);
                if (!(oldEffectInstance instanceof StatusEffectInstanceAccessor accessor)) return null;
                MobEffectInstance previousEffect = accessor.titanfabric$getPreviousStatusEffect();
                if (previousEffect != null) {
                    return null;
                }

                int oldDuration = oldEffectInstance.getDuration();
                int newDuration = Math.min(oldDuration, 200); // Use 200 ticks or the old duration if it's less

                MobEffectInstance newEffectInstance = new MobEffectInstance(
                        oppositeEffect,
                        newDuration,
                        oldEffectInstance.getAmplifier()
                );

                livingEntity.removeEffect(statusEffect);

                // Only set the previous status effect if the old duration is 10 seconds or more
                if (oldDuration >= 200) {
                    StatusEffectInstanceAccessor newAccessor = (StatusEffectInstanceAccessor) newEffectInstance;
                    if (newAccessor != null) {
                        newAccessor.titanfabric$setPreviousStatusEffect(new MobEffectInstance(oldEffectInstance));
                        livingEntity.addEffect((MobEffectInstance) newAccessor);
                    } else {
                        livingEntity.addEffect(newEffectInstance);
                    }
                } else {
                    // No need to set the previous status effect; it cancels out
                    livingEntity.addEffect(newEffectInstance);
                }

                this.changedEffects.add(oppositeEffect);
                return oppositeEffect;
            }

        }
        return null;
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);

        Entity entity = entityHitResult.getEntity();
        if (!(entityHitResult.getEntity().level() instanceof ServerLevel serverWorld)) return;
        if (entity instanceof LivingEntity target) {
            List<Integer> particleColors = new ArrayList<>();
            for (var entry : getEffectOpposites().getDataMap().entrySet()) {
                Holder<MobEffect> effect = entry.getKey();
                Holder<MobEffect> oppositeEffect = entry.getValue();
                Holder<MobEffect> appliedEffect = updateStatusEffects(target, effect);
                if (appliedEffect != null) {
                    particleColors.add(appliedEffect.value().getColor());
                }
                Holder<MobEffect> appliedOppositeEffect = updateStatusEffects(target, oppositeEffect);
                if (appliedOppositeEffect != null) {
                    particleColors.add(appliedOppositeEffect.value().getColor());
                }
            }
            if (target.isOnFire()) {
                entity.clearFire();
                target.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0));
                particleColors.add(MobEffects.FIRE_RESISTANCE.value().getColor());
            } else if (target.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                target.removeEffect(MobEffects.FIRE_RESISTANCE);
                target.igniteForSeconds(10);
                particleColors.add(WeaponEffect.FIRE.getColor());
            }
            for (int i = 0; i < 32; ++i) {
                if (particleColors.isEmpty()) {
                    serverWorld.sendParticles(
                            ParticleTypes.END_ROD,
                            target.getX(),
                            this.getY(),
                            target.getZ(),
                            1,
                            this.random.nextGaussian() * 0.3D, this.random.nextGaussian() * 0.3D,
                            this.random.nextGaussian() * 0.3D,
                            0.0D
                    );
                    continue;
                }

                int color = particleColors.get(this.random.nextInt(particleColors.size()));
                float red = (float) (color >> 16 & 255) / 255.0F;
                float green = (float) (color >> 8 & 255) / 255.0F;
                float blue = (float) (color & 255) / 255.0F;

                serverWorld.sendParticles(
                        ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, red, green, blue),
                        target.getX(),
                        this.getY(),
                        target.getZ(),
                        1,
                        this.random.nextGaussian() * 0.3D, this.random.nextGaussian() * 0.3D,
                        this.random.nextGaussian() * 0.3D,
                        0.0D
                );
            }

            this.changedEffects.clear();
        }
    }

    @Override
    public void tick() {
        Entity entity = this.getOwner();
        if (entity instanceof Player && !entity.isAlive()) {
            this.discard();
        } else {
            super.tick();
        }
    }

    private BiDirectionalLookup<Holder<MobEffect>> getEffectOpposites() {
        Set<Pair<Holder<MobEffect>, Holder<MobEffect>>> opposites = new HashSet<>();
        opposites.add(Pair.of(MobEffects.BLINDNESS, MobEffects.NIGHT_VISION));
        opposites.add(Pair.of(MobEffects.POISON, MobEffects.REGENERATION));
        opposites.add(Pair.of(MobEffects.WEAKNESS, MobEffects.STRENGTH));
        opposites.add(Pair.of(MobEffects.SLOWNESS, MobEffects.SPEED));
        return new BiDirectionalLookup<>(opposites);
    }
}
