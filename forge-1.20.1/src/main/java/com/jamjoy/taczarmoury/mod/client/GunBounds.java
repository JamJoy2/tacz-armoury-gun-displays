package com.jamjoy.taczarmoury.mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 0.4.2: a gun model's real size, measured once by drawing it into a buffer that only records where its vertices land
 * (nothing reaches the screen), with the pose's rotation, at scale 1, as an item frame would draw it (FIXED). Cached by
 * the gun (item and its data) and the rotation; cleared when poses.json reloads. A model that draws nothing yet (TaCZ
 * still loading it) is tried again on later frames, then given up on (the pose's own scale is used).
 */
final class GunBounds {
    /** min x, y, z, max x, y, z; null = unmeasurable (use the pose). */
    record Box(float[] min, float[] max) {
    }

    private static final int MAX = 512, TRIES = 20;
    private static final Map<Long, Box> CACHE = new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Box> e) {
            return size() > MAX;
        }
    };
    private static final Map<Long, Integer> MISSES = new LinkedHashMap<>();
    private static final Box NONE = new Box(null, null);

    private GunBounds() {
    }

    static void clear() {
        CACHE.clear();
        MISSES.clear();
    }

    /** The rotated model's bounds, or null if it can't be measured (yet). */
    static Box of(ItemRenderer items, ItemStack stack, Level level, float rx, float ry, float rz) {
        int id = stack.getItem().hashCode() * 31 + (stack.getTag() == null ? 0 : stack.getTag().hashCode());
        long key = ((long) id << 32)
                ^ (Float.floatToIntBits(rx) * 31L + Float.floatToIntBits(ry)) * 31L + Float.floatToIntBits(rz);
        Box b = CACHE.get(key);
        if (b != null) return b == NONE ? null : b;
        Recorder rec = new Recorder();
        PoseStack ps = new PoseStack();
        if (ry != 0) ps.mulPose(Axis.YP.rotationDegrees(ry));
        if (rx != 0) ps.mulPose(Axis.XP.rotationDegrees(rx));
        if (rz != 0) ps.mulPose(Axis.ZP.rotationDegrees(rz));
        try {
            items.renderStatic(stack, ItemDisplayContext.FIXED, 0xF000F0, OverlayTexture.NO_OVERLAY, ps, rec, level, 0);
        } catch (RuntimeException e) {
            CACHE.put(key, NONE);
            return null;
        }
        if (rec.count == 0) {
            int n = MISSES.merge(key, 1, Integer::sum);
            if (n >= TRIES) {
                CACHE.put(key, NONE);
                MISSES.remove(key);
            }
            return null;
        }
        MISSES.remove(key);
        b = new Box(new float[]{rec.minX, rec.minY, rec.minZ}, new float[]{rec.maxX, rec.maxY, rec.maxZ});
        CACHE.put(key, b);
        return b;
    }

    /** Hands out one consumer for every render type; it keeps only the bounds of the positions it's given. */
    private static final class Recorder implements MultiBufferSource, VertexConsumer {
        float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY, minZ = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY, maxZ = Float.NEGATIVE_INFINITY;
        int count;

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            return this;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            if (Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)) {
                minX = Math.min(minX, (float) x);
                minY = Math.min(minY, (float) y);
                minZ = Math.min(minZ, (float) z);
                maxX = Math.max(maxX, (float) x);
                maxY = Math.max(maxY, (float) y);
                maxZ = Math.max(maxZ, (float) z);
                count++;
            }
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
        }

        @Override
        public void defaultColor(int r, int g, int b, int a) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    }
}
