package com.jamjoy.taczarmoury.mod.client;

import com.jamjoy.taczarmoury.core.ShelfLayout;
import com.jamjoy.taczarmoury.mod.ArmouryConfig;
import com.jamjoy.taczarmoury.mod.block.AmmoShelfBlock;
import com.jamjoy.taczarmoury.mod.block.AmmoShelfBlockEntity;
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

/**
 * 0.3.0: draws an Ammo Shelf's ammo and ammo boxes standing on its shelves, with TaCZ's own models (FIXED, like the
 * Wall Display). Places come from poses.json ("ammo_shelf", one entry per spot, by kind ammo / ammo_box): tune them in
 * game with F3+T. The frame: x your right as you face the shelf, y up, z out of the back panel; origin = the centre of
 * the back panel's front face.
 */
public class AmmoShelfRenderer implements BlockEntityRenderer<AmmoShelfBlockEntity> {
    private final ItemRenderer items;

    public AmmoShelfRenderer(BlockEntityRendererProvider.Context ctx) {
        this.items = ctx.getItemRenderer();
    }

    @Override
    public void render(AmmoShelfBlockEntity be, float partialTick, PoseStack ps, MultiBufferSource buffers, int light, int overlay) {
        if (be.isEmpty()) return;
        BlockState state = be.getBlockState();
        if (!state.hasProperty(AmmoShelfBlock.FACING)) return;
        Direction facing = state.getValue(AmmoShelfBlock.FACING);
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        ps.translate(0, 0, -0.5 + 1 / 16f);
        int seed = (int) be.getBlockPos().asLong();
        for (int i = 0; i < ShelfLayout.SIZE; i++) {
            ItemStack stack = be.getItem(i);
            if (stack.isEmpty()) continue;
            Poses.Pose p = Poses.get("ammo_shelf", i, be.kind(i));
            ps.pushPose();
            ps.translate(p.x(), p.y(), p.z());
            if (p.ry() != 0) ps.mulPose(Axis.YP.rotationDegrees(p.ry()));
            if (p.rx() != 0) ps.mulPose(Axis.XP.rotationDegrees(p.rx()));
            if (p.rz() != 0) ps.mulPose(Axis.ZP.rotationDegrees(p.rz()));
            ps.scale(p.scale(), p.scale(), p.scale());
            items.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buffers, be.getLevel(), seed + i);
            ps.popPose();
        }
        ps.popPose();
    }

    @Override
    public int getViewDistance() {
        return ArmouryConfig.renderDistance();
    }
}
