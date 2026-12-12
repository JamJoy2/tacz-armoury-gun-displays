package com.jamjoy.taczarmoury.mod.net;

import com.jamjoy.taczarmoury.mod.Permissions;
import com.jamjoy.taczarmoury.mod.block.GunRackBlock;
import com.jamjoy.taczarmoury.mod.block.GunRackBlockEntity;
import com.jamjoy.taczarmoury.mod.block.WallDisplayBlock;
import com.jamjoy.taczarmoury.mod.block.WallDisplayBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client -> server: "put what I hold in this hand onto the display (Wall Display or Gun Rack) at pos, where I clicked
 * (u, v)". Sent on crouch + right-click while holding a TaCZ item, because TaCZ takes the right-click for aiming. The
 * server checks reach and the block, then does the same insert as a normal click.
 */
public record MountPacket(BlockPos pos, float u, float v, boolean offhand) {
    public static void encode(MountPacket p, FriendlyByteBuf buf) {
        buf.writeBlockPos(p.pos);
        buf.writeFloat(p.u);
        buf.writeFloat(p.v);
        buf.writeBoolean(p.offhand);
    }

    public static MountPacket decode(FriendlyByteBuf buf) {
        return new MountPacket(buf.readBlockPos(), buf.readFloat(), buf.readFloat(), buf.readBoolean());
    }

    public static void handle(MountPacket p, Supplier<NetworkEvent.Context> ctxs) {
        NetworkEvent.Context ctx = ctxs.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;
            ServerLevel level = player.serverLevel();
            if (!level.isLoaded(p.pos) || player.distanceToSqr(Vec3.atCenterOf(p.pos)) > 64.0) return;
            if (!Permissions.mayUse(player, level, p.pos)) return;   // Stage 2 (P11): the packet skipped the build rules
            InteractionHand hand = p.offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            boolean put = false;
            if (level.getBlockEntity(p.pos) instanceof WallDisplayBlockEntity be) {
                put = WallDisplayBlock.insert(level, p.pos, be, player, hand, p.u, p.v);
            } else if (level.getBlockEntity(p.pos) instanceof GunRackBlockEntity rack) {
                put = GunRackBlock.insert(level, p.pos, rack, player, hand, p.u);
            }
            if (put) player.swing(hand, true);
        });
        ctx.setPacketHandled(true);
    }
}
