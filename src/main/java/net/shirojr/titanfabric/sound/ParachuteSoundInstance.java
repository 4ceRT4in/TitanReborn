package net.shirojr.titanfabric.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.shirojr.titanfabric.item.custom.misc.ParachuteItem;

@Environment(EnvType.CLIENT)
public class ParachuteSoundInstance extends AbstractTickableSoundInstance {
    private final LocalPlayer player;
    private int tickCount;

    public ParachuteSoundInstance(LocalPlayer player) {
        super(SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.1f;
    }

    @Override
    public void tick() {
        ++this.tickCount;
        if (this.player.isRemoved() || this.tickCount > 20 && !ParachuteItem.isParachuteActivated(player)) {
            this.stop();
            return;
        }
        this.x = (float) this.player.getX();
        this.y = (float) this.player.getY();
        this.z = (float) this.player.getZ();
        float f = (float) this.player.getDeltaMovement().lengthSqr();
        this.volume = (double) f >= 1.0E-7 ? Math.clamp(f / 4.0f, 0.0f, 1.0f) : 0.0f;
        if (this.tickCount < 20) {
            this.volume = 0.0f;
        } else if (this.tickCount < 40) {
            this.volume *= (float) (this.tickCount - 20) / 20.0f;
        }
        this.pitch = this.volume > 0.8f ? 1.0f + (this.volume - 0.8f) : 1.0f;
    }
}
