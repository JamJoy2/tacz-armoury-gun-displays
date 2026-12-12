package com.jamjoy.taczarmoury.core;

/**
 * 0.1.0 checks for the display rules: item kinds from TaCZ ids, which slot takes what, and the Wall Display's click
 * areas (cover the panel, no overlaps, put / take pick the right slot).
 *   java -cp ... com.jamjoy.taczarmoury.core.LayoutTests
 */
public final class LayoutTests {
    private static int failures = 0;
    private static long checks = 0;

    public static void main(String[] args) {
        rackFit();
        kinds();
        slots();
        areas();
        putAndTake();
        shelf();
        rack();
        attachmentScale();
        access();
        System.out.println("LayoutTests: " + checks + " checks, " + failures + " failures");
        if (failures > 0) System.exit(1);
    }

    static void kinds() {
        check(ItemKind.of("tacz", "modern_kinetic_gun", "pistol") == ItemKind.PISTOL, "pistol");
        for (String t : new String[]{"rifle", "sniper", "shotgun", "smg", "rpg", "mg", null, "something_new"})
            check(ItemKind.of("tacz", "modern_kinetic_gun", t) == ItemKind.LONG_GUN, "long gun " + t);
        check(ItemKind.of("tacz", "ammo", null) == ItemKind.AMMO, "ammo");
        check(ItemKind.of("tacz", "ammo_box", null) == ItemKind.AMMO_BOX, "ammo box");
        check(SlotKind.SMALL.accepts(ItemKind.AMMO_BOX) && !SlotKind.PISTOL.accepts(ItemKind.AMMO_BOX), "ammo box: small slot");
        check(ItemKind.of("tacz", "attachment", null) == ItemKind.ATTACHMENT, "attachment");
        check(ItemKind.of("tacz", "gun_smith_table", null) == ItemKind.OTHER, "workbench");
        check(ItemKind.of("minecraft", "modern_kinetic_gun", "pistol") == ItemKind.OTHER, "other namespace");
        check(ItemKind.of("minecraft", "bow", null) == ItemKind.OTHER, "bow");
        check(ItemKind.LONG_GUN.key().equals("long_gun"), "key");
    }

    static void slots() {
        for (SlotKind s : SlotKind.values()) check(!s.accepts(ItemKind.OTHER), s + " takes nothing else");
        check(SlotKind.LONG_GUN.accepts(ItemKind.LONG_GUN) && !SlotKind.LONG_GUN.accepts(ItemKind.PISTOL), "long gun slot");
        check(SlotKind.PISTOL.accepts(ItemKind.PISTOL) && !SlotKind.PISTOL.accepts(ItemKind.LONG_GUN), "pistol slot");
        check(SlotKind.SMALL.accepts(ItemKind.AMMO) && SlotKind.SMALL.accepts(ItemKind.ATTACHMENT), "small slot");
        check(!SlotKind.SMALL.accepts(ItemKind.PISTOL), "small slot: no guns");
        check(SlotKind.LONG_GUN.maxStack() == 1 && SlotKind.PISTOL.maxStack() == 1, "one gun per slot");
        check(WallLayout.AREAS.length == WallLayout.SIZE, "an area per slot");
    }

    /** Every point of the panel is in exactly one slot's area, and slotAt agrees. */
    static void areas() {
        int n = 200;
        for (int a = 0; a < n; a++) {
            for (int b = 0; b < n; b++) {
                double u = (a + 0.5) / n, v = (b + 0.5) / n;
                int hits = 0, which = -1;
                for (int i = 0; i < WallLayout.SIZE; i++) {
                    double[] r = WallLayout.AREAS[i];
                    if (u >= r[0] && u < r[2] && v >= r[1] && v < r[3]) {
                        hits++;
                        which = i;
                    }
                }
                check(hits == 1, "one area at " + u + "," + v);
                check(WallLayout.slotAt(u, v) == which, "slotAt " + u + "," + v);
            }
        }
        // clicks on the very edge (hit results can be a hair outside) still land in a slot
        for (double u : new double[]{-0.01, 0, 1, 1.01})
            for (double v : new double[]{-0.01, 0, 1, 1.01}) {
                int s = WallLayout.slotAt(u, v);
                check(s >= 0 && s < WallLayout.SIZE, "edge " + u + "," + v);
            }
        check(WallLayout.slotAt(0.5, 0.75) == 0, "top: long gun");
        check(WallLayout.slotAt(0.2, 0.2) == 1, "bottom left: pistol");
        check(WallLayout.slotAt(0.6, 0.1) == 2 && WallLayout.slotAt(0.9, 0.1) == 2, "bottom right, low: first small");
        check(WallLayout.slotAt(0.6, 0.4) == 3 && WallLayout.slotAt(0.9, 0.4) == 3, "bottom right, high: second small above it");
    }

