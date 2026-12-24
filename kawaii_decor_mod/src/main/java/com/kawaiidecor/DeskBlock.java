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
import net.minecraft.state.property.BooleanProperty;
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
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

import java.util.Map;

/**
 * A desk spot that can hold one monitor (straight or angled left/right) AND one keyboard.
 * monitor: 0 = none, 1 = straight, 2 / 3 = angled one way / the other.
 */
public class DeskBlock extends Block {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final IntProperty MONITOR = IntProperty.of("monitor", 0, 3);
    public static final BooleanProperty KEYBOARD = BooleanProperty.of("keyboard");
    public static final MapCodec<DeskBlock> CODEC = createCodec(DeskBlock::new);

    /** Set by KawaiiDecor during registration. */
    public static Block DESK_BLOCK;
    public static Item MONITOR_ITEM, ANGLED_ITEM, KEYBOARD_ITEM;

    private static final Map<Direction, VoxelShape> STRAIGHT = DecorBlock.rotatedShapes(1, 0, 8, 15, 14, 12.5);
    private static final Map<Direction, VoxelShape> ANGLED = DecorBlock.rotatedShapes(1, 0, 7, 15, 14, 14);
    private static final Map<Direction, VoxelShape> KEYS = DecorBlock.rotatedShapes(3, 0, 2.5, 13, 1.6, 7);

    public DeskBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.NORTH).with(MONITOR, 0).with(KEYBOARD, false));
    }

    @Override
    protected MapCodec<DeskBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, MONITOR, KEYBOARD);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        Direction f = state.get(FACING);
        int m = state.get(MONITOR);
        VoxelShape shape = m == 1 ? STRAIGHT.get(f) : (m >= 2 ? ANGLED.get(f) : VoxelShapes.empty());
        if (state.get(KEYBOARD)) {
            shape = VoxelShapes.union(shape, KEYS.get(f));
        }
        return shape;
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

    private static Item monitorItem(int monitor) {
        return monitor == 1 ? MONITOR_ITEM : ANGLED_ITEM;
    }

    @Override
    public ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state) {
        int m = state.get(MONITOR);
        return m != 0 ? new ItemStack(monitorItem(m)) : new ItemStack(KEYBOARD_ITEM);
    }

    private static void give(PlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) {
            player.dropItem(stack, false);
        }
    }

    /**
     * Empty hand + sneak: take the keyboard back first, then the monitor.
     * Empty hand: flip an angled monitor to turn the other way.
     */
    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !player.getMainHandStack().isEmpty()) {
            return ActionResult.PASS;
        }
        int m = state.get(MONITOR);
        boolean kb = state.get(KEYBOARD);

        if (player.isSneaking()) {
            if (!world.isClient) {
                BlockState next;
                if (kb) {
                    give(player, new ItemStack(KEYBOARD_ITEM));
                    next = state.with(KEYBOARD, false);
                } else {
                    give(player, new ItemStack(monitorItem(m)));
                    next = state.with(MONITOR, 0);
                }
                if (next.get(MONITOR) == 0 && !next.get(KEYBOARD)) {
                    world.removeBlock(pos, false);
                } else {
                    world.setBlockState(pos, next, Block.NOTIFY_ALL);
                }
                world.playSound(null, pos, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.BLOCKS, 0.6f, 1.3f);
            }
            return ActionResult.success(world.isClient);
        }

        if (m >= 2) {
            if (!world.isClient) {
                world.setBlockState(pos, state.with(MONITOR, 5 - m), Block.NOTIFY_ALL);
                world.playSound(null, pos, SoundEvents.BLOCK_COMPARATOR_CLICK, SoundCategory.BLOCKS, 0.5f, 1.5f);
            }
            return ActionResult.success(world.isClient);
        }
        return ActionResult.PASS;
    }

    // ------------------------------------------------------------------
    /** kind: 0 = keyboard, 1 = straight monitor, 2 = angled monitor. */
    public static class DeskItem extends Item {
        private final int kind;

        public DeskItem(Settings settings, int kind) {
            super(settings);
            this.kind = kind;
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext context) {
            World world = context.getWorld();
            BlockPos clicked = context.getBlockPos();
            BlockPos target = world.getBlockState(clicked).getBlock() instanceof DeskBlock
                    ? clicked : clicked.offset(context.getSide());
            BlockState current = world.getBlockState(target);

            BlockState result;
            if (current.getBlock() instanceof DeskBlock) {
                if (kind == 0) {
                    if (current.get(KEYBOARD)) return ActionResult.FAIL;
                    result = current.with(KEYBOARD, true);
                } else {
                    if (current.get(MONITOR) != 0) return ActionResult.FAIL;
                    result = current.with(MONITOR, kind);
                }
            } else {
                if (!current.isReplaceable()) return ActionResult.FAIL;
                BlockState base = DESK_BLOCK.getDefaultState()
                        .with(FACING, context.getHorizontalPlayerFacing().getOpposite());
                result = kind == 0 ? base.with(KEYBOARD, true) : base.with(MONITOR, kind);
                if (!result.canPlaceAt(world, target)) return ActionResult.FAIL;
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
