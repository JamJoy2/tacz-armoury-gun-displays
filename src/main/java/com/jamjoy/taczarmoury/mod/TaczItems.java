package com.jamjoy.taczarmoury.mod;

import com.jamjoy.taczarmoury.core.ItemKind;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What kind of display item a stack is ({@link ItemKind}). A gun's type (pistol or not) comes from TaCZ's gun index,
 * through reflection like the rest of ZCT (no compile-time TaCZ); if that fails, a gun counts as a long gun.
 */
public final class TaczItems {
    private static final Map<ResourceLocation, String> GUN_TYPES = new ConcurrentHashMap<>();
    private static Method getIGun, getGunId, gunIndex, indexType;
    private static Boolean ok;
    private static Method getIAttachment, attachmentType;
    private static Boolean attachOk;

    private TaczItems() {
    }

    public static ItemKind kind(ItemStack stack) {
        if (stack.isEmpty()) return ItemKind.OTHER;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"tacz".equals(id.getNamespace())) return ItemKind.OTHER;
        String type = "modern_kinetic_gun".equals(id.getPath()) ? gunType(stack) : null;
        return ItemKind.of(id.getNamespace(), id.getPath(), type);
    }

    /** TaCZ's type for this gun ("pistol", "rifle", ...), or null if it can't be read. Cached per gun id. */
    private static String gunType(ItemStack stack) {
        if (!ready()) return null;
        try {
            Object gun = getIGun.invoke(null, stack);
            if (gun == null) return null;
            ResourceLocation gid = (ResourceLocation) getGunId.invoke(gun, stack);
            if (gid == null) return null;
            String t = GUN_TYPES.get(gid);
            if (t != null) return t.isEmpty() ? null : t;
            Optional<?> idx = (Optional<?>) gunIndex.invoke(null, gid);
            t = idx.isPresent() ? String.valueOf(indexType.invoke(idx.get())) : "";
            // packs load after the first lookup on a fresh client: don't cache a miss
            if (!t.isEmpty()) GUN_TYPES.put(gid, t);
            return t.isEmpty() ? null : t;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /**
     * 0.4.0: TaCZ's attachment type for an attachment stack, lower case ("scope", "muzzle", "stock", "grip", "laser",
     * "extended_mag"), or null if it isn't an attachment or can't be read. Displays work it out once when an item
     * goes on (not every frame) and draw the small types bigger ({@link com.jamjoy.taczarmoury.core.AttachmentScale}).
     */
    public static String attachmentType(ItemStack stack) {
        if (stack.isEmpty() || !attachmentsReady()) return null;
        try {
            Object att = getIAttachment.invoke(null, stack);
            if (att == null) return null;
            Object type = attachmentType.invoke(att, stack);
            return type instanceof Enum<?> e ? e.name().toLowerCase(java.util.Locale.ROOT) : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static synchronized boolean attachmentsReady() {
        if (attachOk != null) return attachOk;
        try {
            Class<?> iatt = Class.forName("com.tacz.guns.api.item.IAttachment");
            getIAttachment = iatt.getMethod("getIAttachmentOrNull", ItemStack.class);
            attachmentType = iatt.getMethod("getType", ItemStack.class);
            attachOk = true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            TaczArmoury.LOGGER.warn("TaCZ Armoury Gun Displays: couldn't read TaCZ's attachment types (attachments drawn at one size): {}", e.toString());
            attachOk = false;
        }
        return attachOk;
    }

    private static synchronized boolean ready() {
        if (ok != null) return ok;
        try {
            Class<?> igun = Class.forName("com.tacz.guns.api.item.IGun");
            Class<?> api = Class.forName("com.tacz.guns.api.TimelessAPI");
            getIGun = igun.getMethod("getIGunOrNull", ItemStack.class);
            getGunId = igun.getMethod("getGunId", ItemStack.class);
            gunIndex = api.getMethod("getCommonGunIndex", ResourceLocation.class);
            indexType = Class.forName("com.tacz.guns.resource.index.CommonGunIndex").getMethod("getType");
            ok = true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            TaczArmoury.LOGGER.warn("TaCZ Armoury Gun Displays: couldn't read TaCZ's gun types (every gun counts as a long gun): {}", e.toString());
            ok = false;
        }
        return ok;
    }
}
