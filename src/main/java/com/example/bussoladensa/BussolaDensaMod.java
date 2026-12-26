package com.example.bussoladensa;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTabs;

/** Classe principal: registra o componente de dados e o item. */
public class BussolaDensaMod implements ModInitializer {
	public static final String MOD_ID = "bussola_densa";

	@Override
	public void onInitialize() {
		// O componente precisa existir antes do item que o utiliza.
		ConfigFile.load();
		ModComponents.initialize();
		ModItems.initialize();

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(output -> output.accept(ModItems.DENSE_COMPASS));
	}
}
