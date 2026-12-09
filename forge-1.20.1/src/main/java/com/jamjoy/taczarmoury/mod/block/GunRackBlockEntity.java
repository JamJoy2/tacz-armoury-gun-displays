package com.jamjoy.taczarmoury.mod.block;

import com.jamjoy.taczarmoury.core.ItemKind;
import com.jamjoy.taczarmoury.core.RackLayout;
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

/**
 * 0.4.0: a Gun Rack's four guns. A Container (slot menu; hoppers only get long guns in, one per slot), saved with the
 * block and sent to clients when it changes, like the Wall Display.
 */
public class GunRackBlockEntity extends BlockEntity implements Container, MenuProvider {
    private final NonNullList<ItemStack> items = NonNullList.withSize(RackLayout.SIZE, ItemStack.EMPTY);

    public GunRackBlockEntity(BlockPos pos, BlockState state) {
        super(Reg.GUN_RACK_BE.get(), pos, state);
    }

    public boolean[] occupied() {
        boolean[] o = new boolean[RackLayout.SIZE];
        for (int i = 0; i < o.length; i++) o[i] = !items.get(i).isEmpty();
        return o;
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items, true);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public int getContainerSize() {
        return RackLayout.SIZE;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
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
        if (stack.getCount() > 1) stack.setCount(1);
        changed();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return RackLayout.accepts(TaczItems.kind(stack)) && items.get(slot).isEmpty();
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

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return DisplayMenu.rack(id, inv, this);
    }

    /** Kind of the gun in a slot (for poses.json); racks only hold long guns. */
    public ItemKind kind(int slot) {
        return items.get(slot).isEmpty() ? ItemKind.OTHER : ItemKind.LONG_GUN;
    }

    /** Guns stick out past the block (and stand tall on a rack): a bigger box so they don't vanish at the screen edge. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(0.5).expandTowards(0, 1, 0);
    }
}
