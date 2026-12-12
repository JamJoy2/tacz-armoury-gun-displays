package com.jamjoy.taczarmoury.mod;

import com.jamjoy.taczarmoury.core.Access;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Stage 2 (P11): mounting on and taking off displays follows the build rules (core {@link Access}). Before 0.4.3 any
 * player could empty a protected armoury (adventure mode, spawn protection) by clicking or with the mount packet.
 * The check is server-side truth; the client asks the same question only so it doesn't swing or eat the click for
 * nothing. Switch: respectBuildPermissions in serverconfig/tacz_armoury-server.toml (per world).
 */
public final class Permissions {
    private Permissions() {
    }

    public static boolean mayUse(Player player, Level level, BlockPos pos) {
        // the pair vanilla's BucketItem asks before it changes a block: the player's build ability, and the level's
        // say (ServerLevel: spawn protection and the world border)
        return Access.mayUse(ArmouryConfig.respectBuildPermissions(), player.mayBuild(), level.mayInteract(player, pos));
    }
}
