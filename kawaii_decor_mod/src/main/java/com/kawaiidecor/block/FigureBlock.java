package com.kawaiidecor.block;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.sound.SoundEvent;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.World;

/**
 * A tiny figure (4px wide). Right-click the block with the same figure item
 * (or just place it on the block) to line up to 4 of them side by side.
 */
public class FigureBlock extends CuteDecorBlock {
	public static final IntProperty COUNT = IntProperty.of("count", 1, 4);
	public static final MapCodec<FigureBlock> FIGURE_CODEC = createCodec(s -> new FigureBlock(s, 11, 12, null, null));

	private final List<Map<Direction, VoxelShape>> countShapes = new ArrayList<>();

	public FigureBlock(Settings settings, double height, double maxZ, @Nullable SoundEvent sound, @Nullable ParticleEffect particle) {
		super(settings, new double[] {6, 0, 5.25, 10, height, maxZ}, sound, particle);
		for (int n = 1; n <= 4; n++) {
			Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
			for (Direction dir : Direction.Type.HORIZONTAL) {
				map.put(dir, rotated(new double[] {8 - 2 * n, 0, 5.25, 8 + 2 * n, height, maxZ}, dir));
			}
			countShapes.add(map);
		}
		setDefaultState(getDefaultState().with(COUNT, 1));
	}

	@Override
	protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return FIGURE_CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		super.appendProperties(builder);
		builder.add(COUNT);
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return countShapes.get(state.get(COUNT) - 1).get(state.get(FACING));
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext ctx) {
		BlockState existing = ctx.getWorld().getBlockState(ctx.getBlockPos());
		if (existing.isOf(this)) {
			return existing.with(COUNT, Math.min(4, existing.get(COUNT) + 1));
		}
		return super.getPlacementState(ctx);
	}

	@Override
	public boolean canReplace(BlockState state, ItemPlacementContext context) {
		if (!context.shouldCancelInteraction() && context.getStack().isOf(this.asItem()) && state.get(COUNT) < 4) {
			return true;
		}
		return super.canReplace(state, context);
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		// Holding the same figure? Let the click fall through so it gets placed next to the others.
		if (player.getStackInHand(hand).isOf(this.asItem())) {
			return ActionResult.PASS;
		}
		return super.onUse(state, world, pos, player, hand, hit);
	}

	@Override
	public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
		return Block.sideCoversSmallSquare(world, pos.down(), Direction.UP);
	}

	@Override
	public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
			WorldAccess world, BlockPos pos, BlockPos neighborPos) {
		if (direction == Direction.DOWN && !state.canPlaceAt(world, pos)) {
			return Blocks.AIR.getDefaultState();
		}
		return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
	}
}
