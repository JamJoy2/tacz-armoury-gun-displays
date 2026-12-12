package com.jamjoy.taczarmoury.mod.client;

import com.jamjoy.taczarmoury.mod.TaczArmoury;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 0.4.2 (James: "guns are way too big on the wall, make them the same size as when the player is holding them"):
 * the Wall Display draws guns with the FIXED (item frame) transform, and TaCZ draws FIXED at twice its held size
 * (each gun's display json: transform.scale.fixed 1.2 vs thirdperson 0.6 by default; gun packs can set their own).
 * This reads both for the gun and gives thirdperson / fixed, so a gun on the wall comes out at its held size.
 * Through reflection like the rest of the mod; falls back to TaCZ's default 0.5. Client thread only; cached per
 * stack (ItemStack has identity equality, so a new stack on the display is looked up again).
 */
public final class GunHeldScale {
    /** TaCZ's defaults: thirdperson 0.6 / fixed 1.2. */
    public static final float DEFAULT = 0.5f;
    private static final Map<ItemStack, Float> CACHE = new WeakHashMap<>();
    private static Method displayByStack, getIGun, getGunId, indexById;
    private static Boolean ok;

    private GunHeldScale() {
    }

    /** thirdperson scale / fixed scale for this gun (DEFAULT if it can't be read). */
    public static float of(ItemStack stack) {
        Float c = CACHE.get(stack);
        if (c != null) return c;
        Float r = read(stack);
        // gun packs load after the first lookup on a fresh client: don't cache a miss
        if (r != null) CACHE.put(stack, r);
        return r != null ? r : DEFAULT;
    }

    private static Float read(ItemStack stack) {
        if (!ready()) return null;
        try {
            Object display = null;
            if (displayByStack != null) {
                display = ((java.util.Optional<?>) displayByStack.invoke(null, stack)).orElse(null);
            } else {
                Object gun = getIGun.invoke(null, stack);
                if (gun == null) return null;
                ResourceLocation id = (ResourceLocation) getGunId.invoke(gun, stack);
                display = ((java.util.Optional<?>) indexById.invoke(null, id)).orElse(null);
            }
            if (display == null) return null;
            Object transform = display.getClass().getMethod("getTransform").invoke(display);
            if (transform == null) return DEFAULT;
            Object scale = transform.getClass().getMethod("getScale").invoke(transform);
            if (scale == null) return DEFAULT;
            Object third = scale.getClass().getMethod("getThirdPerson").invoke(scale);
            Object fixed = scale.getClass().getMethod("getFixed").invoke(scale);
            if (!(third instanceof org.joml.Vector3fc t) || !(fixed instanceof org.joml.Vector3fc f)) return DEFAULT;
            if (f.x() <= 0 || t.x() <= 0) return DEFAULT;
            return t.x() / f.x();
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static synchronized boolean ready() {
        if (ok != null) return ok;
        try {
            Class<?> api = Class.forName("com.tacz.guns.api.TimelessAPI");
            try {
                displayByStack = api.getMethod("getGunDisplay", ItemStack.class);   // newer TaCZ
            } catch (NoSuchMethodException e) {
                Class<?> igun = Class.forName("com.tacz.guns.api.item.IGun");     // older: the gun's client index
                getIGun = igun.getMethod("getIGunOrNull", ItemStack.class);
                getGunId = igun.getMethod("getGunId", ItemStack.class);
                indexById = api.getMethod("getClientGunIndex", ResourceLocation.class);
            }
            ok = true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            TaczArmoury.LOGGER.warn("TaCZ Armoury Gun Displays: couldn't read TaCZ's gun scales (guns on the wall drawn at {}x): {}", DEFAULT, e.toString());
            ok = false;
        }
        return ok;
    }
}
