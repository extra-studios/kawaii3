package com.kawaiidecor.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.World;

/** A glass wind chime that hangs from the block above and tinkles softly on its own. */
public class FurinBlock extends CuteDecorBlock {
	public static final MapCodec<FurinBlock> FURIN_CODEC = createCodec(FurinBlock::new);

	public FurinBlock(Settings settings) {
		super(settings, new double[] {5, 0, 5, 11, 16, 11}, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, ParticleTypes.NOTE);
	}

	@Override
	protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return FURIN_CODEC;
	}

	@Override
	public boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
		return Block.sideCoversSmallSquare(world, pos.up(), Direction.DOWN);
	}

	@Override
	public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
			WorldAccess world, BlockPos pos, BlockPos neighborPos) {
		if (direction == Direction.UP && !state.canPlaceAt(world, pos)) {
			return Blocks.AIR.getDefaultState();
		}
		return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
	}

	@Override
	public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
		if (random.nextInt(70) == 0) {
			world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
					SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS,
					0.35f, 1.2f + random.nextFloat() * 0.8f, false);
		}
	}
}
