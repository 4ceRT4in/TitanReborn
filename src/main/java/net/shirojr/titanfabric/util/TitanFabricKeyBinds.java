package net.shirojr.titanfabric.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.registry.KeyBindRegistry;

@SuppressWarnings("SameParameterValue")
public class TitanFabricKeyBinds {
    public static KeyMapping ARROW_SELECTION_KEY = registerKeyMapping("key.titanfabric.arrow.selection",
            InputConstants.Type.KEYBOARD, InputConstants.KEY_LALT,
            KeyMapping.Category.register(TitanFabric.getId("misc")));

    private static KeyMapping registerKeyMapping(String translation, InputConstants.Type type, int keyCode, KeyMapping.Category group) {
        KeyMapping keyBinding = KeyMappingHelper.registerKeyMapping(new KeyMapping(translation, type, keyCode, group));
        KeyBindRegistry.getInstance().register(keyBinding);
        return keyBinding;
    }

    public static void register() {
        LoggerUtil.devLogger("Initialized KeyBind registration");
    }
}
