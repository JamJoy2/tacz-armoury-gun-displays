package com.jamjoy.taczarmoury.mod.block;

import com.jamjoy.taczarmoury.core.ItemKind;
import com.jamjoy.taczarmoury.core.RackLayout;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.4.0 Gun Rack (James: "add in gun stand"): a black steel floor rack (after James's reference photo: slotted base, toothed comb at the top, barrels poking out above it), four long guns standing barrel up side by side
 * ({@link RackLayout}), drawn with TaCZ's own models. Crouch + right-click with a gun to stand it in the slot you
 * clicked (TaCZ takes a plain right-click for aiming, so it comes as a packet, like the Wall Display). Right-click
 * empty-handed: take the gun you clicked. Sneak + right-click empty-handed: the slot menu. Racks in a row read as one.
 * You walk into the frame only; clicks land anywhere over the guns.
 */
public class GunRackBlock extends BaseEntityBlock {
    public static final MapCodec<GunRackBlock> CODEC = simpleCodec(GunRackBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    /** The frame, built facing south (front = +z): base tray, two end posts, the bar the barrels lean on. */
    static final double[][] FRAME = {
            {0, 0, 2, 16, 1.5, 14},     // base tray
            {0, 0, 2, 1.5, 15, 14},     // left side panel
            {14.5, 0, 2, 16, 15, 14},   // right side panel
            {1.5, 13, 9.5, 14.5, 14.5, 11}, // comb back bar
    };
    private static final VoxelShape[] COLLIDE = new VoxelShape[4], OUTLINE = new VoxelShape[4];

    static {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            VoxelShape s = Shapes.empty();
            for (double[] b : FRAME) s = Shapes.or(s, turned(d, b));
            COLLIDE[d.get2DDataValue()] = s.optimize();
            OUTLINE[d.get2DDataValue()] = turned(d, new double[]{0, 0, 2, 16, 16, 14});
        }
    }

    public GunRackBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    /** A box given facing south, turned to face f (same turn as the blockstate's y rotation). */
    private static VoxelShape turned(Direction f, double[] b) {
        double x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
        double[] r = switch (f) {
            case NORTH -> new double[]{16 - x1, 16 - z1, 16 - x0, 16 - z0};
            case EAST -> new double[]{z0, 16 - x1, z1, 16 - x0};
            case WEST -> new double[]{16 - z1, x0, 16 - z0, x1};
            default -> new double[]{x0, z0, x1, z1};
        };
        return Block.box(r[0], b[1], r[1], r[2], b[4], r[3]);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    /** Its front faces you (it stands on the floor; a wall click also just faces you). */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return OUTLINE[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return COLLIDE[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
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
        return new GunRackBlockEntity(pos, state);
    }

    /**
     * Server: stand the gun the player holds in this hand in the rack, in the slot at u (or the nearest free one).
     * Used by the crouch + right-click packet and by a normal click if one ever gets through. True if it went on.
     */
    public static boolean insert(Level level, BlockPos pos, GunRackBlockEntity be, Player player, InteractionHand hand, double u) {
        ItemStack stack = player.getItemInHand(hand);
        int slot = RackLayout.slotToPut(u, TaczItems.kind(stack), be.occupied());
        if (slot < 0) return false;
        ItemStack put = player.hasInfiniteMaterials() ? stack.copyWithCount(1) : stack.split(1);
        be.setItem(slot, put);
        level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 0.8f, 1.2f);
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;   // -> useWithoutItem
        if (!(level.getBlockEntity(pos) instanceof GunRackBlockEntity be)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!Permissions.mayUse(player, level, pos)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;   // Stage 2 (P11)
        ItemKind kind = TaczItems.kind(stack);
        if (!RackLayout.accepts(kind)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        double u = WallDisplayBlock.uv(state, pos, hit.getLocation())[0];
        if (RackLayout.slotToPut(u, kind, be.occupied()) < 0) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) insert(level, pos, be, player, hand, u);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GunRackBlockEntity be)) return InteractionResult.PASS;
        if (!Permissions.mayUse(player, level, pos)) return InteractionResult.PASS;   // Stage 2 (P11): look, don't touch
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) player.openMenu(be);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        double u = WallDisplayBlock.uv(state, pos, hit.getLocation())[0];
        int slot = RackLayout.slotToTake(u, be.occupied());
        if (slot < 0) return InteractionResult.PASS;
        if (!level.isClientSide) {
            ItemStack out = be.removeItemNoUpdate(slot);
            if (!player.getInventory().add(out)) player.drop(out, false);
            level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 0.8f, 1.0f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof GunRackBlockEntity be) {
            Containers.dropContents(level, pos, be);
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
