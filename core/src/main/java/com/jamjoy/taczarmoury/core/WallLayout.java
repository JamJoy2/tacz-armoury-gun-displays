package com.jamjoy.taczarmoury.core;

/**
 * The Wall Display's slots, in panel coordinates as you face it: u runs left to right (0..1), v bottom to top (0..1).
 * <pre>
 *   +------------------------+
 *   |  0: long gun           |   top half
 *   +------------+-----------+
 *   |            | 3: small  |   bottom half: a pistol on the left; on the right two small items
 *   | 1: pistol  +-----------+   (ammo / attachments) stacked, the second above the first, so long
 *   |            | 2: small  |   ones (RPG rockets) don't overlap
 *   +------------+-----------+
 * </pre>
 * Which slot a click lands in, where an item goes, and which slot a click takes from.
 */
public final class WallLayout {
    public static final SlotKind[] SLOTS = {SlotKind.LONG_GUN, SlotKind.PISTOL, SlotKind.SMALL, SlotKind.SMALL};
    public static final int SIZE = SLOTS.length;

    /** Each slot's area: u0, v0, u1, v1. Together they cover the whole panel, without overlaps. */
    static final double[][] AREAS = {
            {0.0, 0.5, 1.0, 1.0},
            {0.0, 0.0, 0.5, 0.5},
            {0.5, 0.0, 1.0, 0.25},
            {0.5, 0.25, 1.0, 0.5},
    };

    private WallLayout() {
    }

    /** The slot under a point of the panel (clamped into the panel). */
    public static int slotAt(double u, double v) {
        u = Math.max(0, Math.min(0.999, u));
        v = Math.max(0, Math.min(0.999, v));
        for (int i = 0; i < SIZE; i++) {
            double[] a = AREAS[i];
            if (u >= a[0] && u < a[2] && v >= a[1] && v < a[3]) return i;
        }
        return 0;
    }

    /**
     * Where an item of this kind goes when you click at u, v: the slot you clicked if it takes the item and is empty,
     * else the first empty slot that takes it (so a pistol clicked onto the rifle's spot still finds the pistol slot),
     * else -1 (no room).
     */
    public static int slotToPut(double u, double v, ItemKind kind, boolean[] occupied) {
        int hit = slotAt(u, v);
        if (SLOTS[hit].accepts(kind) && !occupied[hit]) return hit;
        for (int i = 0; i < SIZE; i++) if (SLOTS[i].accepts(kind) && !occupied[i]) return i;
        return -1;
    }

    /** Which slot an empty-handed click takes from: the one clicked if it holds something, else -1. */
    public static int slotToTake(double u, double v, boolean[] occupied) {
        int hit = slotAt(u, v);
        return occupied[hit] ? hit : -1;
    }
}
