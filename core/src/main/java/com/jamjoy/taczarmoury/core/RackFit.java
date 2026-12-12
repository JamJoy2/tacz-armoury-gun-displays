package com.jamjoy.taczarmoury.core;

/**
 * 0.4.2 (James: "the gun rack still renders the model a bit large"): fitting a gun to the rack by its real size. Each
 * gun pack draws its guns at its own item-frame size, so one fixed scale leaves some guns two or three blocks tall. The
 * renderer measures a gun's model once (its bounds, already turned upright by the pose's rotation) and this works
 * out how to draw it: at the size asked for (0.4.2: the same as the Wall Display, the gun's held size), only shrunk if
 * that would still stand taller than {@link #TARGET_HEIGHT} (a safety net for odd packs), centred on the slot and
 * standing on the rack's floor.
 * <p>
 * Coordinates are the rack's frame: block centre at 0, y up; the floor of the tray is {@link #FLOOR}.
 */
public final class RackFit {
    /** The tallest a standing gun is ever drawn, in blocks (only odd packs get near it at held size). */
    public static final float TARGET_HEIGHT = 1.6f;
    /** Top of the rack's tray floor, from the block centre. */
    public static final float FLOOR = -0.44f;
    /** Models flatter than this (or empty) can't be measured: fall back to the pose. */
    static final float MIN_EXTENT = 1e-3f;

    private RackFit() {
    }

    /**
     * How to draw a measured gun: scale, then translate (applied after the rotation, in the rack's frame).
     *
     * @param min        the model's bounds at scale 1, rotated upright: x, y, z
     * @param max        likewise
     * @param slotX      the slot's centre across the rack (the pose's x)
     * @param slotZ      the slot's depth (the pose's z)
     * @param poseScale  the size to draw at (the rack pose's scale times the gun's held size): shrunk only past the target
     * @return {scale, tx, ty, tz}: draw at the rotated model's origin moved by t, scaled by scale; null if unmeasured
     */
    public static float[] fit(float[] min, float[] max, float slotX, float slotZ, float poseScale) {
        if (min == null || max == null) return null;
        float h = max[1] - min[1];
        if (!(h > MIN_EXTENT) || !Float.isFinite(h)) return null;
        float s = Math.min(poseScale, TARGET_HEIGHT / h);
        float cx = (min[0] + max[0]) / 2, cz = (min[2] + max[2]) / 2;
        // after scaling about the model origin, a point p lands at t + s*p: put the centre on the slot, the bottom on the floor
        float tx = slotX - s * cx;
        float ty = FLOOR - s * min[1];
        float tz = slotZ - s * cz;
        return new float[]{s, tx, ty, tz};
    }
}
