package com.example.bussoladensa;

/** Tudo o que dá para ajustar no mod está aqui. Mude, compile e teste. */
public final class Config {
	// ----- Escaneamento -----
	/** Lado do cubo escaneado, em blocos (16 = 16x16x16). */
	public static final int SCAN_SIZE = 9;
	/** Tempo de recarga (20 ticks = 1 segundo). */
	public static final int COOLDOWN_TICKS = 100;

	// ----- Seta -----
	/** Cor da seta em RGB (0xFFD500 = amarelo). */
	public static final int ARROW_COLOR = 0xFFD500;
	/** Tamanho da seta: 1.0 = normal, 1.5 = 50% maior. */
	public static final double ARROW_SIZE = 1.0;

	private Config() {
	}
}