    static void putAndTake() {
        boolean[] none = new boolean[WallLayout.SIZE];
        check(WallLayout.slotToPut(0.5, 0.75, ItemKind.LONG_GUN, none) == 0, "rifle on top");
        check(WallLayout.slotToPut(0.5, 0.75, ItemKind.PISTOL, none) == 1, "pistol clicked on top finds its slot");
        check(WallLayout.slotToPut(0.9, 0.4, ItemKind.AMMO, none) == 3, "ammo where clicked");
        check(WallLayout.slotToPut(0.2, 0.2, ItemKind.ATTACHMENT, none) == 2, "attachment on the pistol spot: first small");
        check(WallLayout.slotToPut(0.5, 0.5, ItemKind.OTHER, none) == -1, "nothing else");
        boolean[] full = {true, true, true, true};
        for (ItemKind k : ItemKind.values()) check(WallLayout.slotToPut(0.5, 0.5, k, full) == -1, "full: " + k);
        boolean[] smallTaken = {false, false, true, false};
        check(WallLayout.slotToPut(0.6, 0.1, ItemKind.AMMO, smallTaken) == 3, "taken small: the other");
        check(WallLayout.slotToTake(0.6, 0.1, smallTaken) == 2, "take what you click");
        check(WallLayout.slotToTake(0.5, 0.75, smallTaken) == -1, "click an empty slot: nothing");
    }

    /** 0.3.0: the Ammo Shelf: six spots, ammo and ammo boxes only, put / take by where you click. */
    static void shelf() {
        boolean[] none = new boolean[ShelfLayout.SIZE];
        check(ShelfLayout.accepts(ItemKind.AMMO) && ShelfLayout.accepts(ItemKind.AMMO_BOX), "shelf takes ammo and boxes");
        for (ItemKind k : new ItemKind[]{ItemKind.LONG_GUN, ItemKind.PISTOL, ItemKind.ATTACHMENT, ItemKind.OTHER})
            check(ShelfLayout.slotToPut(0.5, 0.5, k, none) == -1, "shelf refuses " + k);
        int seen = 0;
        for (int i = 0; i < 100; i++)
            for (int j = 0; j < 100; j++) {
                int s = ShelfLayout.slotAt(i / 100.0, j / 100.0);
                check(s >= 0 && s < ShelfLayout.SIZE, "shelf spot in range");
                seen |= 1 << s;
            }
        check(seen == (1 << ShelfLayout.SIZE) - 1, "every shelf spot is clickable");
        check(ShelfLayout.slotAt(0.1, 0.1) == 0 && ShelfLayout.slotAt(0.9, 0.1) == 2 && ShelfLayout.slotAt(0.5, 0.9) == 4, "shelf spots by row and column");
        check(ShelfLayout.slotToPut(0.1, 0.1, ItemKind.AMMO_BOX, none) == 0, "box where clicked");
        boolean[] o = new boolean[ShelfLayout.SIZE];
        o[0] = true;
        check(ShelfLayout.slotToPut(0.1, 0.1, ItemKind.AMMO, o) == 1, "next free on the same shelf");
        o[1] = o[2] = true;
        check(ShelfLayout.slotToPut(0.1, 0.1, ItemKind.AMMO, o) == 3, "bottom full: the top shelf");
        java.util.Arrays.fill(o, true);
        check(ShelfLayout.slotToPut(0.5, 0.5, ItemKind.AMMO, o) == -1, "full shelf");
        check(ShelfLayout.slotToTake(0.9, 0.9, o) == 5 && ShelfLayout.slotToTake(0.9, 0.9, none) == -1, "take what you click");
    }

    /** 0.4.0: the Gun Rack: four long guns side by side, put / take by where you click across it. */
    static void rack() {
        boolean[] none = new boolean[RackLayout.SIZE];
        check(RackLayout.accepts(ItemKind.LONG_GUN), "rack takes long guns");
        for (ItemKind k : new ItemKind[]{ItemKind.PISTOL, ItemKind.AMMO, ItemKind.AMMO_BOX, ItemKind.ATTACHMENT, ItemKind.OTHER})
            check(RackLayout.slotToPut(0.5, k, none) == -1, "rack refuses " + k);
        int seen = 0;
        for (int i = -5; i <= 105; i++) {
            int s = RackLayout.slotAt(i / 100.0);
            check(s >= 0 && s < RackLayout.SIZE, "rack slot in range " + i);
            seen |= 1 << s;
        }
        check(seen == (1 << RackLayout.SIZE) - 1, "every rack slot is clickable");
        check(RackLayout.slotAt(0.1) == 0 && RackLayout.slotAt(0.3) == 1 && RackLayout.slotAt(0.6) == 2 && RackLayout.slotAt(0.9) == 3, "rack slots left to right");
        check(RackLayout.slotToPut(0.6, ItemKind.LONG_GUN, none) == 2, "gun where clicked");
        boolean[] o = {false, true, true, false};
        check(RackLayout.slotToPut(0.3, ItemKind.LONG_GUN, o) == 0, "taken: nearest free, left first");
        check(RackLayout.slotToPut(0.6, ItemKind.LONG_GUN, o) == 3, "taken: nearest free on the right");
        check(RackLayout.slotToPut(0.6, ItemKind.LONG_GUN, new boolean[]{true, true, true, true}) == -1, "full rack");
        check(RackLayout.slotToTake(0.3, o) == 1 && RackLayout.slotToTake(0.1, o) == -1, "take what you click");
    }

