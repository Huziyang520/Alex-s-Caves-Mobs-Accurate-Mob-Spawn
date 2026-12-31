package com.Huziyang520.alexscavessaccuratemobspawn;

import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(alexscavessaccuratemobspawn.MOD_ID)
public class alexscavessaccuratemobspawn {
    public static final String MOD_ID = "alexscavessaccuratemobspawn";
    public static final Logger LOGGER = LogUtils.getLogger();

    public alexscavessaccuratemobspawn(FMLJavaModLoadingContext context) {
        ConfigMigration.run();
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        SpawnWeightManager.apply();

        if (ModList.get().isLoaded("neoconfigurationscreenport")) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientConfigScreen.register(MOD_ID));
        }

        LOGGER.info("Alex's Caves Accurate Mob Spawn loaded! Configure spawn rates in: config/{}", MOD_ID + "-common.toml");
    }
}
