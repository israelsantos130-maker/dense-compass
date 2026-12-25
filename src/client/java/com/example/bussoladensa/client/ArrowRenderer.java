package com.example.bussoladensa.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.example.bussoladensa.Config;

/**
 * Desenha uma seta 3D sólida com perspectiva, sem depender do Minecraft.
 * Coordenadas do ponto de vista do jogador: x = direita, y = cima, z = frente.
 */
final class ArrowRenderer {
	/** Recebe os retângulos a pintar (mesmo formato do fill do Minecraft). */
	interface Painter {
		void fill(int x1, int y1, int x2, int y2, int color);
	}

	/** A seta flutua no centro da visão, a esta distância da câmera. */
	private static final double[] ANCHOR = {0.0, 0.0, 1.6};
	private static final double[] LIGHT = normalize(new double[] {-0.3, 0.8, -0.5});

	private record Face(double[][] points, double depth, int color) {
	}

	/**
	 * Para onde a seta aponta. Na tela, ela segue sempre a direção do centro até o alvo;
	 * a profundidade só dá o volume 3D. Devolve null quando o alvo já está na mira.
	 *
	 * @param target posição do alvo vista pelo jogador (direita, cima, frente)
	 */
	static double[] heading(double[] target) {
		double[] dir = normalize(target);
		double x = dir[0];
		double y = dir[1];
		double lateral = Math.hypot(x, y);
		if (dir[2] < 0) {
			// Atrás de você: aponta para o lado em que o giro é mais curto.
			x = x < 0 ? -1 : 1;
			y = y * 0.3;
			lateral = Math.hypot(x, y);
		} else if (lateral < 0.14) {
			return null; // menos de 8 graus da mira
		}
		return normalize(new double[] {x / lateral, y / lateral, 0.5 * dir[2]});
	}

	/**
	 * @param forward direção devolvida por heading()
	 * @param focal   distância focal em pixels (define o tamanho na tela)
	 */
	static void draw(Painter painter, double[] forward, int screenWidth, int screenHeight, double focal) {
		double[] helper = Math.abs(forward[1]) > 0.95 ? new double[] {1, 0, 0} : new double[] {0, 1, 0};
		double[] side = normalize(cross(helper, forward));
		double[] up = cross(forward, side);

		double k = Config.ARROW_SIZE;
		List<Face> shaft = box(forward, side, up, -0.24 * k, 0.04 * k, 0.035 * k);
		List<Face> head = pyramid(forward, side, up, 0.04 * k, 0.28 * k, 0.105 * k);

		// Pinta primeiro a parte mais distante.
		boolean headIsNearer = forward[2] < 0;
		List<Face> first = headIsNearer ? shaft : head;
		List<Face> second = headIsNearer ? head : shaft;
		for (List<Face> part : List.of(first, second)) {
			part.sort(Comparator.comparingDouble(Face::depth).reversed());
			for (Face face : part) {
				fillPolygon(painter, face, screenWidth, screenHeight, focal);
			}
		}
	}

