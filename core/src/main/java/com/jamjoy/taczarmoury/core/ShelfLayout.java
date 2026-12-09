package com.jamjoy.taczarmoury.core;

/**
 * 0.3.0: the Ammo Shelf's slots (James: "shelf for the ammo box model when placed"). Two shelves of three spots, as you
 * face it: u left to right (0..1), v bottom to top (0..1).
 * <pre>
 *   +-------+-------+-------+
 *   |   3   |   4   |   5   |   top shelf    (v 0.5 .. 1)
 *   +-------+-------+-------+
 *   |   0   |   1   |   2   |   bottom shelf (v 0 .. 0.5)
 *   +-------+-------+-------+
 * </pre>
 * Every spot takes loose TaCZ ammo or an ammo box, nothing else.
 */
public final class ShelfLayout {
    public static final int COLS = 3, ROWS = 2, SIZE = COLS * ROWS;

    private ShelfLayout() {
    }

    public static boolean accepts(ItemKind kind) {
        return kind == ItemKind.AMMO || kind == ItemKind.AMMO_BOX;
    }

    /** The spot under a point of the front (clamped into it). */
    public static int slotAt(double u, double v) {
        int c = (int) (Math.max(0, Math.min(0.999, u)) * COLS);
        int r = (int) (Math.max(0, Math.min(0.999, v)) * ROWS);
        return r * COLS + c;
    }

    /** Where ammo clicked at u, v goes: the spot clicked if free, else the nearest free one on that shelf, else any; -1 if full. */
    public static int slotToPut(double u, double v, ItemKind kind, boolean[] occupied) {
        if (!accepts(kind)) return -1;
        int hit = slotAt(u, v);
        if (!occupied[hit]) return hit;
        int row = hit / COLS, col = hit % COLS;
        for (int d = 1; d < COLS; d++) {
            for (int c : new int[]{col - d, col + d}) {
                if (c >= 0 && c < COLS && !occupied[row * COLS + c]) return row * COLS + c;
            }
        }
        for (int i = 0; i < SIZE; i++) if (!occupied[i]) return i;
        return -1;
    }

    /** Which spot an empty-handed click takes from: the one clicked if it holds something, else -1. */
    public static int slotToTake(double u, double v, boolean[] occupied) {
        int hit = slotAt(u, v);
        return occupied[hit] ? hit : -1;
    }
}
