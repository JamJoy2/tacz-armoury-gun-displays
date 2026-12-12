package com.jamjoy.taczarmoury.mod.block;

import com.jamjoy.taczarmoury.core.ItemKind;
import com.jamjoy.taczarmoury.core.WallLayout;
import com.jamjoy.taczarmoury.mod.Permissions;
import com.jamjoy.taczarmoury.mod.TaczItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Wall Display: a 2 px pegboard panel that sits against a wall (FACING = the way its front faces). Four slots
 * ({@link WallLayout}): a long gun across the top, a pistol and two small items underneath.
 * Right-click with a TaCZ gun / ammo / attachment: it goes in the slot you clicked (or the first one that takes it).
 * Right-click empty-handed: takes out what you clicked. Sneak + right-click empty-handed: the slot menu.
 */
public class WallDisplayBlock extends BaseEntityBlock {
    public static final MapCodec<WallDisplayBlock> CODEC = simpleCodec(WallDisplayBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** 0.1.2: which pegboard texture (0.3.1: four, from tools/gen_pegboard.py); picked at random when placed. */
    public static final int VARIANTS = 4;   // 0.3.1: four (clean, scuffed, stained, marked)
    public static final IntegerProperty VARIANT = IntegerProperty.create("variant", 0, VARIANTS - 1);

    private static final VoxelShape SOUTH = Block.box(0, 0, 0, 16, 16, 2);
    private static final VoxelShape NORTH = Block.box(0, 0, 14, 16, 16, 16);
    private static final VoxelShape EAST = Block.box(0, 0, 0, 2, 16, 16);
    private static final VoxelShape WEST = Block.box(14, 0, 0, 16, 16, 16);

    public WallDisplayBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(VARIANT, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, VARIANT);
    }

    /** Clicked on a wall: faces out of it. On a floor or ceiling: faces you. A random texture variant. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction f = ctx.getClickedFace();
        if (f.getAxis().isVertical()) f = ctx.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, f).setValue(VARIANT, ctx.getLevel().getRandom().nextInt(VARIANTS));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> SOUTH;
        };
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;   // BaseEntityBlock's default is INVISIBLE
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WallDisplayBlockEntity(pos, state);
    }

    /** Where on the panel a hit is, as you face it: u left to right, v bottom to top (0..1). */
    static double[] uv(BlockState state, BlockPos pos, Vec3 hit) {
        double lx = hit.x - pos.getX(), ly = hit.y - pos.getY(), lz = hit.z - pos.getZ();
        // 0.4.2: a block without FACING falls back to SOUTH instead of crashing
        Direction right = state.getOptionalValue(FACING).orElse(Direction.SOUTH).getCounterClockWise();   // your right hand, facing the panel
        double u = switch (right) {
            case EAST -> lx;
            case WEST -> 1 - lx;
            case SOUTH -> lz;
            default -> 1 - lz;   // NORTH
        };
        return new double[]{u, ly};
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;   // -> useWithoutItem
        if (!(level.getBlockEntity(pos) instanceof WallDisplayBlockEntity be)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!Permissions.mayUse(player, level, pos)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;   // Stage 2 (P11)
        ItemKind kind = TaczItems.kind(stack);
        if (kind == ItemKind.OTHER) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;   // the item does its own thing
        double[] uv = uv(state, pos, hit.getLocation());
        if (WallLayout.slotToPut(uv[0], uv[1], kind, be.occupied()) < 0) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) insert(level, pos, be, player, hand, uv[0], uv[1]);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * Server: put what the player holds in this hand onto the display, in the slot at u, v (or the first free one that
     * takes it). Used by a normal right-click, and by crouch + right-click with a gun, which arrives as a packet
     * (TaCZ uses the right-click for aiming, so a gun never reaches useItemOn). True if something went on.
     */
    public static boolean insert(Level level, BlockPos pos, WallDisplayBlockEntity be, Player player, InteractionHand hand, double u, double v) {
        ItemStack stack = player.getItemInHand(hand);
        ItemKind kind = TaczItems.kind(stack);
        if (kind == ItemKind.OTHER) return false;
        int slot = WallLayout.slotToPut(u, v, kind, be.occupied());
        if (slot < 0) return false;
        int n = Math.min(stack.getCount(), WallLayout.SLOTS[slot].maxStack());
        ItemStack put = player.hasInfiniteMaterials() ? stack.copyWithCount(n) : stack.split(n);
        be.setItem(slot, put);
        level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
        return true;
    }

    /** Where on the panel a hit is (public for the client hook and the packet). */
    public static double[] panelUv(BlockState state, BlockPos pos, Vec3 hit) {
        return uv(state, pos, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WallDisplayBlockEntity be)) return InteractionResult.PASS;
        if (!Permissions.mayUse(player, level, pos)) return InteractionResult.PASS;   // Stage 2 (P11): look, don't touch
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) player.openMenu(be);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        double[] uv = uv(state, pos, hit.getLocation());
        int slot = WallLayout.slotToTake(uv[0], uv[1], be.occupied());
        if (slot < 0) return InteractionResult.PASS;
        if (!level.isClientSide) {
            ItemStack out = be.removeItemNoUpdate(slot);
            if (!player.getInventory().add(out)) player.drop(out, false);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof WallDisplayBlockEntity be) {
            Containers.dropContents(level, pos, be);
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
