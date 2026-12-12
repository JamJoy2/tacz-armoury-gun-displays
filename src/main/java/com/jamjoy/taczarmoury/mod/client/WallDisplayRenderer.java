package com.jamjoy.taczarmoury.mod.client;

import com.jamjoy.taczarmoury.core.ItemKind;
import com.jamjoy.taczarmoury.core.WallLayout;
import com.jamjoy.taczarmoury.mod.ArmouryConfig;
import com.jamjoy.taczarmoury.mod.block.WallDisplayBlock;
import com.jamjoy.taczarmoury.mod.block.WallDisplayBlockEntity;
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
 * Draws a Wall Display's items with the normal item renderer (FIXED, like an item frame), so TaCZ's own gun models
 * show. Each slot's place, angle and size come from {@link Poses} (poses.json). Nothing is allocated per frame.
 */
public class WallDisplayRenderer implements BlockEntityRenderer<WallDisplayBlockEntity> {
    private static final float BOARD = 2 / 16f;   // the panel's thickness
    private final ItemRenderer items;

    public WallDisplayRenderer(BlockEntityRendererProvider.Context ctx) {
        this.items = ctx.getItemRenderer();
    }

    @Override
    public void render(WallDisplayBlockEntity be, float partialTick, PoseStack ps, MultiBufferSource buffers, int light, int overlay) {
        if (be.isEmpty()) return;
        BlockState state = be.getBlockState();
        if (!state.hasProperty(WallDisplayBlock.FACING)) return;
        Direction facing = state.getValue(WallDisplayBlock.FACING);
        ps.pushPose();
        // local frame: x = your right as you face the panel, y = up, z = out of the panel; origin = front face centre
        ps.translate(0.5, 0.5, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        ps.translate(0, 0, -0.5 + BOARD);
        int seed = (int) be.getBlockPos().asLong();
        for (int i = 0; i < WallLayout.SIZE; i++) {
            ItemStack stack = be.getItem(i);
            if (stack.isEmpty()) continue;
            Poses.Pose p = Poses.get("wall_display", i, be.kind(i));
            ps.pushPose();
            ps.translate(p.x(), p.y(), p.z());
            if (p.ry() != 0) ps.mulPose(Axis.YP.rotationDegrees(p.ry()));
            if (p.rx() != 0) ps.mulPose(Axis.XP.rotationDegrees(p.rx()));
            if (p.rz() != 0) ps.mulPose(Axis.ZP.rotationDegrees(p.rz()));
            float sc = p.scale();
            if (be.kind(i) == ItemKind.ATTACHMENT) sc *= Poses.attachmentScale(be.attachmentType(i));   // 0.4.0: 2x small ones
            else if (be.kind(i) == ItemKind.LONG_GUN || be.kind(i) == ItemKind.PISTOL) sc *= GunHeldScale.of(stack);   // 0.4.2: held size
            ps.scale(sc, sc, sc);
            items.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buffers, be.getLevel(), seed + i);
            ps.popPose();
        }
        ps.popPose();
    }

    @Override
    public int getViewDistance() {
        return ArmouryConfig.renderDistance();
    }

    /** NeoForge: guns can stick out past the panel; a bigger box so they don't vanish at the screen edge. */
    public AABB getRenderBoundingBox(WallDisplayBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1.0);
    }
}
