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
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

import java.util.Map;

/** Wall-mounted decor with a custom hitbox and several looks. Right-click to change the look. */
public class WallDecor extends Block {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final IntProperty STYLE = IntProperty.of("style", 0, 3);
    public static final MapCodec<WallDecor> CODEC =
            createCodec(settings -> new WallDecor(settings, 0, 0, 15, 16, 16, 16, 1));

    private final Map<Direction, VoxelShape> shapes;
    private final int styles;

    public WallDecor(Settings settings, double x1, double y1, double z1,
                     double x2, double y2, double z2, int styles) {
        super(settings);
        this.styles = styles;
        this.shapes = DecorBlock.rotatedShapes(x1, y1, z1, x2, y2, z2);
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH).with(STYLE, 0));
    }

    @Override
    protected MapCodec<WallDecor> getCodec() {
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

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        if (!world.isClient) {
            world.setBlockState(pos, state.with(STYLE, (state.get(STYLE) + 1) % styles), Block.NOTIFY_ALL);
            world.playSound(null, pos, SoundEvents.BLOCK_COMPARATOR_CLICK, SoundCategory.BLOCKS, 0.5f, 1.6f);
        }
        return ActionResult.success(world.isClient);
    }
}
