package com.jamjoy.taczarmoury.mod.net;

import com.jamjoy.taczarmoury.mod.TaczArmoury;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** Forge 1.20.1: the mod's network channel (the 1.21.1 mod uses NeoForge payloads instead). */
public final class Net {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TaczArmoury.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private Net() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, MountPacket.class, MountPacket::encode, MountPacket::decode, MountPacket::handle);
    }
}
