package com.example.bussoladensa;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class ModItems {
	private static final ResourceKey<Item> DENSE_COMPASS_KEY = ResourceKey.create(
			Registries.ITEM, Identifier.fromNamespaceAndPath(BussolaDensaMod.MOD_ID, "dense_compass"));

	public static final Item DENSE_COMPASS = Registry.register(
			BuiltInRegistries.ITEM,
			DENSE_COMPASS_KEY,
			new DenseCompassItem(new Item.Properties().setId(DENSE_COMPASS_KEY).stacksTo(1)));

	public static void initialize() {
	}

	private ModItems() {
	}
}
