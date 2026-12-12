package com.jamjoy.taczarmoury.mod.net;

import com.jamjoy.taczarmoury.mod.Permissions;
import com.jamjoy.taczarmoury.mod.TaczArmoury;
import com.jamjoy.taczarmoury.mod.block.GunRackBlock;
import com.jamjoy.taczarmoury.mod.block.GunRackBlockEntity;
import com.jamjoy.taczarmoury.mod.block.WallDisplayBlock;
import com.jamjoy.taczarmoury.mod.block.WallDisplayBlockEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client -> server: "put what I hold in this hand onto the display at pos, where I clicked (u, v)". Sent on crouch +
 * right-click while holding a TaCZ item, because TaCZ takes the right-click for aiming and the normal block click never
 * happens. The server checks reach and the block, then does the same insert as a normal click.
 */
public record MountPayload(BlockPos pos, float u, float v, boolean offhand) implements CustomPacketPayload {
    public static final Type<MountPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TaczArmoury.MODID, "mount"));
    public static final StreamCodec<ByteBuf, MountPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, MountPayload::pos,
            ByteBufCodecs.FLOAT, MountPayload::u,
            ByteBufCodecs.FLOAT, MountPayload::v,
            ByteBufCodecs.BOOL, MountPayload::offhand,
            MountPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent e) {
        e.registrar("1").playToServer(TYPE, CODEC, MountPayload::handle);
    }

    private static void handle(MountPayload p, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;
            var level = player.serverLevel();
            if (!level.isLoaded(p.pos()) || !player.canInteractWithBlock(p.pos(), 1.0)) return;
            if (!Permissions.mayUse(player, level, p.pos())) return;   // Stage 2 (P11): the packet skipped the build rules
            InteractionHand hand = p.offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            boolean put = false;
            if (level.getBlockEntity(p.pos()) instanceof WallDisplayBlockEntity be) {
                put = WallDisplayBlock.insert(level, p.pos(), be, player, hand, p.u(), p.v());
            } else if (level.getBlockEntity(p.pos()) instanceof GunRackBlockEntity rack) {   // 0.4.0
                put = GunRackBlock.insert(level, p.pos(), rack, player, hand, p.u());
            }
            if (put) player.swing(hand, true);
        });
    }
}
