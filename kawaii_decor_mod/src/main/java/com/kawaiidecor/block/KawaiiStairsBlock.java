package com.kawaiidecor.block;

import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;

/** Thin wrapper so we never depend on StairsBlock's constructor visibility. */
public class KawaiiStairsBlock extends StairsBlock {
	public KawaiiStairsBlock(BlockState baseState, Settings settings) {
		super(baseState, settings);
	}
}
