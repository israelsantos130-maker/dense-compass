package com.example.bussoladensa;

/**
 * Valores ajustáveis do mod. Dentro do jogo, mude pelo menu (tecla K ou botão no menu de pausa);
 * o que for escolhido lá fica salvo em config/bussola_densa.json. Aqui ficam os valores padrão.
 */
public final class Config {
	// ----- Escaneamento -----
	/** Lado do cubo escaneado, em blocos (16 = 16x16x16). */
	public static volatile int SCAN_SIZE = 16;
	/** Tempo de recarga (20 ticks = 1 segundo). */
	public static volatile int COOLDOWN_TICKS = 100;

	// ----- Seta -----
	/** Cor da seta em RGB (0xFFD500 = amarelo). */
	public static volatile int ARROW_COLOR = 0xFFD500;
	/** Tamanho da seta: 1.0 = normal, 1.5 = 50% maior. */
	public static volatile double ARROW_SIZE = 1.0;

	private Config() {
	}
}
