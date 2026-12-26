package com.example.bussoladensa.client;

import com.example.bussoladensa.BussolaDensaMod;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLScancode;

public class BussolaDensaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(BussolaDensaMod.MOD_ID, "compass_hud"),
				CompassHud::render);

		// Tecla K (pode ser trocada em Opções > Controles).
		KeyMapping openConfig = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.bussola_densa.config",
				InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_K, KeyMapping.Category.MISC));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openConfig.consumeClick()) {
				if (client.gui.screen() == null) {
					client.gui.setScreen(new ConfigScreen(null));
				}
			}
		});

		// Botão no canto do menu de pausa (Esc).
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof PauseScreen) {
				Screens.getWidgets(screen).add(Button.builder(Component.translatable("config.bussola_densa.title"),
						button -> client.gui.setScreen(new ConfigScreen(screen)))
						.bounds(8, 8, 110, 20).build());
			}
		});
	}
}
