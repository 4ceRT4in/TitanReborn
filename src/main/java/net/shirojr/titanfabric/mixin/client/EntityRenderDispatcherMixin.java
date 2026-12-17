package net.shirojr.titanfabric.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.shirojr.titanfabric.access.EntityAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    @Unique
    private static final Material TEXTURE_0 = new Material(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace("block/soul_fire_0"));
    @Unique
    private static final Material TEXTURE_1 = new Material(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace("block/soul_fire_1"));

    @WrapOperation(method = "renderFire", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/SpriteIdentifier;getSprite()Lnet/minecraft/client/texture/Sprite;", ordinal = 1))
    private TextureAtlasSprite getSprite1(Material obj, Operation<TextureAtlasSprite> original, PoseStack matrices, MultiBufferSource vertexConsumers, Entity entity) {
        if (titanfabric$shouldRenderSoulFire(entity)) {
            return TEXTURE_1.sprite();
        }
        return original.call(obj);
    }

    @WrapOperation(method = "renderFire", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/SpriteIdentifier;getSprite()Lnet/minecraft/client/texture/Sprite;", ordinal = 0))
    private TextureAtlasSprite getSprite0(Material obj, Operation<TextureAtlasSprite> original, PoseStack matrices, MultiBufferSource vertexConsumers, Entity entity) {
        if (titanfabric$shouldRenderSoulFire(entity)) {
            return TEXTURE_0.sprite();
        }
        return original.call(obj);
    }

    @Unique
    private boolean titanfabric$shouldRenderSoulFire(Entity entity) {
        return ((EntityAccessor) entity).titanfabric$isSoulBurning();
    }
}
