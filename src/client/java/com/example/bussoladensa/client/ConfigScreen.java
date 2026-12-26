package com.example.bussoladensa.client;

import com.example.bussoladensa.Config;
import com.example.bussoladensa.ConfigFile;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Menu de configuração: uma linha por opção, com botões - e +. */
public class ConfigScreen extends Screen {
	private static final int[] COLORS = {0xFFD500, 0xFF4040, 0x40FF60, 0x40E0FF, 0xFF60E0, 0xFFFFFF};
	private static final String[] COLOR_KEYS = {"yellow", "red", "green", "cyan", "pink", "white"};

	private final Screen parent;

	public ConfigScreen(Screen parent) {
		super(Component.translatable("config.bussola_densa.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int left = this.width / 2 - 110;
		int y = this.height / 2 - 70;

		StringWidget title = new StringWidget(this.title, this.font);
		title.setPosition(this.width / 2 - title.getWidth() / 2, y - 20);
		addRenderableWidget(title);

		addRow(left, y, () -> Component.translatable("config.bussola_densa.range",
						Config.SCAN_SIZE, Config.SCAN_SIZE, Config.SCAN_SIZE),
				step -> Config.SCAN_SIZE = Math.clamp(Config.SCAN_SIZE + 2 * step, 4, 32));
		addRow(left, y + 24, () -> Component.translatable("config.bussola_densa.cooldown",
						Config.COOLDOWN_TICKS / 20),
				step -> Config.COOLDOWN_TICKS = Math.clamp(Config.COOLDOWN_TICKS + 20 * step, 0, 200));
		addRow(left, y + 48, () -> Component.translatable("config.bussola_densa.size",
						Math.round(Config.ARROW_SIZE * 100)),
				step -> Config.ARROW_SIZE = Math.clamp(Math.round(Config.ARROW_SIZE * 4 + step) / 4.0, 0.5, 2.0));
		addRow(left, y + 72, () -> Component.translatable("config.bussola_densa.color",
						Component.translatable("config.bussola_densa.color." + COLOR_KEYS[colorIndex()])),
				step -> Config.ARROW_COLOR = COLORS[Math.floorMod(colorIndex() + step, COLORS.length)]);

		addRenderableWidget(Button.builder(Component.translatable("config.bussola_densa.done"), button -> onClose())
				.bounds(this.width / 2 - 60, y + 108, 120, 20).build());
	}

	private interface Label {
		Component get();
	}

	private interface Change {
		void apply(int step);
	}

	private void addRow(int left, int y, Label label, Change change) {
		// O botão do meio só mostra o valor atual.
		Button value = Button.builder(label.get(), button -> { }).bounds(left + 24, y, 172, 20).build();
		value.active = false;
		addRenderableWidget(Button.builder(Component.literal("-"), button -> {
			change.apply(-1);
			value.setMessage(label.get());
		}).bounds(left, y, 20, 20).build());
		addRenderableWidget(value);
		addRenderableWidget(Button.builder(Component.literal("+"), button -> {
			change.apply(1);
			value.setMessage(label.get());
		}).bounds(left + 200, y, 20, 20).build());
	}

	private static int colorIndex() {
		for (int i = 0; i < COLORS.length; i++) {
			if (COLORS[i] == Config.ARROW_COLOR) {
				return i;
			}
		}
		return 0;
	}

	@Override
	public void onClose() {
		ConfigFile.save();
		this.minecraft.gui.setScreen(this.parent);
	}
}
