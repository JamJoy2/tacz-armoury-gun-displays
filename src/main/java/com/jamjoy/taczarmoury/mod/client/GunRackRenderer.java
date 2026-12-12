package com.jamjoy.taczarmoury.mod.client;

import com.jamjoy.taczarmoury.core.RackFit;
import com.jamjoy.taczarmoury.core.RackLayout;
import com.jamjoy.taczarmoury.mod.ArmouryConfig;
import com.jamjoy.taczarmoury.mod.block.GunRackBlock;
import com.jamjoy.taczarmoury.mod.block.GunRackBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 0.4.0: draws a Gun Rack's guns standing barrel up, with TaCZ's own models (FIXED, like the other displays). Places
 * come from poses.json ("gun_rack", one entry per slot): tune them in game with F3+T. The frame: x your right as you
 * face the rack's front, y up, z out of the front; origin = the centre of the block.
 * 0.4.2: drawn at the same size as on the Wall Display (pose scale 0.94 times the gun's held size, GunHeldScale);
 * each gun is measured once so it stands on the tray, centred in its slot (core RackFit; the pose's y is no longer
 * used). Config fitRackGuns = false goes back to the pose's offset as written.
 */
public class GunRackRenderer implements BlockEntityRenderer<GunRackBlockEntity> {
    private final ItemRenderer items;

    public GunRackRenderer(BlockEntityRendererProvider.Context ctx) {
        this.items = ctx.getItemRenderer();
    }

    @Override
    public void render(GunRackBlockEntity be, float partialTick, PoseStack ps, MultiBufferSource buffers, int light, int overlay) {
        if (be.isEmpty()) return;
        BlockState state = be.getBlockState();
        if (!state.hasProperty(GunRackBlock.FACING)) return;
        Direction facing = state.getValue(GunRackBlock.FACING);
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        int seed = (int) be.getBlockPos().asLong();
        for (int i = 0; i < RackLayout.SIZE; i++) {
            ItemStack stack = be.getItem(i);
            if (stack.isEmpty()) continue;
            Poses.Pose p = Poses.get("gun_rack", i, be.kind(i));
            ps.pushPose();
            // 0.4.2: the Wall Display's size for this gun, standing on the tray, centred (core RackFit)
            GunBounds.Box box = ArmouryConfig.fitRackGuns() ? GunBounds.of(items, stack, be.getLevel(), p.rx(), p.ry(), p.rz()) : null;
            float size = p.scale() * GunHeldScale.of(stack);   // the same size as on the Wall Display (its held size)
            float[] fit = box == null ? null : RackFit.fit(box.min(), box.max(), p.x(), p.z(), size);
            if (fit != null) {
                ps.translate(fit[1], fit[2], fit[3]);
                ps.scale(fit[0], fit[0], fit[0]);
            } else {
                ps.translate(p.x(), p.y(), p.z());
            }
            if (p.ry() != 0) ps.mulPose(Axis.YP.rotationDegrees(p.ry()));
            if (p.rx() != 0) ps.mulPose(Axis.XP.rotationDegrees(p.rx()));
            if (p.rz() != 0) ps.mulPose(Axis.ZP.rotationDegrees(p.rz()));
            if (fit == null) ps.scale(size, size, size);
            items.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buffers, be.getLevel(), seed + i);
            ps.popPose();
        }
        ps.popPose();
    }

    @Override
    public int getViewDistance() {
        return ArmouryConfig.renderDistance();
    }

    /** Upright guns stand taller than the block: a bigger box so they don't vanish at the screen edge. */
    public AABB getRenderBoundingBox(GunRackBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(0.5).expandTowards(0, 1, 0);
    }
}
