package com.kawaiidecor;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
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
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.World;

import java.util.EnumMap;
import java.util.Map;

/** A small horizontally-rotatable decoration block with a custom hitbox. */
public class DecorBlock extends Block {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final MapCodec<DecorBlock> CODEC =
            createCodec(settings -> new DecorBlock(settings, 0, 0, 0, 16, 16, 16));

    private final Map<Direction, VoxelShape> shapes;

    /** Builds one hitbox per facing from a box authored for a north-facing block (pixel units). */
    public static Map<Direction, VoxelShape> rotatedShapes(double x1, double y1, double z1,
                                                           double x2, double y2, double z2) {
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        double[] box = {x1, y1, z1, x2, y2, z2};
        Direction[] order = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        for (Direction dir : order) {
            map.put(dir, Block.createCuboidShape(box[0], box[1], box[2], box[3], box[4], box[5]));
            box = new double[]{16 - box[5], box[1], box[0], 16 - box[2], box[4], box[3]};
        }
        return map;
    }

    public DecorBlock(Settings settings, double x1, double y1, double z1, double x2, double y2, double z2) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH));
        this.shapes = rotatedShapes(x1, y1, z1, x2, y2, z2);
    }

    @Override
    protected MapCodec<? extends DecorBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return shapes.get(state.get(FACING));
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    // ------------------------------------------------------------------
    /** Decor with several looks (e.g. PC case colours). Right-click to cycle through them. */
    public static class Styled extends DecorBlock {
        public static final IntProperty STYLE = IntProperty.of("style", 0, 3);
        public static final MapCodec<Styled> CODEC =
                createCodec(settings -> new Styled(settings, 0, 0, 0, 16, 16, 16, 1));

        private final int styles;

        public Styled(Settings settings, double x1, double y1, double z1,
                      double x2, double y2, double z2, int styles) {
            super(settings, x1, y1, z1, x2, y2, z2);
            this.styles = styles;
            setDefaultState(getDefaultState().with(STYLE, 0));
        }

        @Override
        protected MapCodec<Styled> getCodec() {
            return CODEC;
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            super.appendProperties(builder);
            builder.add(STYLE);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                  Hand hand, BlockHitResult hit) {
            if (!world.isClient) {
                world.setBlockState(pos, state.with(STYLE, (state.get(STYLE) + 1) % styles), Block.NOTIFY_ALL);
                world.playSound(null, pos, SoundEvents.BLOCK_COMPARATOR_CLICK, SoundCategory.BLOCKS, 0.5f, 1.4f);
            }
            return ActionResult.success(world.isClient);
        }
    }

    // ------------------------------------------------------------------
    /** Wall-mounted poster you can walk through. Right-click to change the design. */
    public static class Poster extends Block {
        public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
        public static final IntProperty STYLE = IntProperty.of("style", 0, 3);
        public static final MapCodec<Poster> CODEC = createCodec(Poster::new);

        // 12 x 14 px plate on the wall behind it (authored for a north-facing poster)
        private static final Map<Direction, VoxelShape> SHAPES = rotatedShapes(2, 1, 15, 14, 15, 16);

        public Poster(Settings settings) {
            super(settings);
            setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH).with(STYLE, 0));
        }

        @Override
        protected MapCodec<Poster> getCodec() {
            return CODEC;
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING, STYLE);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            for (Direction dir : ctx.getPlacementDirections()) {
                if (dir.getAxis().isHorizontal()) {
                    BlockState candidate = getDefaultState().with(FACING, dir.getOpposite());
                    if (candidate.canPlaceAt(ctx.getWorld(), ctx.getBlockPos())) {
                        return candidate;
                    }
                }
            }
            return null;
        }

        @Override
        public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
            Direction facing = state.get(FACING);
            BlockPos behind = pos.offset(facing.getOpposite());
            return world.getBlockState(behind).isSideSolidFullSquare(world, behind, facing);
        }

        @Override
        public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                    WorldAccess world, BlockPos pos, BlockPos neighborPos) {
            if (direction == state.get(FACING).getOpposite() && !state.canPlaceAt(world, pos)) {
                return Blocks.AIR.getDefaultState();
            }
            return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
        }

        @Override
        public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return SHAPES.get(state.get(FACING));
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
        public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                  Hand hand, BlockHitResult hit) {
            if (!world.isClient) {
                world.setBlockState(pos, state.cycle(STYLE), Block.NOTIFY_ALL);
                world.playSound(null, pos, SoundEvents.BLOCK_COMPARATOR_CLICK, SoundCategory.BLOCKS, 0.5f, 1.6f);
            }
            return ActionResult.success(world.isClient);
        }
    }
}
