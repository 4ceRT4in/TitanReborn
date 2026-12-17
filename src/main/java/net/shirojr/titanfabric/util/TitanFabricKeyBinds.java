package net.shirojr.titanfabric.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.shirojr.titanfabric.registry.KeyBindRegistry;
import org.lwjgl.glfw.GLFW;

@SuppressWarnings("SameParameterValue")
public class TitanFabricKeyBinds {
    public static KeyMapping ARROW_SELECTION_KEY = registerKeyBinding("key.titanfabric.arrow.selection",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "keys.titanfabric.misc");

    private static KeyMapping registerKeyBinding(String translation, InputConstants.Type type, int keyCode, String group) {
        KeyMapping keyBinding = KeyBindingHelper.registerKeyBinding(new KeyMapping(translation, type, keyCode, group));
        KeyBindRegistry.getInstance().register(keyBinding);
        return keyBinding;
    }

    public static void register() {
        LoggerUtil.devLogger("Initialized KeyBind registration");
    }
}
