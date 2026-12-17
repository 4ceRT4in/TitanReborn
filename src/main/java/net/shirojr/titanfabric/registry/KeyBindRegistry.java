package net.shirojr.titanfabric.registry;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;

public class KeyBindRegistry {
    private static KeyBindRegistry instance;
    private final Map<KeyMapping, Boolean> registry = new HashMap<>();

    private KeyBindRegistry() {
    }

    public static KeyBindRegistry getInstance() {
        if (instance == null) instance = new KeyBindRegistry();
        return instance;
    }

    public void register(KeyMapping keyBind) {
        registry.put(keyBind, false);
    }

    public boolean isRegistered(KeyMapping keyBinding) {
        return registry.containsKey(keyBinding);
    }

    public boolean wasPressed(KeyMapping keyBinding) {
        return isRegistered(keyBinding) && registry.get(keyBinding);
    }

    public void setPressed(KeyMapping keyBind, boolean wasPressed) {
        if (!isRegistered(keyBind)) return;
        registry.put(keyBind, wasPressed);
    }
}
