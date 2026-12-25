package com.example.bussoladensa.client;

import java.util.Locale;

import com.example.bussoladensa.ModComponents;
import com.example.bussoladensa.ModItems;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * HUD em forma de esfera. O jogador é a origem (0,0,0) e os eixos são os do MUNDO
 * (os mesmos da tela F3), por isso o vetor não muda quando a câmera gira.
 * v = (vx,0,0) + (0,0,vz) + (0,vy,0)
 */
public final class CompassHud {
	private static final int RADIUS = 52;
	private static final int CENTER_Y = 62;

	// Ponto de vista FIXO da esfera: girado 30 graus e visto um pouco de cima.
	private static final double AZIMUTH = Math.toRadians(30);
	private static final double ELEVATION = Math.toRadians(25);

	private static final int COLOR_X = 0xFFFF5555;
	private static final int COLOR_Y = 0xFF55FF55;
	private static final int COLOR_Z = 0xFF5599FF;
	private static final int COLOR_V = 0xFFFFFF55;

	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		if (player == null) {
			return;
		}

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

		int cx = graphics.guiWidth() / 2;
		if (!target.dimension().equals(player.level().dimension())) {
			graphics.centeredText(client.font, Component.translatable("hud.bussola_densa.other_dimension"),
					cx, CENTER_Y, COLOR_X);
			return;
		}

		// Vetor resultante: do centro do jogador até o centro do bloco.
		Vec3 v = Vec3.atCenterOf(target.pos()).subtract(player.getBoundingBox().getCenter());
		double length = v.length();

		drawSphere(graphics, cx);

		// Eixos do mundo: +X = leste, +Y = cima, +Z = sul.
		drawAxis(graphics, client, cx, 1, 0, 0, "X", COLOR_X);
		drawAxis(graphics, client, cx, 0, 1, 0, "Y", COLOR_Y);
		drawAxis(graphics, client, cx, 0, 0, 1, "Z", COLOR_Z);

		// Para onde o jogador está olhando (tracejado branco).
		Vec3 look = player.getLookAngle();
		drawLine(graphics, cx, 0, 0, 0, look.x * 0.6, look.y * 0.6, look.z * 0.6, 0xC0FFFFFF, 1, 4);

		if (length > 0.001) {
			// A seta usa quase o raio todo; a escala é a mesma para as três componentes.
			double s = 0.85 / length;
			double x = v.x * s, y = v.y * s, z = v.z * s;

			// Soma "ponta com cauda": primeiro X, depois Z, depois Y.
			drawLine(graphics, cx, 0, 0, 0, x, 0, 0, COLOR_X, 2, 1);
			drawLine(graphics, cx, x, 0, 0, x, 0, z, COLOR_Z, 2, 1);
			drawLine(graphics, cx, x, 0, z, x, y, z, COLOR_Y, 2, 1);

			// Resultante.
			drawLine(graphics, cx, 0, 0, 0, x, y, z, COLOR_V, 2, 1);
			int[] tip = project(x, y, z, cx);
			graphics.fill(tip[0] - 3, tip[1] - 3, tip[0] + 3, tip[1] + 3, 0xFF55FFFF);
		}

		// Componentes em blocos, na parte de baixo da esfera.
		String tx = String.format(Locale.ROOT, "x %+.1f", v.x);
		String ty = String.format(Locale.ROOT, "y %+.1f", v.y);
		String tz = String.format(Locale.ROOT, "z %+.1f", v.z);
		int gap = 5;
		int width = client.font.width(tx) + client.font.width(ty) + client.font.width(tz) + 2 * gap;
		int left = cx - width / 2;
		int textY = CENTER_Y + RADIUS - 16;
		graphics.text(client.font, tx, left, textY, COLOR_X, true);
		left += client.font.width(tx) + gap;
		graphics.text(client.font, ty, left, textY, COLOR_Y, true);
		left += client.font.width(ty) + gap;
		graphics.text(client.font, tz, left, textY, COLOR_Z, true);

		graphics.centeredText(client.font, String.format(Locale.ROOT, "|v| = %.1f", length),
				cx, CENTER_Y + RADIUS + 4, COLOR_V);
	}

	/** Disco escuro, contorno e o "equador" (plano horizontal XZ). */
	private static void drawSphere(GuiGraphicsExtractor graphics, int cx) {
		for (int row = -RADIUS; row < RADIUS; row++) {
			int half = (int) Math.sqrt(RADIUS * RADIUS - (row + 0.5) * (row + 0.5));
			graphics.fill(cx - half, CENTER_Y + row, cx + half, CENTER_Y + row + 1, 0x90000000);
		}
		for (int i = 0; i < 180; i++) {
			double a = Math.PI * 2 * i / 180;
			int px = cx + (int) Math.round(Math.cos(a) * RADIUS);
			int py = CENTER_Y + (int) Math.round(Math.sin(a) * RADIUS);
			graphics.fill(px, py, px + 1, py + 1, 0xFFAAAAAA);

			int[] p = project(Math.cos(a), 0, Math.sin(a), cx);
			graphics.fill(p[0], p[1], p[0] + 1, p[1] + 1, 0x80FFFFFF);
		}
	}

	private static void drawAxis(GuiGraphicsExtractor graphics, Minecraft client, int cx,
			int x, int y, int z, String name, int color) {
		// Lado negativo apagado, lado positivo mais forte, letra na ponta positiva.
		drawLine(graphics, cx, 0, 0, 0, -x * 0.8, -y * 0.8, -z * 0.8, color & 0x50FFFFFF, 1, 1);
		drawLine(graphics, cx, 0, 0, 0, x * 0.8, y * 0.8, z * 0.8, color & 0xA0FFFFFF, 1, 1);
		int[] end = project(x * 0.92, y * 0.92, z * 0.92, cx);
		graphics.centeredText(client.font, name, end[0], end[1] - 4, color);
	}

	/** Linha entre dois pontos 3D. step > 1 deixa a linha tracejada. */
	private static void drawLine(GuiGraphicsExtractor graphics, int cx,
			double x1, double y1, double z1, double x2, double y2, double z2,
			int color, int size, int step) {
		for (int i = 0; i <= RADIUS; i += step) {
			double t = (double) i / RADIUS;
			int[] p = project(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t, z1 + (z2 - z1) * t, cx);
			graphics.fill(p[0], p[1], p[0] + size, p[1] + size, color);
		}
	}

	/** Projeta um ponto da esfera (raio 1) na tela. */
	private static int[] project(double x, double y, double z, int cx) {
		double right = x * Math.cos(AZIMUTH) - z * Math.sin(AZIMUTH);
		double near = x * Math.sin(AZIMUTH) + z * Math.cos(AZIMUTH);
		double up = y * Math.cos(ELEVATION) - near * Math.sin(ELEVATION);
		return new int[] {
				cx + (int) Math.round(right * RADIUS),
				CENTER_Y - (int) Math.round(up * RADIUS)
		};
	}

	private CompassHud() {
	}
}
