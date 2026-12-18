package com.kawaiidecor;

import com.kawaiidecor.block.CuteDecorBlock;
import com.kawaiidecor.block.FigureBlock;
import com.kawaiidecor.block.FurinBlock;
import com.kawaiidecor.block.KawaiiStairsBlock;
import com.kawaiidecor.block.SakuraLeavesBlock;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.SlabBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public final class ModBlocks {
	private ModBlocks() {}

	private static AbstractBlock.Settings soft(MapColor color) {
		return AbstractBlock.Settings.create().mapColor(color).strength(0.4f)
				.sounds(BlockSoundGroup.WOOL).nonOpaque();
	}

	private static AbstractBlock.Settings woody(MapColor color) {
		return AbstractBlock.Settings.create().mapColor(color).strength(0.6f)
				.sounds(BlockSoundGroup.WOOD).nonOpaque();
	}

	// Collision/outline boxes are {x1,y1,z1,x2,y2,z2} in pixels, authored facing NORTH.
	// They must match the element boxes in tools/generate_assets.py.

	public static final Block SAKURA_PLUSH = register("sakura_plush", new CuteDecorBlock(
			soft(MapColor.PINK), new double[] {4, 0, 4, 12, 15, 13},
			SoundEvents.ENTITY_RABBIT_AMBIENT, ParticleTypes.HEART));

	public static final Block MANEKI_NEKO = register("maneki_neko", new CuteDecorBlock(
			soft(MapColor.WHITE), new double[] {3, 0, 2, 15, 15, 11},
			SoundEvents.ENTITY_CAT_AMBIENT, ParticleTypes.HAPPY_VILLAGER));

	public static final Block DARUMA_DOLL = register("daruma_doll", new CuteDecorBlock(
			woody(MapColor.RED), new double[] {3, 0, 2, 13, 11, 13},
			SoundEvents.BLOCK_BAMBOO_WOOD_HIT, ParticleTypes.CRIT));

	public static final Block KOKESHI_DOLL = register("kokeshi_doll", new CuteDecorBlock(
			woody(MapColor.PINK), new double[] {4, 0, 4, 12, 16, 12},
			SoundEvents.ENTITY_VILLAGER_YES, ParticleTypes.NOTE));

	public static final Block KOI_PLUSH = register("koi_plush", new CuteDecorBlock(
			soft(MapColor.ORANGE), new double[] {3, 0, 2, 13, 6, 16},
			SoundEvents.ENTITY_COD_FLOP, ParticleTypes.SPLASH));

	public static final Block PAPER_LANTERN = register("paper_lantern", new CuteDecorBlock(
			woody(MapColor.PINK).luminance(state -> 14), new double[] {3, 0, 3, 13, 15, 13},
			null, null));

	public static final Block FURIN_WIND_CHIME = register("furin_wind_chime", new FurinBlock(
			AbstractBlock.Settings.create().mapColor(MapColor.LIGHT_BLUE).strength(0.3f)
					.sounds(BlockSoundGroup.GLASS).nonOpaque()));

	public static final Block ZABUTON_CUSHION = register("zabuton_cushion", new CuteDecorBlock(
			soft(MapColor.PINK), new double[] {2, 0, 2, 14, 3.5, 14},
			SoundEvents.BLOCK_WOOL_PLACE, null));

	public static final Block TATAMI_MAT = register("tatami_mat", new CuteDecorBlock(
			AbstractBlock.Settings.create().mapColor(MapColor.PALE_YELLOW).strength(0.3f)
					.sounds(BlockSoundGroup.MOSS_CARPET).nonOpaque(),
			new double[] {0, 0, 0, 16, 2, 16}, null, null));

	public static final Block SHOJI_PANEL = register("shoji_panel", new CuteDecorBlock(
			woody(MapColor.WHITE), new double[] {0, 0, 7, 16, 16, 9}, null, null));

	public static final Block SAKURA_PLANKS = register("sakura_planks",
			new Block(AbstractBlock.Settings.copy(Blocks.CHERRY_PLANKS)));
	public static final Block SAKURA_STAIRS = register("sakura_stairs",
			new KawaiiStairsBlock(SAKURA_PLANKS.getDefaultState(), AbstractBlock.Settings.copy(Blocks.CHERRY_PLANKS)));
	public static final Block SAKURA_SLAB = register("sakura_slab",
			new SlabBlock(AbstractBlock.Settings.copy(Blocks.CHERRY_PLANKS)));
	public static final Block SAKURA_LEAVES = register("sakura_leaves",
			new SakuraLeavesBlock(AbstractBlock.Settings.copy(Blocks.CHERRY_LEAVES)));

	// ---- Figures: 4px wide, up to 4 per block, standing side by side.
	private static Block figure(String name, MapColor color, double height, double maxZ, SoundEvent sound, ParticleEffect particle) {
		return register(name, new FigureBlock(soft(color), height, maxZ, sound, particle));
	}

	public static final Block HATSUNE_MIKU = figure("hatsune_miku", MapColor.CYAN, 10, 12,
			SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, ParticleTypes.NOTE);
	public static final Block KASANE_TETO = figure("kasane_teto", MapColor.RED, 10, 12,
			SoundEvents.ENTITY_FOX_AMBIENT, ParticleTypes.HEART);
	public static final Block CHIIKAWA = figure("chiikawa", MapColor.WHITE, 8.5, 10.5,
			SoundEvents.ENTITY_RABBIT_AMBIENT, ParticleTypes.HEART);
	public static final Block TOTORO = figure("totoro", MapColor.GRAY, 10.5, 10.8,
			SoundEvents.ENTITY_CAT_PURR, ParticleTypes.HAPPY_VILLAGER);
	public static final Block ANYA_FORGER = figure("anya_forger", MapColor.PINK, 11, 10.5,
			SoundEvents.ENTITY_VILLAGER_CELEBRATE, ParticleTypes.HAPPY_VILLAGER);
	public static final Block NARUTO_UZUMAKI = figure("naruto_uzumaki", MapColor.ORANGE, 11, 10.5,
			SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, ParticleTypes.CRIT);
	public static final Block MONKEY_D_LUFFY = figure("monkey_d_luffy", MapColor.RED, 10.5, 10.75,
			SoundEvents.ENTITY_VILLAGER_YES, ParticleTypes.CRIT);
	public static final Block SAILOR_MOON = figure("sailor_moon", MapColor.YELLOW, 10.75, 12,
			SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, ParticleTypes.HEART);

	private static <T extends Block> T register(String name, T block) {
		Registry.register(Registries.BLOCK, KawaiiDecor.id(name), block);
		BlockItem item = new BlockItem(block, new Item.Settings());
		Registry.register(Registries.ITEM, KawaiiDecor.id(name), item);
		KawaiiDecor.TAB_ENTRIES.add(item);
		return block;
	}

	/** Touching this method forces the static fields above to register. */
	public static void init() {}
}
