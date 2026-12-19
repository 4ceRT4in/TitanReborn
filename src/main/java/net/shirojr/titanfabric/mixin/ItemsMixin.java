package net.shirojr.titanfabric.mixin;

import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Items.class)
public abstract class ItemsMixin {
    @ModifyArg(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item$Properties;axe(Lnet/minecraft/world/item/ToolMaterial;FF)Lnet/minecraft/world/item/Item$Properties;"), index = 1)
    private static float titanfabric$axeDamage(float original) {
        return 2.0f;
    }

    @ModifyArg(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item$Properties;shovel(Lnet/minecraft/world/item/ToolMaterial;FF)Lnet/minecraft/world/item/Item$Properties;"), index = 1)
    private static float titanfabric$shovelDamage(float original) {
        return 0.0f;
    }

    @ModifyArg(method = "<clinit>",
            slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/references/ItemIds;NETHERITE_SWORD:Lnet/minecraft/resources/ResourceKey;"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/references/ItemIds;NETHERITE_SHOVEL:Lnet/minecraft/resources/ResourceKey;")),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item$Properties;sword(Lnet/minecraft/world/item/ToolMaterial;FF)Lnet/minecraft/world/item/Item$Properties;"), index = 1)
    private static float titanfabric$netheriteSwordDamage(float original) {
        return 4.0f;
    }

    @ModifyArg(method = "<clinit>",
            slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/references/ItemIds;POTION:Lnet/minecraft/resources/ResourceKey;"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/references/ItemIds;SPLASH_POTION:Lnet/minecraft/resources/ResourceKey;")),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item$Properties;stacksTo(I)Lnet/minecraft/world/item/Item$Properties;", ordinal = 0), index = 0)
    private static int titanfabric$potionStackSize(int original) {
        return 3;
    }

    @ModifyArg(method = "<clinit>",
            slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/references/ItemIds;SPLASH_POTION:Lnet/minecraft/resources/ResourceKey;"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/references/ItemIds;LINGERING_POTION:Lnet/minecraft/resources/ResourceKey;")),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item$Properties;stacksTo(I)Lnet/minecraft/world/item/Item$Properties;", ordinal = 0), index = 0)
    private static int titanfabric$splashPotionStackSize(int original) {
        return 3;
    }

    @ModifyArg(method = "<clinit>",
            slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/references/ItemIds;LINGERING_POTION:Lnet/minecraft/resources/ResourceKey;")),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item$Properties;stacksTo(I)Lnet/minecraft/world/item/Item$Properties;", ordinal = 0), index = 0)
    private static int titanfabric$lingeringPotionStackSize(int original) {
        return 3;
    }
}
