package net.shirojr.titanfabric.color;

import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.util.LoggerUtil;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.effects.WeaponEffectType;

public class TitanFabricColorProviders {
    static {
        create(TitanFabricItems.TITAN_CROSSBOW);
    }

    public static void create(Item item) {
        ColorProviderRegistry.ITEM.register((stack, textureLayer) -> {
            ChargedProjectiles loadedProjectiles = stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
            if (loadedProjectiles == null || loadedProjectiles.isEmpty()) return -1;
            ItemStack firstProjectileStack = loadedProjectiles.getItems().get(0);
            if (WeaponEffectData.get(firstProjectileStack, WeaponEffectType.INNATE_EFFECT).isPresent()) {
                WeaponEffectData weaponEffectData = WeaponEffectData.get(firstProjectileStack, WeaponEffectType.INNATE_EFFECT).get();
                if (weaponEffectData.weaponEffect().getColor() != -1) return weaponEffectData.weaponEffect().getColor();
            }
            if (firstProjectileStack.has(DataComponents.POTION_CONTENTS)) {
                var potionComponent = firstProjectileStack.get(DataComponents.POTION_CONTENTS);
                if (textureLayer == 0 && potionComponent != null) return potionComponent.getColor();
            }
            return -1;
        }, item);
    }

    public static void register() {
        LoggerUtil.devLogger("initialising color providers");
    }
}
