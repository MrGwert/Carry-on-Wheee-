package com.mrgwert.carryonwheee.client;

import com.mrgwert.carryonwheee.config.WheeeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Plays the launch sound locally only when this client's sound option is enabled. */
@Mod.EventBusSubscriber(modid = "carryon_wheee", value = Dist.CLIENT)
public final class ClientLaunchSound {
    private static final ResourceLocation LAUNCH_SOUND_ID =
            new ResourceLocation("minecraft", "entity.item.pickup");

    private ClientLaunchSound() {
    }

    public static void play(double x, double y, double z) {
        if (!WheeeConfig.ENABLE_LAUNCH_SOUND.get()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }

        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(LAUNCH_SOUND_ID);
        if (sound != null) {
            minecraft.level.playLocalSound(
                    x, y, z, sound, SoundSource.PLAYERS, 0.25F, 1.0F, false);
        }
    }
}
