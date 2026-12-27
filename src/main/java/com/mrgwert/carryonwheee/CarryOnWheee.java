package com.mrgwert.carryonwheee;

import com.mrgwert.carryonwheee.config.WheeeConfig;
import com.mrgwert.carryonwheee.network.NetworkHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(CarryOnWheee.MOD_ID)
public final class CarryOnWheee {
    public static final String MOD_ID = "carryon_wheee";

    public CarryOnWheee() {
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON, WheeeConfig.COMMON_SPEC, "carryon_wheee.toml");
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.CLIENT, WheeeConfig.CLIENT_SPEC, "carryon_wheee-client.toml");
        NetworkHandler.register();
    }
}
