package com.example.bussoladensa.client;

import java.util.Locale;

import com.example.bussoladensa.CompassMath;
import com.example.bussoladensa.ModComponents;
import com.example.bussoladensa.ModItems;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** HUD no alto da tela: agulha 3D, distância, direção horizontal e vertical. */
public final class CompassHud {
	private static final int RADIUS = 26;
	private static final int CENTER_Y = 46;
	/** Ângulo em que "olhamos" a bússola do HUD, para dar sensação de profundidade. */
	private static final double TILT = Math.toRadians(35);

	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		if (player == null) {
			return;
		}

		// Mão principal tem prioridade; a secundária é o plano B.
		ItemStack stack = player.getMainHandItem();
		if (!stack.is(ModItems.DENSE_COMPASS) || !stack.has(ModComponents.TARGET)) {
			stack = player.getOffhandItem();
		}
		if (!stack.is(ModItems.DENSE_COMPASS)) {
			return;
		}
		GlobalPos target = stack.get(ModComponents.TARGET);
		if (target == null) {
			return;
		}

		int centerX = graphics.guiWidth() / 2;
		if (!target.dimension().equals(player.level().dimension())) {
			graphics.centeredText(client.font, Component.translatable("hud.bussola_densa.other_dimension"),
					centerX, CENTER_Y, 0xFFFF5555);
			return;
		}

		BlockPos pos = target.pos();
		Vec3 blockCenter = Vec3.atCenterOf(pos);
		double distance = player.getBoundingBox().getCenter().distanceTo(blockCenter);
		Vec3 toTarget = blockCenter.subtract(player.getEyePosition());
		float yaw = player.getYRot();
		float pitch = player.getXRot();

		drawNeedle(graphics, centerX, toTarget.normalize(), yaw, pitch);

		// Linha 1: distância real em 3D.
		int y = CENTER_Y + RADIUS + 8;
		graphics.centeredText(client.font, Component.translatable("hud.bussola_densa.distance",
				String.format(Locale.ROOT, "%.1f", distance)), centerX, y, 0xFF55FFFF);

		// Linha 2: direção horizontal em relação ao olhar.
		double turn = CompassMath.relativeYaw(toTarget.x, toTarget.z, yaw);
		String turnKey = Math.abs(turn) < 5 ? "ahead" : turn > 0 ? "right" : "left";
		graphics.centeredText(client.font, Component.translatable("hud.bussola_densa." + turnKey,
				CompassMath.arrow(turn), Math.round(Math.abs(turn))), centerX, y + 11, 0xFFFFFFFF);

		// Linha 3: direção vertical (diferença de altura em blocos e inclinação).
		int height = pos.getY() - player.blockPosition().getY();
		String heightKey = height > 0 ? "above" : height < 0 ? "below" : "level";
		long angle = Math.round(CompassMath.elevation(toTarget.x, toTarget.y, toTarget.z));
		graphics.centeredText(client.font, Component.translatable("hud.bussola_densa." + heightKey,
				Math.abs(height), angle), centerX, y + 22, 0xFFFFFF55);
	}

	/** Desenha o anel do horizonte e a agulha apontando para o alvo em X, Y e Z. */
	private static void drawNeedle(GuiGraphicsExtractor graphics, int centerX, Vec3 direction, float yaw, float pitch) {
		// Anel: círculo horizontal do mundo, que se inclina quando você olha para cima ou para baixo.
		for (int i = 0; i < 48; i++) {
			double a = Math.PI * 2 * i / 48;
			int[] p = project(CompassMath.toView(Math.cos(a), 0, Math.sin(a), yaw, pitch), centerX, 1.0);
			graphics.fill(p[0], p[1], p[0] + 1, p[1] + 1, 0xA0FFFFFF);
		}

		double[] view = CompassMath.toView(direction.x, direction.y, direction.z, yaw, pitch);
		// Cauda cinza curta e ponta vermelha comprida.
		drawLine(graphics, centerX, view, -0.45, 0.0, 0xFF9A9A9A);
		drawLine(graphics, centerX, view, 0.0, 1.0, 0xFFFF3333);

		int[] tip = project(view, centerX, 1.0);
		graphics.fill(tip[0] - 2, tip[1] - 2, tip[0] + 3, tip[1] + 3, 0xFF55FFFF);
	}

	private static void drawLine(GuiGraphicsExtractor graphics, int centerX, double[] view,
			double from, double to, int color) {
		for (int i = 0; i <= RADIUS; i++) {
			int[] p = project(view, centerX, from + (to - from) * i / RADIUS);
			graphics.fill(p[0] - 1, p[1] - 1, p[0] + 1, p[1] + 1, color);
		}
	}

	/** Projeta um ponto 3D (já no ponto de vista do jogador) na tela. Frente = para cima. */
	private static int[] project(double[] view, int centerX, double scale) {
		double right = view[0] * scale;
		double up = view[1] * scale;
		double forward = view[2] * scale;
		double screenUp = up * Math.cos(TILT) + forward * Math.sin(TILT);
		return new int[] {
				centerX + (int) Math.round(right * RADIUS),
				CENTER_Y - (int) Math.round(screenUp * RADIUS)
		};
	}

	private CompassHud() {
	}
}
