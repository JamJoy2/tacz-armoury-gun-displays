package com.jamjoy.taczarmoury.mod;

import com.jamjoy.taczarmoury.mod.net.Net;
import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * TaCZ Armoury Gun Displays for Forge 1.20.1 (0.4.0, a port of the NeoForge 1.21.1 mod in the folder above): pegboard
 * Wall Displays, the Ammo Shelf and the Gun Rack, showing real TaCZ guns, ammo and attachments with TaCZ's own models.
 * TaCZ through reflection ({@link TaczItems}), so no compile-time TaCZ.
 */
@Mod(TaczArmoury.MODID)
public final class TaczArmoury {
    public static final String MODID = "tacz_armoury";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TaczArmoury() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        Reg.register(modBus);
        Net.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ArmouryConfig.CLIENT_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ArmouryConfig.SERVER_SPEC);   // Stage 2 (P11): permissions
        if (FMLEnvironment.dist == Dist.CLIENT) com.jamjoy.taczarmoury.mod.client.ArmouryClient.init(modBus);
        LOGGER.info("TaCZ Armoury Gun Displays (Forge 1.20.1) loaded");
    }
}
