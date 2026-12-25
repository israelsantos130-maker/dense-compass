package com.example.bussoladensa;

/** Contas da bússola, sem nenhuma classe do Minecraft. */
public final class CompassMath {
	/** Primeiro bloco de um intervalo de "size" blocos, o mais centralizado possível em "center". */
	public static int scanStart(double center, int size) {
		return (int) Math.floor(center - size / 2.0 + 0.5);
	}

	/**
	 * Converte um vetor do mundo para o ponto de vista do jogador:
	 * [0] = direita, [1] = cima, [2] = frente.
	 */
	public static double[] toView(double x, double y, double z, double yawDeg, double pitchDeg) {
		double yaw = Math.toRadians(yawDeg);
		double pitch = Math.toRadians(pitchDeg);
		double sy = Math.sin(yaw), cy = Math.cos(yaw);
		double sp = Math.sin(pitch), cp = Math.cos(pitch);
		return new double[] {
				-cy * x - sy * z,
				-sy * sp * x + cp * y + cy * sp * z,
				-sy * cp * x - sp * y + cy * cp * z
		};
	}

	private CompassMath() {
	}
}
