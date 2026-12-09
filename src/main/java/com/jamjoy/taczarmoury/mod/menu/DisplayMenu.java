package com.jamjoy.taczarmoury.mod.menu;

import com.jamjoy.taczarmoury.core.RackLayout;
import com.jamjoy.taczarmoury.core.SlotKind;
import com.jamjoy.taczarmoury.core.WallLayout;
import com.jamjoy.taczarmoury.mod.Reg;
import com.jamjoy.taczarmoury.mod.TaczItems;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * A display's slot menu (hopper-sized: the display's slots in a row, then your inventory). Each slot only takes what
 * fits it: long gun, pistol, small (ammo / attachment). 0.4.0: one class for the Wall Display and the Gun Rack (four
 * long-gun slots), each with its own menu type so the client builds the same slots as the server.
 */
public class DisplayMenu extends AbstractContainerMenu {
    /** 0.4.0: the Gun Rack's four slots, all long guns. */
    public static final SlotKind[] RACK_SLOTS = {SlotKind.LONG_GUN, SlotKind.LONG_GUN, SlotKind.LONG_GUN, SlotKind.LONG_GUN};

    private final Container box;
    private final int size;

    /** Client side: empty stand-ins, filled by the server's slot sync. */
    public static DisplayMenu clientWall(int id, Inventory inv) {
        return wall(id, inv, new SimpleContainer(WallLayout.SIZE));
    }

    public static DisplayMenu clientRack(int id, Inventory inv) {
        return rack(id, inv, new SimpleContainer(RackLayout.SIZE));
    }

    public static DisplayMenu wall(int id, Inventory inv, Container box) {
        return new DisplayMenu(Reg.DISPLAY_MENU.get(), id, inv, box, WallLayout.SLOTS);
    }

    public static DisplayMenu rack(int id, Inventory inv, Container box) {
        return new DisplayMenu(Reg.RACK_MENU.get(), id, inv, box, RACK_SLOTS);
    }

    private DisplayMenu(MenuType<?> type, int id, Inventory inv, Container box, SlotKind[] kinds) {
        super(type, id);
        this.box = box;
        this.size = kinds.length;
        checkContainerSize(box, size);
        box.startOpen(inv.player);
        for (int i = 0; i < size; i++) addSlot(new DisplaySlot(box, i, 44 + i * 18, 20, kinds[i]));
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, r * 18 + 51));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 109));
    }

    public int displaySlots() {
        return size;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < size) {
            if (!moveItemStackTo(stack, size, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, size, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return box.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        box.stopOpen(player);
    }

    /** A display slot: only its kind, one gun or a stack of small items. */
    static final class DisplaySlot extends Slot {
        private final SlotKind kind;

        DisplaySlot(Container box, int slot, int x, int y, SlotKind kind) {
            super(box, slot, x, y);
            this.kind = kind;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return kind.accepts(TaczItems.kind(stack));
        }

        @Override
        public int getMaxStackSize() {
            return kind.maxStack();
        }
    }
}
