package net.shirojr.titanfabric.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FlameFeatureRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.shirojr.titanfabric.access.SoulFireRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(FlameFeatureRenderer.class)
public class FlameFeatureRendererMixin {
    private static final SpriteId SOUL_FIRE_0 = new SpriteId(TextureAtlas.LOCATION_BLOCKS,
            Identifier.withDefaultNamespace("block/soul_fire_0"));
    private static final SpriteId SOUL_FIRE_1 = new SpriteId(TextureAtlas.LOCATION_BLOCKS,
            Identifier.withDefaultNamespace("block/soul_fire_1"));

    @WrapOperation(method = "buildGroup", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer;prepare(Lnet/minecraft/client/renderer/feature/FlameFeatureRenderer$Submit;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
    private void titanfabric$useSoulFireSprites(FlameFeatureRenderer renderer, FlameFeatureRenderer.Submit submit,
                                                 VertexConsumer vertices, TextureAtlasSprite fire0,
                                                 TextureAtlasSprite fire1, Operation<Void> original,
                                                 FeatureFrameContext context, List<FlameFeatureRenderer.Submit> submissions) {
        if (((SoulFireRenderState) submit.entityRenderState()).titanfabric$isSoulBurning()) {
            fire0 = context.atlasManager().get(SOUL_FIRE_0);
            fire1 = context.atlasManager().get(SOUL_FIRE_1);
        }
        original.call(renderer, submit, vertices, fire0, fire1);
    }
}
