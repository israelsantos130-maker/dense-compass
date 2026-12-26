package com.example.bussoladensa;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Lê e grava as configurações em config/bussola_densa.json. */
public final class ConfigFile {
	private static final Logger LOGGER = LoggerFactory.getLogger(BussolaDensaMod.MOD_ID);
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("bussola_densa.json");

	public static void load() {
		if (!Files.exists(PATH)) {
			return;
		}
		try {
			JsonObject json = JsonParser.parseString(Files.readString(PATH)).getAsJsonObject();
			// Os limites protegem contra valores absurdos escritos à mão.
			if (json.has("scanSize")) Config.SCAN_SIZE = Math.clamp(json.get("scanSize").getAsInt(), 4, 32);
			if (json.has("cooldownTicks")) Config.COOLDOWN_TICKS = Math.clamp(json.get("cooldownTicks").getAsInt(), 0, 200);
			if (json.has("arrowColor")) Config.ARROW_COLOR = json.get("arrowColor").getAsInt() & 0xFFFFFF;
			if (json.has("arrowSize")) Config.ARROW_SIZE = Math.clamp(json.get("arrowSize").getAsDouble(), 0.5, 2.0);
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("Não foi possível ler {}; usando os valores padrão", PATH, e);
		}
	}

	public static void save() {
		JsonObject json = new JsonObject();
		json.addProperty("scanSize", Config.SCAN_SIZE);
		json.addProperty("cooldownTicks", Config.COOLDOWN_TICKS);
		json.addProperty("arrowColor", Config.ARROW_COLOR);
		json.addProperty("arrowSize", Config.ARROW_SIZE);
		try {
			Files.writeString(PATH, new GsonBuilder().setPrettyPrinting().create().toJson(json));
		} catch (IOException e) {
			LOGGER.warn("Não foi possível salvar {}", PATH, e);
		}
	}

	private ConfigFile() {
	}
}