    /** 0.4.1: every attachment type is bigger than before, the tiniest models (grip, laser) the most; overrides win. */
    static void attachmentScale() {
        java.util.Map<String, Float> none = java.util.Map.of();
        for (String t : new String[]{"scope", "MUZZLE", "laser", "stock", "Grip", "extended_mag"})
            check(AttachmentScale.of(none, t) > 1f, "bigger: " + t);
        check(AttachmentScale.of(none, "grip") > AttachmentScale.of(none, "scope"), "grips grow more than scopes");
        check(AttachmentScale.of(none, "laser") > AttachmentScale.of(none, "muzzle"), "lasers grow more than muzzles");
        check(AttachmentScale.of(none, null) == 1f && AttachmentScale.of(none, "none") == 1f, "unknown: as is");
        check(AttachmentScale.of(java.util.Map.of("scope", 1.5f), "SCOPE") == 1.5f, "override wins");
        check(AttachmentScale.of(java.util.Map.of("scope", -1f), "scope") == 1f, "bad override ignored");
    }

    private static void check(boolean ok, String what) {
        checks++;
        if (!ok) {
            failures++;
            if (failures <= 20) System.out.println("FAIL: " + what);
        }
    }

    /** 0.4.2: fitting guns of any size to the rack. */
    static void rackFit() {
        // a 3-block-tall model asked for at 0.85 is shrunk to the target, stands on the floor, centred on its slot
        float[] f = RackFit.fit(new float[]{-0.2f, -1.6f, -0.1f}, new float[]{0.4f, 1.4f, 0.1f}, 0.34f, 0f, 0.85f);
        check(f != null, "a measured gun fits");
        float s = f[0];
        check(Math.abs(s * 3.0f - RackFit.TARGET_HEIGHT) < 1e-4, "tall gun shrunk to the target height");
        check(Math.abs(f[2] + s * -1.6f - RackFit.FLOOR) < 1e-4, "its bottom on the rack floor");
        check(Math.abs(f[1] + s * 0.1f - 0.34f) < 1e-4, "centred across its slot");
        check(Math.abs(f[3] + s * 0f - 0f) < 1e-4, "centred in depth");
        check(f[2] + s * 1.4f - RackFit.FLOOR <= RackFit.TARGET_HEIGHT + 1e-4, "no taller than the target");
        // a gun that fits is drawn at exactly the size asked for (the wall's)
        float[] g = RackFit.fit(new float[]{0, 0, 0}, new float[]{0.2f, 0.5f, 0.1f}, 0f, 0f, 0.85f);
        check(g != null && Math.abs(g[0] - 0.85f) < 1e-6, "short gun keeps the asked size");
        float[] w = RackFit.fit(new float[]{-0.3f, -1.0f, -0.1f}, new float[]{0.3f, 1.0f, 0.1f}, 0f, 0f, 0.47f);
        check(w != null && Math.abs(w[0] - 0.47f) < 1e-6, "a normal rifle at the wall's held size (0.94 x 0.5) is drawn at that size");
        check(Math.abs(g[2] - RackFit.FLOOR) < 1e-4, "short gun stands on the floor too");
        // unmeasurable models fall back to the pose
        check(RackFit.fit(null, null, 0, 0, 0.85f) == null, "nothing measured: pose");
        check(RackFit.fit(new float[]{0, 1, 0}, new float[]{0, 1, 0}, 0, 0, 0.85f) == null, "flat: pose");
        check(RackFit.fit(new float[]{0, Float.NaN, 0}, new float[]{0, 1, 0}, 0, 0, 0.85f) == null, "NaN: pose");
        // every size from tiny to huge: within the target, on the floor
        for (float h = 0.05f; h < 12f; h *= 1.3f) {
            float[] k = RackFit.fit(new float[]{-1, -h / 3, -1}, new float[]{1, 2 * h / 3, 1}, 0.115f, 0.05f, 0.85f);
            check(k[0] * h <= RackFit.TARGET_HEIGHT + 1e-4, "height " + h + " within the target");
            check(Math.abs(k[2] + k[0] * (-h / 3) - RackFit.FLOOR) < 1e-4, "height " + h + " on the floor");
        }
    }

    /** Stage 2 (P11): only a player who may build here can mount or take; the switch off restores the old rule. */
    static void access() {
        for (boolean b : new boolean[]{false, true}) {
            for (boolean i : new boolean[]{false, true}) {
                check(Access.mayUse(false, b, i), "switch off: everyone may (" + b + ", " + i + ")");
                check(Access.mayUse(true, b, i) == (b && i), "switch on: build and interact both needed (" + b + ", " + i + ")");
            }
        }
        check(!Access.mayUse(true, false, true), "adventure / spectator: look, don't touch");
        check(!Access.mayUse(true, true, false), "spawn protection: look, don't touch");
    }
}
