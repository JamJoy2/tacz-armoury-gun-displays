package com.jamjoy.taczarmoury.mod.client;

import com.jamjoy.taczarmoury.mod.menu.DisplayMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** The slot menu: the vanilla hopper screen, with its slot backgrounds past the display's slots covered over. */
public class DisplayScreen extends AbstractContainerScreen<DisplayMenu> {
    private static final ResourceLocation BG = new ResourceLocation("textures/gui/container/hopper.png");

    public DisplayScreen(DisplayMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageHeight = 133;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);   // 1.20.1: not done for us
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2, y = (height - imageHeight) / 2;
        g.blit(BG, x, y, 0, 0, imageWidth, imageHeight);
        // the hopper has five slots; cover the ones the display doesn't use with plain panel from left of the row
        for (int i = menu.displaySlots(); i < 5; i++) g.blit(BG, x + 43 + i * 18, y + 19, 7, 19, 18, 18);
    }
}
