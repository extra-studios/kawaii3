package com.kawaiidecor;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModItems {
	private ModItems() {}

	public static final Item SAKURA_MOCHI = register("sakura_mochi", new Item(new Item.Settings()
			.food(new FoodComponent.Builder().hunger(4).saturationModifier(0.5f).snack()
					.statusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200, 0), 1.0f).build())));

	public static final Item HANAMI_DANGO = register("hanami_dango", new Item(new Item.Settings()
			.maxCount(16)
			.food(new FoodComponent.Builder().hunger(7).saturationModifier(0.6f)
					.statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0), 1.0f).build())));

	private static Item register(String name, Item item) {
		Registry.register(Registries.ITEM, KawaiiDecor.id(name), item);
		KawaiiDecor.TAB_ENTRIES.add(item);
		return item;
	}

	public static void init() {}
}
