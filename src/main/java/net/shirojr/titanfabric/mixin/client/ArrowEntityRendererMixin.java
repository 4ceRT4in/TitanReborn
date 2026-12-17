package net.shirojr.titanfabric.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.Arrow;
import net.shirojr.titanfabric.entity.TitanFabricArrowEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TippableArrowRenderer.class)
public abstract class ArrowEntityRendererMixin {
    @ModifyReturnValue(method = "getTexture(Lnet/minecraft/entity/projectile/ArrowEntity;)Lnet/minecraft/util/Identifier;", at = @At("RETURN"))
    private Identifier titanfabric$ChangeArrowEntitySprites(Identifier original, Arrow arrowEntity) {
        if (!(arrowEntity instanceof TitanFabricArrowEntity titanFabricArrowEntity)) {
            return original;
        }

        // Proceed with the texture if TitanFabricArrowEntity has a valid effect and texture
        return titanFabricArrowEntity.getInateWeaponEffectData() != null ? titanFabricArrowEntity.getTexture() : original;
    }
}


