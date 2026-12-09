package com.jamjoy.taczarmoury.mod.block;

import com.jamjoy.taczarmoury.core.ItemKind;
import com.jamjoy.taczarmoury.core.ShelfLayout;
import com.jamjoy.taczarmoury.mod.Reg;
import com.jamjoy.taczarmoury.mod.TaczItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

/**
 * 0.3.0: an Ammo Shelf's six spots. A Container (hoppers fill it with ammo only), saved with the block and sent to
 * clients when it changes, like the Wall Display.
 */
public class AmmoShelfBlockEntity extends BlockEntity implements Container {
    private final NonNullList<ItemStack> items = NonNullList.withSize(ShelfLayout.SIZE, ItemStack.EMPTY);
    private final ItemKind[] kinds = new ItemKind[ShelfLayout.SIZE];

    public AmmoShelfBlockEntity(BlockPos pos, BlockState state) {
        super(Reg.AMMO_SHELF_BE.get(), pos, state);
        Arrays.fill(kinds, ItemKind.OTHER);
    }

    public ItemKind kind(int slot) {
        return kinds[slot];
    }

    public boolean[] occupied() {
        boolean[] o = new boolean[ShelfLayout.SIZE];
        for (int i = 0; i < o.length; i++) o[i] = !items.get(i).isEmpty();
        return o;
    }

    private void changed() {
        for (int i = 0; i < kinds.length; i++) kinds[i] = TaczItems.kind(items.get(i));
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
        for (int i = 0; i < kinds.length; i++) kinds[i] = TaczItems.kind(items.get(i));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, true, registries);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public int getContainerSize() {
        return ShelfLayout.SIZE;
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
        stack.limitSize(getMaxStackSize(stack));
        changed();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return ShelfLayout.accepts(TaczItems.kind(stack));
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
}
