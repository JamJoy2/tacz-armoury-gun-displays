package com.jamjoy.taczarmoury.mod;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * TaCZ Armoury Gun Displays: display blocks that show real TaCZ guns, ammo and attachments (pegboard wall panels, floor racks), and
 * the stocked armouries ZCT Cities builds with them.
 *
 * 0.1.0: the Wall Display. It doesn't need ZCT Cities: Cities places the blocks itself (later steps). TaCZ through
 * reflection ({@link TaczItems}), like the other ZCT mods.
 */
@Mod(TaczArmoury.MODID)
public final class TaczArmoury {
    public static final String MODID = "tacz_armoury";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TaczArmoury(IEventBus modBus, ModContainer container) {
        Reg.register(modBus);
        modBus.addListener(com.jamjoy.taczarmoury.mod.net.MountPayload::register);
        container.registerConfig(ModConfig.Type.CLIENT, ArmouryConfig.CLIENT_SPEC);
        container.registerConfig(ModConfig.Type.SERVER, ArmouryConfig.SERVER_SPEC);   // Stage 2 (P11): permissions
        if (FMLEnvironment.dist.isClient()) com.jamjoy.taczarmoury.mod.client.ArmouryClient.init(modBus);
        LOGGER.info("TaCZ Armoury Gun Displays {} loaded", container.getModInfo().getVersion());
    }
}
