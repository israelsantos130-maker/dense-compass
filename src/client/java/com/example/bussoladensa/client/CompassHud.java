package com.example.bussoladensa.client;

import java.util.Locale;

import com.example.bussoladensa.CompassMath;
import com.example.bussoladensa.Config;
import com.example.bussoladensa.ModComponents;
import com.example.bussoladensa.ModItems;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Seta 3D amarela flutuando à frente do jogador, apontando para o diamante. */
public final class CompassHud {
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
					cx, graphics.guiHeight() / 2 + 40, 0xFFFF5555);
			return;
		}

		// Do olho do jogador até o centro do bloco, convertido para o ponto de vista dele.
		Vec3 v = Vec3.atCenterOf(target.pos()).subtract(player.getEyePosition());
		double[] view = CompassMath.toView(v.x, v.y, v.z, player.getYRot(), player.getXRot());

		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		// Mesma perspectiva de um campo de visão de 70 graus.
		double focal = height / 2.0 / Math.tan(Math.toRadians(35));
		ArrowRenderer.draw(graphics::fill, view, width, height, focal);

		// O texto fica logo abaixo da seta, onde quer que ela esteja (1.6 = distância até ela).
		int textY = height / 2 + (int) (focal * (0.24 * Config.ARROW_SIZE - Config.ARROW_HEIGHT / 1.6)) + 4;

		// Diferença de altura em blocos, em relação ao bloco onde estão os seus pés.
		int dy = target.pos().getY() - player.blockPosition().getY();
		String vertical = dy > 0 ? "  ▲ " + dy : dy < 0 ? "  ▼ " + -dy : "";
		graphics.centeredText(client.font, String.format(Locale.ROOT, "%.1f m", v.length()) + vertical,
				cx, textY, 0xFFFFD500);
	}

	private CompassHud() {
	}
}
