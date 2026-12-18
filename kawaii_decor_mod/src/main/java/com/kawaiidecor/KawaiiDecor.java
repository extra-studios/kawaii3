package com.kawaiidecor;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemGroup;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class KawaiiDecor implements ModInitializer {
	public static final String MOD_ID = "kawaii_decor";

	/** Everything registered ends up here, in order, for the creative tab. */
	public static final List<ItemConvertible> TAB_ENTRIES = new ArrayList<>();

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModItems.init();

		Registry.register(Registries.ITEM_GROUP, id("decor"), FabricItemGroup.builder()
				.icon(() -> new ItemStack(ModBlocks.SAKURA_PLUSH))
				.displayName(Text.translatable("itemGroup.kawaii_decor.decor"))
				.entries((context, entries) -> TAB_ENTRIES.forEach(item -> entries.add(item)))
				.build());

		FlammableBlockRegistry flammable = FlammableBlockRegistry.getDefaultInstance();
		flammable.add(ModBlocks.SAKURA_PLANKS, 5, 20);
		flammable.add(ModBlocks.SAKURA_STAIRS, 5, 20);
		flammable.add(ModBlocks.SAKURA_SLAB, 5, 20);
		flammable.add(ModBlocks.SAKURA_LEAVES, 30, 60);
		flammable.add(ModBlocks.TATAMI_MAT, 60, 20);
		flammable.add(ModBlocks.SHOJI_PANEL, 30, 60);
		flammable.add(ModBlocks.PAPER_LANTERN, 30, 60);
	}
}
