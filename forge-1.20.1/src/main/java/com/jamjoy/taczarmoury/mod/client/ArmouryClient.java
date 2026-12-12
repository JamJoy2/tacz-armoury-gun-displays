package com.jamjoy.taczarmoury.mod.client;

import com.jamjoy.taczarmoury.core.ItemKind;
import com.jamjoy.taczarmoury.core.RackLayout;
import com.jamjoy.taczarmoury.core.WallLayout;
import com.jamjoy.taczarmoury.mod.Reg;
import com.jamjoy.taczarmoury.mod.Permissions;
import com.jamjoy.taczarmoury.mod.TaczItems;
import com.jamjoy.taczarmoury.mod.block.GunRackBlock;
import com.jamjoy.taczarmoury.mod.block.GunRackBlockEntity;
import com.jamjoy.taczarmoury.mod.block.WallDisplayBlock;
import com.jamjoy.taczarmoury.mod.block.WallDisplayBlockEntity;
import com.jamjoy.taczarmoury.mod.net.MountPacket;
import com.jamjoy.taczarmoury.mod.net.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only setup (Forge 1.20.1): the renderers, the slot menu screens, poses.json (reloads with F3+T), and the
 * crouch + right-click hook that mounts a held gun (TaCZ takes a plain right-click for aiming).
 */
public final class ArmouryClient {
    private ArmouryClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(ArmouryClient::onRenderers);
        modBus.addListener(ArmouryClient::onClientSetup);
        modBus.addListener(ArmouryClient::onReloadListeners);
        // HIGHEST: before TaCZ turns the click into aiming
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ArmouryClient::onUseKey);
    }

    private static void onRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(Reg.WALL_DISPLAY_BE.get(), WallDisplayRenderer::new);
        e.registerBlockEntityRenderer(Reg.AMMO_SHELF_BE.get(), AmmoShelfRenderer::new);
        e.registerBlockEntityRenderer(Reg.GUN_RACK_BE.get(), GunRackRenderer::new);
    }

    private static void onClientSetup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {
            MenuScreens.register(Reg.DISPLAY_MENU.get(), DisplayScreen::new);
            MenuScreens.register(Reg.RACK_MENU.get(), DisplayScreen::new);
        });
    }

    private static void onReloadListeners(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener(Poses.INSTANCE);
    }

    /**
     * Crouch + right-click on a Wall Display or Gun Rack while holding a TaCZ item that has a free slot there: send the
     * mount to the server and swallow the click (no aiming, no vanilla use). Anything else passes through.
     */
    private static void onUseKey(InputEvent.InteractionKeyMappingTriggered e) {
        if (!e.isUseItem()) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || !player.isShiftKeyDown()) return;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = hit.getBlockPos();
        if (!Permissions.mayUse(player, mc.level, pos)) return;   // Stage 2 (P11): not allowed here: leave the click to TaCZ
        BlockState state = mc.level.getBlockState(pos);
        InteractionHand hand = e.getHand();
        ItemStack stack = player.getItemInHand(hand);
        ItemKind kind = TaczItems.kind(stack);
        if (kind == ItemKind.OTHER) return;
        // 0.4.2: only work out the panel position once we know it's one of ours (other blocks have no FACING: crash)
        double[] uv;
        if (state.getBlock() instanceof WallDisplayBlock && mc.level.getBlockEntity(pos) instanceof WallDisplayBlockEntity be) {
            uv = WallDisplayBlock.panelUv(state, pos, hit.getLocation());
            if (WallLayout.slotToPut(uv[0], uv[1], kind, be.occupied()) < 0) return;   // no room: leave the click alone
        } else if (state.getBlock() instanceof GunRackBlock && mc.level.getBlockEntity(pos) instanceof GunRackBlockEntity rack) {
            uv = WallDisplayBlock.panelUv(state, pos, hit.getLocation());
            if (RackLayout.slotToPut(uv[0], kind, rack.occupied()) < 0) return;
        } else {
            return;
        }
        Net.CHANNEL.sendToServer(new MountPacket(pos, (float) uv[0], (float) uv[1], hand == InteractionHand.OFF_HAND));
        e.setSwingHand(true);
        e.setCanceled(true);
    }
}
