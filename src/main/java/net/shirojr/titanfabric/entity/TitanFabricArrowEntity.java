package net.shirojr.titanfabric.entity;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricEntities;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import net.shirojr.titanfabric.util.effects.WeaponEffect;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.effects.WeaponEffectType;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;

public class TitanFabricArrowEntity extends Arrow {
    @Nullable
    private ItemStack itemStack;
    @Nullable
    private WeaponEffect effect;
    private static final EntityDataAccessor<Component> arrowEffect;


    public TitanFabricArrowEntity(EntityType<? extends TitanFabricArrowEntity> entityType, Level world) {
        super(entityType, world);
    }

    static {
        arrowEffect = SynchedEntityData.defineId(TitanFabricArrowEntity.class, EntityDataSerializers.COMPONENT);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(arrowEffect, Component.nullToEmpty(""));
    }

    public TitanFabricArrowEntity(Level world, LivingEntity owner, @Nullable WeaponEffect effect, @Nullable ItemStack itemStack) {
        this(TitanFabricEntities.ARROW_ITEM, world);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1F, owner.getZ());
        this.setOwner(owner);
        if (owner instanceof Player player) {
            this.pickup = AbstractArrow.Pickup.ALLOWED;
            if (player.getAbilities().instabuild) { // more vanilla accurate
                this.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }
        }
        this.itemStack = itemStack;
        if (itemStack == null) {
            throw new IllegalArgumentException("Custom Effect arrow was initialized without an ItemStack");
        }
        if (!itemStack.has(TitanFabricDataComponents.WEAPON_EFFECTS) || effect == null) {
            throw new IllegalArgumentException("Custom Effect arrow was initialized without a WeaponEffect");
        }
        this.effect = effect;
        entityData.set(arrowEffect, Component.nullToEmpty(effect.toString()));
        if(effect != null && effect.equals(WeaponEffect.FIRE)) {
            if(!this.isOnFire()) {
                this.setSharedFlagOnFire(true);
                this.igniteForSeconds(10000);
            }
        }
    }

    @Nullable
    public WeaponEffectData getInateWeaponEffectData() {
        if(itemStack == null) return null;
        HashSet<WeaponEffectData> data = itemStack.get(TitanFabricDataComponents.WEAPON_EFFECTS);
        if (data == null) return null;
        for (WeaponEffectData entry : data) {
            if (entry.type().equals(WeaponEffectType.INNATE_EFFECT)) return entry;
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isInGround()) {
            if (this.inGroundTime % 5 == 0) {
                this.makeParticle(1);
            }
        } else {
            this.makeParticle(2);
        }
    }

    @Override
    public int getColor() {
        if (this.getInateWeaponEffectData() == null) return super.getColor();
        return EffectHelper.getColor(this.getInateWeaponEffectData().weaponEffect());
    }

    private void makeParticle(int amount) {
        if (this.getInateWeaponEffectData() == null || !(level() instanceof ServerLevel serverWorld)) return;
        int i = EffectHelper.getColor(this.getInateWeaponEffectData().weaponEffect());
        if (i == -1 || amount <= 0) return;

        float d = (float) ((i >> 16 & 0xFF) / 255.0);
        float e = (float) ((i >> 8 & 0xFF) / 255.0);
        float f = (float) ((i & 0xFF) / 255.0);
        serverWorld.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, d, e, f), this.getRandomX(0.5),
                this.getRandomY(), this.getRandomZ(0.5), amount, 0, 0, 0, 1);
    }

    /*

    I KNOW! not the best way to do it, but it seemed way easier than doing it with NbtCompound, so Text data seems pretty fine >.<
     */
    @Nullable
    public Identifier getTexture() {
        var weaponEffect = entityData.get(arrowEffect);
        if (weaponEffect == null) {
            return Identifier.withDefaultNamespace("textures/entity/projectiles/arrow.png");
        }
        String effectString = weaponEffect.getString();
        return switch (effectString) {
            case "BLIND" -> TitanFabric.getId("textures/item/projectiles/blindness_arrow.png");
            case "FIRE" -> TitanFabric.getId("textures/item/projectiles/fire_arrow.png");
            case "POISON" -> TitanFabric.getId("textures/item/projectiles/poison_arrow.png");
            case "WEAK" -> TitanFabric.getId("textures/item/projectiles/weakness_arrow.png");
            case "WITHER" -> TitanFabric.getId("textures/item/projectiles/wither_arrow.png");
            default -> Identifier.withDefaultNamespace("textures/entity/projectiles/arrow.png");
        };
    }

    @Override
    protected ItemStack getPickupItem() {
        if (this.getInateWeaponEffectData() != null) {
            return EffectHelper.applyEffectToStack(new ItemStack(TitanFabricItems.EFFECT_ARROW), this.getInateWeaponEffectData(), false);
        }
        return super.getPickupItem();
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        if (this.getOwner() instanceof LivingEntity && this.itemStack != null) {
            EffectHelper.applyWeaponEffectsOnTarget(target.level(), this.itemStack, target);
        }
        super.doPostHurtEffects(target);
    }
}
