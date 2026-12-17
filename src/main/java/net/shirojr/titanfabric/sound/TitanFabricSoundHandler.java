package net.shirojr.titanfabric.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class TitanFabricSoundHandler {
    private TitanFabricSoundHandler() {

    }

    public static void playParachuteSoundInstance(LocalPlayer player) {
        Minecraft.getInstance().getSoundManager().play(new ParachuteSoundInstance(player));
    }
}
