package com.jamjoy.taczarmoury.mod.block;

import com.jamjoy.taczarmoury.core.ItemKind;
import com.jamjoy.taczarmoury.core.ShelfLayout;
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
 * 0.3.0 Ammo Shelf (James: "shelf for the ammo box model when placed"): a steel shelf unit, open at the front, two
 * shelves of three spots ({@link ShelfLayout}). Right-click with TaCZ ammo or an ammo box: it stands on the spot you
 * clicked (TaCZ's own 3D model). Right-click empty-handed: take it back. Hoppers can fill it (it's a Container).
 */
public class AmmoShelfBlock extends BaseEntityBlock {
    public static final MapCodec<AmmoShelfBlock> CODEC = simpleCodec(AmmoShelfBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** Depth of the unit from its back (px): items stand on 10 px deep shelves. */
    static final int DEPTH = 11;

    private static final VoxelShape SOUTH = shape(Direction.SOUTH), NORTH = shape(Direction.NORTH),
            EAST = shape(Direction.EAST), WEST = shape(Direction.WEST);

    public AmmoShelfBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    /** Back panel, two sides and three shelves, for a unit whose open front faces f. */
    private static VoxelShape shape(Direction f) {
        VoxelShape s = Shapes.empty();
        // built facing south (back at z 0); turned for the other facings
        double[][] boxes = {
                {0, 0, 0, 16, 16, 1},           // back
                {0, 0, 0, 1, 16, DEPTH},        // left side
                {15, 0, 0, 16, 16, DEPTH},      // right side
                {0, 0, 0, 16, 1, DEPTH},        // bottom shelf
                {0, 7.5, 0, 16, 8.5, DEPTH},    // middle shelf
                {0, 15, 0, 16, 16, DEPTH},      // top
        };
        for (double[] b : boxes) {
            double x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
            double[] r = switch (f) {
                case NORTH -> new double[]{16 - x1, 16 - z1, 16 - x0, 16 - z0};
                case EAST -> new double[]{z0, 16 - x1, z1, 16 - x0};
                case WEST -> new double[]{16 - z1, x0, 16 - z0, x1};
                default -> new double[]{x0, z0, x1, z1};
            };
            s = Shapes.or(s, Block.box(r[0], b[1], r[1], r[2], b[4], r[3]));
        }
        return s.optimize();
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    /** Clicked on a wall: its open front faces out of the wall. Anywhere else: faces you. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction f = ctx.getClickedFace();
        if (f.getAxis().isVertical()) f = ctx.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, f);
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
        return new AmmoShelfBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level.getBlockEntity(pos) instanceof AmmoShelfBlockEntity be)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!Permissions.mayUse(player, level, pos)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;   // Stage 2 (P11)
        ItemKind kind = TaczItems.kind(stack);
        if (!ShelfLayout.accepts(kind)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        double[] uv = WallDisplayBlock.uv(state, pos, hit.getLocation());
        int slot = ShelfLayout.slotToPut(uv[0], uv[1], kind, be.occupied());
        if (slot < 0) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack put = player.hasInfiniteMaterials() ? stack.copy() : stack.split(stack.getCount());
            be.setItem(slot, put);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0f, 1.1f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AmmoShelfBlockEntity be)) return InteractionResult.PASS;
        if (!Permissions.mayUse(player, level, pos)) return InteractionResult.PASS;   // Stage 2 (P11): look, don't touch
        double[] uv = WallDisplayBlock.uv(state, pos, hit.getLocation());
        int slot = ShelfLayout.slotToTake(uv[0], uv[1], be.occupied());
        if (slot < 0) return InteractionResult.PASS;
        if (!level.isClientSide) {
            ItemStack out = be.removeItemNoUpdate(slot);
            if (!player.getInventory().add(out)) player.drop(out, false);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0f, 1.1f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof AmmoShelfBlockEntity be) {
            Containers.dropContents(level, pos, be);
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
