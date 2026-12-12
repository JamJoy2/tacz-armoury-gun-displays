package com.jamjoy.taczarmoury.mod.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jamjoy.taczarmoury.core.ItemKind;
import com.jamjoy.taczarmoury.mod.TaczArmoury;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Where each item sits on a display, per slot and per item kind, from assets/tacz_armoury/tacz_armoury/poses.json.
 * Tune it in game: edit the file (in the dev run, or a resource pack at that path) and press F3+T; no rebuild.
 *
 * A pose is in blocks, from the centre of the panel's front face: offset [right, up, out], rotation [x, y, z] in
 * degrees (applied Y, then X, then Z), scale. The item is drawn like in an item frame (FIXED).
 */
public final class Poses implements ResourceManagerReloadListener {
    public static final Poses INSTANCE = new Poses();
    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(TaczArmoury.MODID, "tacz_armoury/poses.json");
    private static final Pose FALLBACK = new Pose(0, 0, 0.05f, 0, 180, 0, 0.5f);

    public record Pose(float x, float y, float z, float rx, float ry, float rz, float scale) {
    }

    /** block name ("wall_display") -> slot -> item kind key -> pose */
    private volatile Map<String, Map<String, Pose>[]> poses = Map.of();
    /** 0.4.0: "attachment_scale" in poses.json: attachment type -> size multiplier (over the defaults in core). */
    private volatile Map<String, Float> attachmentScales = Map.of();

    private Poses() {
    }

    public static Pose get(String block, int slot, ItemKind kind) {
        Map<String, Pose>[] slots = INSTANCE.poses.get(block);
        if (slots == null || slot >= slots.length || slots[slot] == null) return FALLBACK;
        Pose p = slots[slot].get(kind.key());
        if (p == null) p = slots[slot].get("default");
        return p == null ? FALLBACK : p;
    }

    /** 0.4.0: how much bigger to draw an attachment of this TaCZ type (2x for the small ones; see AttachmentScale). */
    public static float attachmentScale(String type) {
        return com.jamjoy.taczarmoury.core.AttachmentScale.of(INSTANCE.attachmentScales, type);
    }

    @Override
    public void onResourceManagerReload(ResourceManager rm) {
        GunBounds.clear();   // 0.4.2: models (gun packs) may have changed: measure the rack's guns again
        Optional<Resource> res = rm.getResource(FILE);
        if (res.isEmpty()) {
            TaczArmoury.LOGGER.warn("TaCZ Armoury Gun Displays: {} is missing, items on displays use a fallback pose", FILE);
            poses = Map.of();
            attachmentScales = Map.of();
            return;
        }
        try (Reader r = res.get().openAsReader()) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            poses = parse(root);
            attachmentScales = scales(root);
        } catch (Exception e) {
            TaczArmoury.LOGGER.error("TaCZ Armoury Gun Displays: couldn't read {} (keeping the last good one)", FILE, e);
        }
    }

    @SuppressWarnings("unchecked")
    static Map<String, Map<String, Pose>[]> parse(JsonObject root) {
        Map<String, Map<String, Pose>[]> out = new HashMap<>();
        for (Map.Entry<String, JsonElement> block : root.entrySet()) {
            if (block.getKey().startsWith("_") || !block.getValue().isJsonArray()) continue;   // "_comment", "attachment_scale"
            JsonArray slots = block.getValue().getAsJsonArray();
            Map<String, Pose>[] arr = new Map[slots.size()];
            for (int i = 0; i < slots.size(); i++) {
                Map<String, Pose> byKind = new HashMap<>();
                for (Map.Entry<String, JsonElement> e : slots.get(i).getAsJsonObject().entrySet()) {
                    if (e.getKey().startsWith("_")) continue;
                    byKind.put(e.getKey(), pose(e.getValue().getAsJsonObject()));
                }
                arr[i] = byKind;
            }
            out.put(block.getKey(), arr);
        }
        return out;
    }

    static Map<String, Float> scales(JsonObject root) {
        Map<String, Float> out = new HashMap<>();
        if (root.has("attachment_scale") && root.get("attachment_scale").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("attachment_scale").entrySet()) {
                if (e.getKey().startsWith("_")) continue;
                out.put(e.getKey().toLowerCase(java.util.Locale.ROOT), e.getValue().getAsFloat());
            }
        }
        return out;
    }

    private static Pose pose(JsonObject o) {
        float[] off = vec(o, "offset");
        float[] rot = vec(o, "rotation");
        float s = o.has("scale") ? o.get("scale").getAsFloat() : 1f;
        return new Pose(off[0], off[1], off[2], rot[0], rot[1], rot[2], s);
    }

    private static float[] vec(JsonObject o, String key) {
        float[] v = new float[3];
        if (o.has(key)) {
            JsonArray a = o.getAsJsonArray(key);
            for (int i = 0; i < 3 && i < a.size(); i++) v[i] = a.get(i).getAsFloat();
        }
        return v;
    }
}
