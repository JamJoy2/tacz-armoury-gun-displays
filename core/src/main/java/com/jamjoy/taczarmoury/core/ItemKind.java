package com.jamjoy.taczarmoury.core;

/**
 * What a display can hold, worked out from a TaCZ item's id (and, for a gun, TaCZ's gun type). Plain Java: the mod
 * passes in the strings, so the rules are tested offline.
 */
public enum ItemKind {
    LONG_GUN,
    PISTOL,
    AMMO,
    /** A TaCZ ammo box: drawn smaller than loose ammo (its model is big). */
    AMMO_BOX,
    ATTACHMENT,
    /** Not a TaCZ item a display takes. */
    OTHER;

    private final String key = name().toLowerCase(java.util.Locale.ROOT);

    /**
     * @param namespace the item id's namespace ("tacz")
     * @param path      the item id's path ("modern_kinetic_gun", "ammo", "ammo_box", "attachment", ...)
     * @param gunType   TaCZ's gun type for a gun ("pistol", "rifle", "sniper", "shotgun", "smg", "rpg", "mg"), or null
     *                  if unknown (then a gun counts as a long gun)
     */
    public static ItemKind of(String namespace, String path, String gunType) {
        if (!"tacz".equals(namespace) || path == null) return OTHER;
        return switch (path) {
            case "modern_kinetic_gun" -> "pistol".equals(gunType) ? PISTOL : LONG_GUN;
            case "ammo" -> AMMO;
            case "ammo_box" -> AMMO_BOX;
            case "attachment" -> ATTACHMENT;
            default -> OTHER;
        };
    }

    /** The key this kind has in poses.json ("long_gun", "pistol", "ammo", "attachment"). */
    public String key() {
        return key;
    }
}