	private static List<Face> box(double[] f, double[] s, double[] u, double from, double to, double half) {
		double[][] a = square(f, s, u, from, half);
		double[][] b = square(f, s, u, to, half);
		double[] center = point(f, s, u, (from + to) / 2, 0, 0);
		List<Face> faces = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			int j = (i + 1) % 4;
			addFace(faces, center, a[i], a[j], b[j], b[i]);
		}
		addFace(faces, center, a);
		addFace(faces, center, b);
		return faces;
	}

	private static List<Face> pyramid(double[] f, double[] s, double[] u, double base, double tip, double half) {
		double[][] a = square(f, s, u, base, half);
		double[] apex = point(f, s, u, tip, 0, 0);
		double[] center = point(f, s, u, base + (tip - base) / 4, 0, 0);
		List<Face> faces = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			addFace(faces, center, a[i], a[(i + 1) % 4], apex);
		}
		addFace(faces, center, a);
		return faces;
	}

	private static double[][] square(double[] f, double[] s, double[] u, double along, double half) {
		return new double[][] {
				point(f, s, u, along, -half, -half), point(f, s, u, along, half, -half),
				point(f, s, u, along, half, half), point(f, s, u, along, -half, half)
		};
	}

	private static double[] point(double[] f, double[] s, double[] u, double along, double side, double up) {
		double[] p = new double[3];
		for (int i = 0; i < 3; i++) {
			p[i] = ANCHOR[i] + f[i] * along + s[i] * side + u[i] * up;
		}
		return p;
	}

	/** Só guarda as faces viradas para o jogador, já sombreadas. */
	private static void addFace(List<Face> faces, double[] solidCenter, double[]... points) {
		double[] middle = new double[3];
		for (double[] p : points) {
			for (int i = 0; i < 3; i++) {
				middle[i] += p[i] / points.length;
			}
		}
		double[] normal = normalize(cross(sub(points[1], points[0]), sub(points[2], points[0])));
		if (dot(normal, sub(middle, solidCenter)) < 0) {
			normal = new double[] {-normal[0], -normal[1], -normal[2]};
		}
		if (dot(normal, middle) >= 0) {
			return;
		}
		double shade = 0.55 + 0.45 * Math.max(0, dot(normal, LIGHT));
		int r = (int) (((Config.ARROW_COLOR >> 16) & 0xFF) * shade);
		int g = (int) (((Config.ARROW_COLOR >> 8) & 0xFF) * shade);
		int b = (int) ((Config.ARROW_COLOR & 0xFF) * shade);
		faces.add(new Face(points, dot(middle, middle), 0xFF000000 | r << 16 | g << 8 | b));
	}

	/** Projeta o polígono na tela e o preenche linha por linha. */
	private static void fillPolygon(Painter painter, Face face, int width, int height, double focal) {
		int n = face.points().length;
		double[] xs = new double[n];
		double[] ys = new double[n];
		double minY = Double.MAX_VALUE;
		double maxY = -Double.MAX_VALUE;
		for (int i = 0; i < n; i++) {
			double[] p = face.points()[i];
			xs[i] = width / 2.0 + focal * p[0] / p[2];
			ys[i] = height / 2.0 - focal * p[1] / p[2];
			minY = Math.min(minY, ys[i]);
			maxY = Math.max(maxY, ys[i]);
		}
		for (int row = (int) Math.floor(minY); row <= (int) Math.ceil(maxY); row++) {
			double scan = row + 0.5;
			double left = Double.MAX_VALUE;
			double right = -Double.MAX_VALUE;
			for (int i = 0; i < n; i++) {
				int j = (i + 1) % n;
				if ((ys[i] <= scan) == (ys[j] <= scan)) {
					continue;
				}
				double x = xs[i] + (scan - ys[i]) / (ys[j] - ys[i]) * (xs[j] - xs[i]);
				left = Math.min(left, x);
				right = Math.max(right, x);
			}
			int x1 = (int) Math.round(left);
			int x2 = (int) Math.round(right);
			if (left <= right && x2 > x1) {
				painter.fill(x1, row, x2, row + 1, face.color());
			}
		}
	}

	private static double[] sub(double[] a, double[] b) {
		return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
	}

	private static double dot(double[] a, double[] b) {
		return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
	}

	private static double[] cross(double[] a, double[] b) {
		return new double[] {
				a[1] * b[2] - a[2] * b[1],
				a[2] * b[0] - a[0] * b[2],
				a[0] * b[1] - a[1] * b[0]
		};
	}

	private static double[] normalize(double[] a) {
		double length = Math.sqrt(dot(a, a));
		return length < 1e-9 ? new double[] {0, 0, 1} : new double[] {a[0] / length, a[1] / length, a[2] / length};
	}

	private ArrowRenderer() {
	}
}
