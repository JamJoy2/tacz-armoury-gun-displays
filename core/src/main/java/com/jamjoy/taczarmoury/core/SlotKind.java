package com.jamjoy.taczarmoury.core;

/** A slot on a display: which kinds of item fit, and how many of one go in. */
public enum SlotKind {
    /** A rifle, shotgun, sniper, SMG, launcher or machine gun. One. */
    LONG_GUN(1),
    /** A pistol. One. */
    PISTOL(1),
    /** Ammo or an attachment. A stack (only one shows). */
    SMALL(64);

    private final int maxStack;

    SlotKind(int maxStack) {
        this.maxStack = maxStack;
    }

    public boolean accepts(ItemKind k) {
        return switch (this) {
            case LONG_GUN -> k == ItemKind.LONG_GUN;
            case PISTOL -> k == ItemKind.PISTOL;
            case SMALL -> k == ItemKind.AMMO || k == ItemKind.AMMO_BOX || k == ItemKind.ATTACHMENT;
        };
    }

    public int maxStack() {
        return maxStack;
    }
}
