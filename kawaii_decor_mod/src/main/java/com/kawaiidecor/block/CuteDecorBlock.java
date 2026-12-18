package com.kawaiidecor.block;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.state.StateManager;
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

/**
 * A rotatable decorative block with a custom hitbox and an optional
 * "boop" interaction (sound + particles) when right-clicked.
 */
public class CuteDecorBlock extends HorizontalFacingBlock {
	public static final MapCodec<CuteDecorBlock> CUTE_CODEC = createCodec(settings ->
			new CuteDecorBlock(settings, new double[] {0, 0, 0, 16, 16, 16}, null, null));

	private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
	@Nullable private final SoundEvent boopSound;
	@Nullable private final ParticleEffect boopParticle;

	public CuteDecorBlock(Settings settings, double[] box, @Nullable SoundEvent sound, @Nullable ParticleEffect particle) {
		super(settings);
		this.boopSound = sound;
		this.boopParticle = particle;
		for (Direction dir : Direction.Type.HORIZONTAL) {
			shapes.put(dir, rotated(box, dir));
		}
		setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH));
	}

	/** Rotates a north-facing pixel box clockwise (seen from above) to match a blockstate y-rotation. */
	protected static VoxelShape rotated(double[] b, Direction dir) {
		double x1 = b[0], y1 = b[1], z1 = b[2], x2 = b[3], y2 = b[4], z2 = b[5];
		int steps = switch (dir) {
			case EAST -> 1;
			case SOUTH -> 2;
			case WEST -> 3;
			default -> 0;
		};
		for (int i = 0; i < steps; i++) {
			double nx1 = 16 - z2, nx2 = 16 - z1, nz1 = x1, nz2 = x2;
			x1 = nx1; x2 = nx2; z1 = nz1; z2 = nz2;
		}
		return Block.createCuboidShape(x1, y1, z1, x2, y2, z2);
	}

	@Override
	protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return CUTE_CODEC;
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
	public BlockState rotate(BlockState state, BlockRotation rotation) {
		return state.with(FACING, rotation.rotate(state.get(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, BlockMirror mirror) {
		return state.rotate(mirror.getRotation(state.get(FACING)));
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return shapes.get(state.get(FACING));
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (boopSound == null) {
			return ActionResult.PASS;
		}
		if (!world.isClient) {
			float pitch = 0.9f + world.random.nextFloat() * 0.7f;
			world.playSound(null, pos, boopSound, SoundCategory.BLOCKS, 0.8f, pitch);
			if (boopParticle != null && world instanceof ServerWorld serverWorld) {
				serverWorld.spawnParticles(boopParticle, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
						4, 0.25, 0.2, 0.25, 0.02);
			}
		}
		return ActionResult.success(world.isClient);
	}
}
