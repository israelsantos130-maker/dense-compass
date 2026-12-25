package com.example.bussoladensa;

/** Contas da bússola, sem nenhuma classe do Minecraft. */
public final class CompassMath {
	private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

	/** Primeiro bloco de um intervalo de "size" blocos, o mais centralizado possível em "center". */
	public static int scanStart(double center, int size) {
		return (int) Math.floor(center - size / 2.0 + 0.5);
	}

	/** Ângulo horizontal até o alvo em relação ao olhar: de -180 a 180; positivo = direita. */
	public static double relativeYaw(double dx, double dz, double playerYaw) {
		double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
		double diff = (targetYaw - playerYaw) % 360.0;
		if (diff >= 180.0) diff -= 360.0;
		if (diff < -180.0) diff += 360.0;
		return diff;
	}

	/** Inclinação até o alvo: positivo = acima. */
	public static double elevation(double dx, double dy, double dz) {
		return Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
	}

	public static String arrow(double relativeYaw) {
		return ARROWS[Math.floorMod((int) Math.round(relativeYaw / 45.0), 8)];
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
