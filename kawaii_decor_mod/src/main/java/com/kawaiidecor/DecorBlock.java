package com.kawaiidecor;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import java.util.EnumMap;
import java.util.Map;

/** A small horizontally-rotatable decoration block with a custom hitbox. */
public class DecorBlock extends Block {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final MapCodec<DecorBlock> CODEC =
            createCodec(settings -> new DecorBlock(settings, 0, 0, 0, 16, 16, 16));

    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    public DecorBlock(Settings settings, double x1, double y1, double z1, double x2, double y2, double z2) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH));

        // Box is authored for a north-facing block; rotate it 90 degrees clockwise for each step.
        double[] box = {x1, y1, z1, x2, y2, z2};
        Direction[] order = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        for (Direction dir : order) {
            shapes.put(dir, Block.createCuboidShape(box[0], box[1], box[2], box[3], box[4], box[5]));
            box = new double[]{16 - box[5], box[1], box[0], 16 - box[2], box[4], box[3]};
        }
    }

    @Override
    protected MapCodec<DecorBlock> getCodec() {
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
}
