package com.kawaiidecor.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/** Pink leaves that shed drifting petals and never decay. */
public class SakuraLeavesBlock extends LeavesBlock {
	public static final MapCodec<SakuraLeavesBlock> SAKURA_CODEC = createCodec(SakuraLeavesBlock::new);

	public SakuraLeavesBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(PERSISTENT, true));
	}

	@Override
	public MapCodec<? extends LeavesBlock> getCodec() {
		return SAKURA_CODEC;
	}

	@Override
	public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
		super.randomDisplayTick(state, world, pos, random);
		if (random.nextInt(8) == 0 && world.getBlockState(pos.down()).isAir()) {
			world.addParticle(ParticleTypes.CHERRY_LEAVES,
					pos.getX() + random.nextDouble(), pos.getY() - 0.05, pos.getZ() + random.nextDouble(),
					0.0, 0.0, 0.0);
		}
	}
}
