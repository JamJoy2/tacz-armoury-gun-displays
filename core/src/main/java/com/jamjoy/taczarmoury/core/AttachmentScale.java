package com.jamjoy.taczarmoury.core;

import java.util.Locale;
import java.util.Map;

/**
 * 0.4.0 (James: "attachments look way too small"): how much bigger an attachment is drawn on a display than the slot's
 * pose says, by TaCZ attachment type, so each reads at a sensible size next to the rifle on the same board. 0.4.1
 * (James: "make more sense"): grips and lasers are the tiniest models, so they get the most (3x, 2.6x); scopes 1.7x,
 * stocks 1.8x, muzzle devices 1.6x, extended mags 1.4x. poses.json can override any of these ("attachment_scale").
 */
public final class AttachmentScale {
    /** TaCZ attachment type (lower case: scope, muzzle, stock, grip, laser, extended_mag) -> multiplier. */
    public static final Map<String, Float> DEFAULTS = Map.of(
            "scope", 1.7f,
            "muzzle", 1.6f,
            "laser", 2.6f,
            "stock", 1.8f,
            "grip", 3.0f,
            "extended_mag", 1.4f);

    private AttachmentScale() {
    }

    /**
     * @param overrides from poses.json (may be empty, never null)
     * @param type      TaCZ's attachment type name, any case, or null if it couldn't be read
     * @return the multiplier: an override, else the default, else 1
     */
    public static float of(Map<String, Float> overrides, String type) {
        if (type == null) return 1f;
        String t = type.toLowerCase(Locale.ROOT);
        Float f = overrides.get(t);
        if (f == null) f = DEFAULTS.get(t);
        return f == null || f <= 0 ? 1f : f;
    }
}
