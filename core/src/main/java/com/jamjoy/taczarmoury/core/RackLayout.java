package com.jamjoy.taczarmoury.core;

/**
 * 0.4.0: the Gun Rack's slots (James: "add in gun stand"). A floor rack, four long guns standing upright side by side,
 * as you face its front: u left to right (0..1).
 * <pre>
 *   |  |  |  |      guns stand barrel up
 *   | 0| 1| 2| 3|   one slot per quarter of the width
 *   +--+--+--+--+   base tray
 * </pre>
 * Only long guns (rifles, shotguns, snipers, SMGs, launchers, MGs). Racks side by side read as one long rack.
 */
public final class RackLayout {
    public static final int SIZE = 4;

    private RackLayout() {
    }

    public static boolean accepts(ItemKind kind) {
        return kind == ItemKind.LONG_GUN;
    }

    /** The slot under a point of the front (clamped into it). Height doesn't matter: a gun fills its whole column. */
    public static int slotAt(double u) {
        return (int) (Math.max(0, Math.min(0.999, u)) * SIZE);
    }

    /** Where a gun clicked at u goes: that slot if free, else the nearest free one (left first on a tie); -1 if full. */
    public static int slotToPut(double u, ItemKind kind, boolean[] occupied) {
        if (!accepts(kind)) return -1;
        int hit = slotAt(u);
        if (!occupied[hit]) return hit;
        for (int d = 1; d < SIZE; d++) {
            for (int c : new int[]{hit - d, hit + d}) {
                if (c >= 0 && c < SIZE && !occupied[c]) return c;
            }
        }
        return -1;
    }

    /** Which slot an empty-handed click takes from: the one clicked if it holds a gun, else -1. */
    public static int slotToTake(double u, boolean[] occupied) {
        int hit = slotAt(u);
        return occupied[hit] ? hit : -1;
    }
}
