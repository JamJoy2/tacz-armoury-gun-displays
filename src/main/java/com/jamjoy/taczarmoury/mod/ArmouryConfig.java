package com.jamjoy.taczarmoury.mod;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/tacz_armoury-client.toml. Fill rates (military ~30%, hidden ~15%) come with the stocking step. */
public final class ArmouryConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    private static final ModConfigSpec.IntValue RENDER_DISTANCE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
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
