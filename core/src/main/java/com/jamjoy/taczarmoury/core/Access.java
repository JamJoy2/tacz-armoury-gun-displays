package com.jamjoy.taczarmoury.core;

/**
 * Stage 2 (P11, 12 Dec 2026; the armoury audit: "Armoury mounting skips permission checks (grief on servers)"): who may
 * put things on a display or take them off. Same rule as building: a player who can't build there (adventure or
 * spectator mode, or inside spawn protection / outside the world border) can look but not touch. Breaking a display
 * is already guarded by the game's own block-breaking rules.
 * <p>
 * Plain Java so the rule is tested; the mod side feeds it {@code player.mayBuild()} and
 * {@code level.mayInteract(player, pos)}, the pair vanilla's bucket uses for the same question.
 */
public final class Access {
    private Access() {
    }

    /**
     * @param check           the server config switch (respectBuildPermissions); off = everyone may, as before 0.4.3
     * @param mayBuild        the player's build ability (false in adventure and spectator mode)
     * @param mayInteractHere the level lets this player change this spot (spawn protection, world border)
     */
    public static boolean mayUse(boolean check, boolean mayBuild, boolean mayInteractHere) {
        return !check || (mayBuild && mayInteractHere);
    }
}
