package com.jamjoy.taczarmoury.mod;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/tacz_armoury-client.toml, and (Stage 2) the per-world serverconfig/tacz_armoury-server.toml. Fill rates
 * (military ~30%, hidden ~15%) come with the stocking step.
 */
public final class ArmouryConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec SERVER_SPEC;
    private static final ModConfigSpec.BooleanValue RESPECT_BUILD_PERMISSIONS;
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

        // Stage 2 (P11): server side, so the server owner decides (and the game syncs it to players)
        ModConfigSpec.Builder sb = new ModConfigSpec.Builder();
        RESPECT_BUILD_PERMISSIONS = sb.comment("Stage 2: only players who may build at a display (not in adventure or spectator mode, not inside",
                        "spawn protection) can put things on it or take them off. false: anyone can, as before 0.4.3.")
                .define("respectBuildPermissions", true);
        SERVER_SPEC = sb.build();
    }

    /** On unless the server config says otherwise (also before the config has loaded). */
    public static boolean respectBuildPermissions() {
        return !SERVER_SPEC.isLoaded() || RESPECT_BUILD_PERMISSIONS.get();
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
