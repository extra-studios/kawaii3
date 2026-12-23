package com.kawaiidecor;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

import java.util.Map;

/**
 * Holds up to three tiny figures standing side by side in one block.
 * Each slot stores a figure number (0 = empty, 1..12 = which figure).
 */
public class FigureBlock extends Block {
    public static final int FIGURES = 13;   // 13 = blank spacer
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final IntProperty[] SLOTS = {
            IntProperty.of("slot0", 0, FIGURES),
            IntProperty.of("slot1", 0, FIGURES),
            IntProperty.of("slot2", 0, FIGURES)};
    public static final MapCodec<FigureBlock> CODEC = createCodec(FigureBlock::new);

    /** Filled in by KawaiiDecor when everything is registered. Index 1..12 = figures, 13 = blank spacer. */
    public static Block FIGURE_BLOCK;
    public static final Item[] ITEMS = new Item[FIGURES + 1];

    private static final Map<Direction, VoxelShape> SHAPES = DecorBlock.rotatedShapes(0, 0, 5, 16, 13, 11);

    public FigureBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.NORTH)
                .with(SLOTS[0], 0).with(SLOTS[1], 0).with(SLOTS[2], 0));
    }

    @Override
    protected MapCodec<FigureBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, SLOTS[0], SLOTS[1], SLOTS[2]);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPES.get(state.get(FACING));
    }

    @Override
    public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        BlockPos below = pos.down();
        return world.getBlockState(below).isSideSolidFullSquare(world, below, Direction.UP);
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canPlaceAt(world, pos)) {
            return Blocks.AIR.getDefaultState();
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    public ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state) {
        int last = lastFilled(state);
        return last < 0 ? ItemStack.EMPTY : new ItemStack(ITEMS[state.get(SLOTS[last])]);
    }

    /** Sneak + empty hand: take back the figure that was added last. */
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !player.isSneaking() || !player.getMainHandStack().isEmpty()) {
            return ActionResult.PASS;
        }
        int last = lastFilled(state);
        if (last < 0) {
            return ActionResult.PASS;
        }
        if (!world.isClient) {
            ItemStack stack = new ItemStack(ITEMS[state.get(SLOTS[last])]);
            if (last == 0) {
                world.removeBlock(pos, false);
            } else {
                world.setBlockState(pos, state.with(SLOTS[last], 0), Block.NOTIFY_ALL);
            }
            if (!player.getInventory().insertStack(stack)) {
                player.dropItem(stack, false);
            }
            world.playSound(null, pos, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 0.6f, 1.3f);
        }
        return ActionResult.success(world.isClient);
    }

    private static int lastFilled(BlockState state) {
        for (int i = SLOTS.length - 1; i >= 0; i--) {
            if (state.get(SLOTS[i]) != 0) return i;
        }
        return -1;
    }

    private static int firstFree(BlockState state) {
        for (int i = 0; i < SLOTS.length; i++) {
            if (state.get(SLOTS[i]) == 0) return i;
        }
        return -1;
    }

    // ------------------------------------------------------------------
    /** A figure you can place on the ground, or add to an existing figure block (up to 3, left to right). */
    public static class FigureItem extends Item {
        private final int index;

        public FigureItem(Settings settings, int index) {
            super(settings);
            this.index = index;
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext context) {
            World world = context.getWorld();
            BlockPos clicked = context.getBlockPos();
            BlockState clickedState = world.getBlockState(clicked);

            BlockPos target = clickedState.getBlock() instanceof FigureBlock
                    ? clicked : clicked.offset(context.getSide());
            BlockState current = world.getBlockState(target);

            BlockState result;
            if (current.getBlock() instanceof FigureBlock) {
                int free = firstFree(current);
                if (free < 0) {
                    return ActionResult.FAIL;
                }
                result = current.with(SLOTS[free], index);
            } else {
                if (!current.isReplaceable()) {
                    return ActionResult.FAIL;
                }
                result = FIGURE_BLOCK.getDefaultState()
                        .with(FACING, context.getHorizontalPlayerFacing().getOpposite())
                        .with(SLOTS[0], index);
                if (!result.canPlaceAt(world, target)) {
                    return ActionResult.FAIL;
                }
            }

            if (!world.isClient) {
                world.setBlockState(target, result, Block.NOTIFY_ALL);
                world.playSound(null, target, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 0.6f, 1.5f);
                PlayerEntity player = context.getPlayer();
                if (player == null || !player.getAbilities().creativeMode) {
                    context.getStack().decrement(1);
                }
            }
            return ActionResult.success(world.isClient);
        }
    }
}
