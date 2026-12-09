package com.jamjoy.taczarmoury.mod;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/tacz_armoury-client.toml. */
public final class ArmouryConfig {
    public static final ForgeConfigSpec CLIENT_SPEC;
    private static final ForgeConfigSpec.IntValue RENDER_DISTANCE;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        RENDER_DISTANCE = b.comment("How far away (blocks) guns on displays are drawn. Lower it if a full armoury costs FPS.")
                .defineInRange("renderDistance", 48, 8, 128);
        CLIENT_SPEC = b.build();
    }

    private ArmouryConfig() {
    }

    public static int renderDistance() {
        return CLIENT_SPEC.isLoaded() ? RENDER_DISTANCE.get() : 48;
    }
}
