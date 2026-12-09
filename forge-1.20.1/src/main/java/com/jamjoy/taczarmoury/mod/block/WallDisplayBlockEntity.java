package com.jamjoy.taczarmoury.mod.block;

import com.jamjoy.taczarmoury.core.ItemKind;
import com.jamjoy.taczarmoury.core.WallLayout;
import com.jamjoy.taczarmoury.mod.Reg;
import com.jamjoy.taczarmoury.mod.TaczItems;
import com.jamjoy.taczarmoury.mod.menu.DisplayMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Arrays;

/**
 * A Wall Display's four items. A Container (the slot menu works on it; hoppers only get in what a slot takes), saved
 * with the block and sent to clients whenever it changes so the renderer always has the current items.
 * The kind of each item is worked out once when it changes ({@link #kind}), not every frame.
 */
public class WallDisplayBlockEntity extends BlockEntity implements Container, MenuProvider {
    private final NonNullList<ItemStack> items = NonNullList.withSize(WallLayout.SIZE, ItemStack.EMPTY);
    private final ItemKind[] kinds = new ItemKind[WallLayout.SIZE];
    /** 0.4.0: TaCZ attachment type per slot (null if not an attachment), for the renderer's size. */
    private final String[] attachTypes = new String[WallLayout.SIZE];

    public WallDisplayBlockEntity(BlockPos pos, BlockState state) {
        super(Reg.WALL_DISPLAY_BE.get(), pos, state);
        Arrays.fill(kinds, ItemKind.OTHER);
    }

    /** The kind of the item in a slot (OTHER if empty). */
    public ItemKind kind(int slot) {
        return kinds[slot];
    }

    /** TaCZ's attachment type of the item in a slot ("scope", "muzzle", ...), or null. */
    public String attachmentType(int slot) {
        return attachTypes[slot];
    }

    private void refreshKinds() {
        for (int i = 0; i < kinds.length; i++) {
            ItemStack s = items.get(i);
            kinds[i] = TaczItems.kind(s);
            attachTypes[i] = kinds[i] == ItemKind.ATTACHMENT ? TaczItems.attachmentType(s) : null;
        }
    }

    public boolean[] occupied() {
        boolean[] o = new boolean[WallLayout.SIZE];
        for (int i = 0; i < o.length; i++) o[i] = !items.get(i).isEmpty();
        return o;
    }

    private void changed() {
        refreshKinds();
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    // ---- saving and syncing ----

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();   // a slot emptied since the last save isn't in the list
        ContainerHelper.loadAllItems(tag, items);
        refreshKinds();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items, true);   // always the list, so an emptied display syncs
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // ---- Container ----

    @Override
    public int getContainerSize() {
        return WallLayout.SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) if (!s.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack r = ContainerHelper.removeItem(items, slot, amount);
        if (!r.isEmpty()) changed();
        return r;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack r = ContainerHelper.takeItem(items, slot);
        changed();
        return r;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > WallLayout.SLOTS[slot].maxStack()) stack.setCount(WallLayout.SLOTS[slot].maxStack());
        changed();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return WallLayout.SLOTS[slot].accepts(TaczItems.kind(stack));
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        changed();
    }

    // ---- menu ----

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return DisplayMenu.wall(id, inv, this);
    }

    /** Guns stick out past the block (and stand tall on a rack): a bigger box so they don't vanish at the screen edge. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(1.0);
    }
}
