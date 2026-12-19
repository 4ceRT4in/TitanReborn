package net.shirojr.titanfabric.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.shirojr.titanfabric.util.LoggerUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Snowball.class)
public abstract class SnowballEntityMixin extends ThrowableItemProjectile {
    public SnowballEntityMixin(EntityType<? extends ThrowableItemProjectile> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(method = "getDamage", at = @At("HEAD"))
    protected void onEntityHit(EntityHitResult entityHitResult, CallbackInfoReturnable<Integer> cir) {
        LoggerUtil.devLogger("Test1");
        Entity entity = entityHitResult.getEntity();
        Entity owner = getOwner();
        if(entity == null) return;
        if(owner == null) return;


        if(entity instanceof Player && level() instanceof ServerLevel serverLevel) {
            entity.hurtServer(serverLevel, this.damageSources().thrown(this, owner), 0.0000001f);
        }
    }
}
