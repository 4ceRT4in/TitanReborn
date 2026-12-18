package net.shirojr.titanfabric.entity;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.shirojr.titanfabric.init.TitanFabricEntities;
import net.shirojr.titanfabric.item.custom.spear.SpearTier;
import net.shirojr.titanfabric.item.custom.spear.TitanFabricSpearItem;
import net.shirojr.titanfabric.util.effects.EffectHelper;

import java.util.UUID;

/** Visual projectile for a spear that stays safely locked in its owner's inventory. */
public class SpearEntity extends AbstractArrow implements ItemSupplier {
    private static final double THROW_DAMAGE_DIVISOR = 4.0;
    /** Separate tracked stack used by the item renderer on the client. */
    private static final EntityDataAccessor<ItemStack> RENDER_STACK =
            SynchedEntityData.defineId(SpearEntity.class, EntityDataSerializers.ITEM_STACK);
    private ItemStack spearStack = ItemStack.EMPTY;
    private SpearTier tier = SpearTier.CITRIN;
    private UUID ownerUuid;
    private Vec3 throwStart = Vec3.ZERO;
    private int returnTicks;
    private boolean returned;
    private boolean dealtDamage;
    private InteractionHand thrownHand = InteractionHand.MAIN_HAND;

    public SpearEntity(EntityType<? extends SpearEntity> type, Level world) { super(type, world); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RENDER_STACK, ItemStack.EMPTY);
    }

    public SpearEntity(Level world, LivingEntity owner, ItemStack stack, SpearTier tier, InteractionHand thrownHand) {
        super(TitanFabricEntities.SPEAR, owner, world, stack, stack);
        this.spearStack = stack.copy();
        setPickupItemStack(this.spearStack);
        entityData.set(RENDER_STACK, this.spearStack.copy());
        this.tier = tier;
        this.ownerUuid = owner.getUUID();
        this.throwStart = owner.getEyePosition();
        this.returnTicks = tier.throwCooldown();
        this.thrownHand = thrownHand;
        this.pickup = Pickup.DISALLOWED;
        setBaseDamage(tier.damage());
    }

    /**
     * PersistentProjectileEntity asks for the default stack from its superclass
     * constructor. At that point this class's fields have not been initialized yet.
     */
    @Override
    protected ItemStack getDefaultPickupItem() {
        return spearStack == null || spearStack.isEmpty() ? ItemStack.EMPTY : spearStack.copy();
    }

    @Override
    public ItemStack getItem() {
        return entityData.get(RENDER_STACK);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        dealtDamage = true;
        Entity entity = hit.getEntity();
        if (!(level() instanceof ServerLevel serverLevel)) return;
        double damage = tier.damage();
        if (entity instanceof LivingEntity target) {
            double travelled = throwStart.distanceTo(hit.getLocation());
            double effectiveTravelled = Math.min(travelled, tier.range());
            int rangeBonus = (int) Math.floor((effectiveTravelled * tier.rangeModifier()) / THROW_DAMAGE_DIVISOR);
            damage = tier.damage() + rangeBonus;
            if (tier == SpearTier.DIAMOND && getRandom().nextFloat() < 0.5f) {
                damage *= 1.2;
            }
            setBaseDamage(damage);
        }
        Entity owner = getOwner();
        DamageSource source = damageSources().trident(this, owner == null ? this : owner);
        damage = EnchantmentHelper.modifyDamage(serverLevel, activeSpearStack(), entity, source, (float) damage);
        int finalDamage = Mth.ceil(Math.clamp(damage, 0.0, Integer.MAX_VALUE));
        boolean damageAccepted = entity.hurtServer(serverLevel, source, finalDamage);
        if (entity instanceof LivingEntity) {
            damageOwnerSpear();
        }
        if (damageAccepted && entity instanceof LivingEntity target) {
            EffectHelper.applyWeaponEffectsOnTarget(level(), activeSpearStack(), target);
            EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, target, source, activeSpearStack());
        }
        setDeltaMovement(getDeltaMovement().multiply(-0.01, -0.1, -0.01));
        playSound(SoundEvents.TRIDENT_HIT, 1.0f, 1.0f);
    }

    @Override
    protected EntityHitResult findHitEntity(Vec3 currentPosition, Vec3 nextPosition) {
        return dealtDamage ? null : super.findHitEntity(currentPosition, nextPosition);
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || returned) return;
        if (--returnTicks <= 0) returnToOwner();
    }

    @Override
    public void playerTouch(Player player) {
        // The projectile is spawned at the owner's eye position.  When it is
        // aimed sharply downwards, the owner can still be inside its hitbox on
        // the first tick.  Treating that as a pickup immediately cancels the
        // throw before the spear has had a chance to fly.
        if (level().isClientSide() || tickCount < 5 || (!isInGround() && !isNoPhysics()) || shakeTime > 0) return;
        if (ownerUuid != null && ownerUuid.equals(player.getUUID())) {
            returnToOwner();
        }
    }

    private void returnToOwner() {
        if (returned) return;
        Entity owner = getOwner();
        Player player = owner instanceof Player ownerPlayer ? ownerPlayer : null;
        if (player == null && level() instanceof ServerLevel serverWorld && ownerUuid != null) {
            player = serverWorld.getServer().getPlayerList().getPlayer(ownerUuid);
        }
        if (player == null) {
            discard();
            return;
        }
        returned = true;
        TitanFabricSpearItem.clearSpearCooldown(player);
        level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP,
                SoundSource.PLAYERS, 0.2f, 0.9f + getRandom().nextFloat() * 0.2f);
        // The original stack remains in the owner's inventory throughout the throw.
        // Returning only unlocks that stack; adding another one would duplicate it.
        discard();
    }

    private ItemStack activeSpearStack() {
        ItemStack trackedStack = entityData.get(RENDER_STACK);
        return trackedStack.isEmpty() ? spearStack : trackedStack;
    }

    private void damageOwnerSpear() {
        if (tier.durability() <= 0 || !(getOwner() instanceof Player player)) return;

        ItemStack handStack = player.getItemInHand(thrownHand);
        ItemStack ownerStack = ItemStack.isSameItemSameComponents(handStack, spearStack) ? handStack : ItemStack.EMPTY;
        for (int slot = 0; ownerStack.isEmpty() && slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack candidate = player.getInventory().getItem(slot);
            if (ItemStack.isSameItemSameComponents(candidate, spearStack)) {
                ownerStack = candidate;
            }
        }
        // The player may have used the spear in melee while it was in flight,
        // which changes its damage component and prevents an exact match.
        if (ownerStack.isEmpty() && handStack.is(spearStack.getItem())) {
            ownerStack = handStack;
        }
        for (int slot = 0; ownerStack.isEmpty() && slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack candidate = player.getInventory().getItem(slot);
            if (candidate.is(spearStack.getItem())) ownerStack = candidate;
        }
        if (ownerStack.isEmpty()) return;

        ownerStack.hurtAndBreak(1, player, thrownHand);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("SpearStack", ItemStack.CODEC, spearStack);
        if (ownerUuid != null) output.store("SpearOwner", UUIDUtil.CODEC, ownerUuid);
        output.putString("SpearTier", tier.name());
        output.putDouble("SpearStartX", throwStart.x); output.putDouble("SpearStartY", throwStart.y); output.putDouble("SpearStartZ", throwStart.z);
        output.putInt("SpearReturn", returnTicks);
        output.putBoolean("SpearDealtDamage", dealtDamage);
        output.putString("SpearHand", thrownHand.name());
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read("SpearStack", ItemStack.CODEC).ifPresent(stack -> spearStack = stack);
        setPickupItemStack(spearStack);
        entityData.set(RENDER_STACK, spearStack.copy());
        input.read("SpearOwner", UUIDUtil.CODEC).ifPresent(uuid -> ownerUuid = uuid);
        String savedTier = input.getString("SpearTier").orElse("");
        if ("TITAN".equals(savedTier)) savedTier = "LEGEND";
        try { tier = SpearTier.valueOf(savedTier); } catch (IllegalArgumentException ignored) { tier = SpearTier.CITRIN; }
        throwStart = new Vec3(input.getDoubleOr("SpearStartX", 0), input.getDoubleOr("SpearStartY", 0), input.getDoubleOr("SpearStartZ", 0));
        returnTicks = input.getIntOr("SpearReturn", 0);
        dealtDamage = input.getBooleanOr("SpearDealtDamage", false);
        String savedHand = input.getString("SpearHand").orElse("");
        try { thrownHand = InteractionHand.valueOf(savedHand); } catch (IllegalArgumentException ignored) { thrownHand = InteractionHand.MAIN_HAND; }
        pickup = Pickup.DISALLOWED;
    }
}
