package net.shirojr.titanfabric.entity;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** Area cloud created by an Ember Barrel Bomb. */
public class EmberBarrelCloudEntity extends AreaEffectCloud {
    private static final int BURN_DURATION_TICKS = 10 * 20;

    public EmberBarrelCloudEntity(Level world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;

        double radius = getRadius();
        level().getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(radius),
                entity -> entity.distanceToSqr(getX(), entity.getY(), getZ()) <= radius * radius)
                .forEach(entity -> entity.igniteForSeconds(BURN_DURATION_TICKS / 20));
    }
}
