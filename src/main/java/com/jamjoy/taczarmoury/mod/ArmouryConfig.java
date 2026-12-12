package com.jamjoy.taczarmoury.mod;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/tacz_armoury-client.toml. Fill rates (military ~30%, hidden ~15%) come with the stocking step. */
public final class ArmouryConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    private static final ModConfigSpec.IntValue RENDER_DISTANCE;
    private static final ModConfigSpec.BooleanValue FIT_RACK_GUNS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        RENDER_DISTANCE = b.comment("How far away (blocks) guns on displays are drawn. Lower it if a full armoury costs FPS.")
                .defineInRange("renderDistance", 48, 8, 128);
        FIT_RACK_GUNS = b.comment("0.4.2: Gun Racks size each gun to its real model (gun packs draw guns at different sizes) and stand it",
                        "on the tray. false: use the gun_rack poses in poses.json exactly as written.")
                .define("fitRackGuns", true);
        CLIENT_SPEC = b.build();
    }

    private ArmouryConfig() {
    }

    public static boolean fitRackGuns() {
        return !CLIENT_SPEC.isLoaded() || FIT_RACK_GUNS.get();
    }

    public static int renderDistance() {
        return CLIENT_SPEC.isLoaded() ? RENDER_DISTANCE.get() : 48;
    }
}
