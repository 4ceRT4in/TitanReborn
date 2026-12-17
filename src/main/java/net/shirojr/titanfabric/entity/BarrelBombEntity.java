package net.shirojr.titanfabric.entity;

import net.shirojr.titanfabric.init.TitanFabricEntities;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricBlocks;

/** Shared fuse and non-griefing explosion implementation for both barrel variants. */
public class BarrelBombEntity extends PrimedTnt {
    public enum Type { CITRIN, EMBER }
    private Type type = Type.CITRIN;

    public BarrelBombEntity(EntityType<? extends BarrelBombEntity> entityType, Level world) { super(entityType, world); }
    public BarrelBombEntity(Level world, double x, double y, double z, LivingEntity owner, Type type) {
        super(TitanFabricEntities.BARREL_BOMB, world);
        setPos(x, y, z);
        setFuse(20);
        this.type = type;
        setBlockState(type == Type.CITRIN
                ? TitanFabricBlocks.CITRIN_BARREL_BOMB.defaultBlockState()
                : TitanFabricBlocks.EMBER_BARREL_BOMB.defaultBlockState());
    }

    @Override public void tick() {
        if (level().isClientSide()) return;
        if (level() instanceof ServerLevel serverWorld) {
            serverWorld.sendParticles(
                    particle(type), getX(), getY() + 0.5, getZ(),
                    3, 0.25, 0.35, 0.25, 0.02
            );
        }
        setFuse(getFuse() - 1);
        if (getFuse() <= 0) explode();
    }

    private void explode() {
        level().explode(this, getX(), getY(), getZ(), 4.0f, false, Level.ExplosionInteraction.NONE);
        AreaEffectCloud cloud = type == Type.EMBER
                ? new EmberBarrelCloudEntity(level(), getX(), getY(), getZ())
                : new AreaEffectCloud(level(), getX(), getY(), getZ());
        cloud.setDuration(100); cloud.setRadius(3.0f); cloud.setRadiusOnUse(0); cloud.setRadiusPerTick(0);
        if (type == Type.CITRIN) {
            cloud.setPotionContents(new PotionContents(net.minecraft.world.item.alchemy.Potions.POISON));
            cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
        } else {
            cloud.setCustomParticle(particle(type));
        }
        level().addFreshEntity(cloud);
        discard();
    }

    private static ParticleOptions particle(Type type) {
        int color = type == Type.CITRIN ? 0xFF4E9331 : 0xFFFF5A19;
        return ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, color);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putString("BarrelBombType", type.name());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt) {
        super.readAdditionalSaveData(nbt);
        try {
            type = Type.valueOf(nbt.getStringOr("BarrelBombType", Type.CITRIN.name()));
        } catch (IllegalArgumentException ignored) {
            type = Type.CITRIN;
        }
        setBlockState(type == Type.CITRIN
                ? TitanFabricBlocks.CITRIN_BARREL_BOMB.defaultBlockState()
                : TitanFabricBlocks.EMBER_BARREL_BOMB.defaultBlockState());
    }
}
