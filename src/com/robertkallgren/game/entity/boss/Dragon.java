package com.robertkallgren.game.entity.boss;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.imageio.ImageIO;

import com.robertkallgren.game.Game;
import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.entity.projectile.FireSlug;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.tile.Tile;
import com.robertkallgren.game.sound.Sound;

public class Dragon extends Mob {

	private enum Phase {
		FLYING, RESTING
	}

	private static final Random random = new Random();

	private static final int SPRITE_WIDTH;
	private static final int SPRITE_HEIGHT;
	private static final int[] SPRITE_PIXELS;

	static {
		int width = 0;
		int height = 0;
		int[] data = null;
		try {
			BufferedImage image = ImageIO.read(Dragon.class.getResource("/dragon.png"));
			width = image.getWidth();
			height = image.getHeight();
			data = new int[width * height];
			for (int y = 0; y < height; y++) {
				for (int x = 0; x < width; x++) {
					int argb = image.getRGB(x, y);
					data[x + y * width] = toPaletteIndex(argb);
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		if (width == 0 || height == 0) {
			width = 64;
			height = 64;
			data = new int[width * height];
		}
		SPRITE_WIDTH = width;
		SPRITE_HEIGHT = height;
		SPRITE_PIXELS = data;
	}

	private final List<Tentacle> tentacles = new ArrayList<Tentacle>();
	private Phase phase = Phase.FLYING;
	private int phaseTime = 0;
	private int phaseDuration = randomPhaseDuration(60, 240);
	private boolean walkingPhase = false;
	private double walkAngle = 0;
	private int fireCooldown = 0;
	private boolean scaryPlayed = false;
	private final int teleporterX;
	private final int teleporterY;
	private boolean teleporterSpawned = false;
	private double flightTargetX;
	private double flightTargetY;
	private boolean hasFlightTarget;

	public Dragon(com.robertkallgren.game.level.Level level, int x, int y, int teleporterX, int teleporterY) {
		super(level, "Dragon", x, y, Color.get(-1, 500, 000, 543));
		this.teleporterX = teleporterX;
		this.teleporterY = teleporterY;
		health = 500;
		speed = 0.5;
		xMin = -40;
		xMax = 39;
		yMin = 20;
		yMax = -40;
		for (int i = 0; i < 3; i++) {
			double angle = i * (Math.PI * 2 / 3);
			double angularSpeed = (i % 2 == 0 ? 0.035 : -0.04);
			tentacles.add(new Tentacle(angle, angularSpeed, 6 + i));
		}
		chooseFlightTarget();
	}

	private static int toPaletteIndex(int argb) {
		int alpha = (argb >> 24) & 0xff;
		if (alpha < 128) return 255;
		int r = (argb >> 16) & 0xff;
		int g = (argb >> 8) & 0xff;
		int b = argb & 0xff;
		int pr = r * 5 / 255;
		int pg = g * 5 / 255;
		int pb = b * 5 / 255;
		return pr * 36 + pg * 6 + pb;
	}

	private static int randomPhaseDuration(int min, int max) {
		return min + random.nextInt(Math.max(1, max - min));
	}

	public void tick() {
		updatePhaseBehavior();
		for (int i = 0; i < tentacles.size(); i++) {
			tentacles.get(i).tick();
		}
		if (!scaryPlayed && isOnScreen()) {
			Sound.scary.play();
			scaryPlayed = true;
		}
		if (phaseTime++ >= phaseDuration) {
			switchPhase();
		}
		super.tick();
	}

	private void updatePhaseBehavior() {
		if (phase == Phase.FLYING) {
			fly();
		} else {
			rest();
			handleFireBreath();
		}
	}

	private void fly() {
		if (Game.player == null) return;
		if (!hasFlightTarget || reachedFlightTarget()) chooseFlightTarget();
		double dx = flightTargetX - x;
		double dy = flightTargetY - y;
		double dist = Math.sqrt(dx * dx + dy * dy);
		if (dist < 1) return;
		double spd = 0.9;
		double xa = dx / dist * spd;
		double ya = dy / dist * spd;
		xp += xa;
		yp += ya;
		x = (int) xp;
		y = (int) yp;
		moving = true;
		updateDirection(xa, ya);
	}

	private void rest() {
		speed = 0.5;
		if (!walkingPhase) {
			moving = false;
			return;
		}
		if (random.nextInt(200) == 0) {
			walkAngle += (random.nextDouble() - 0.5) * Math.PI / 2;
		}
		double xa = Math.cos(walkAngle);
		double ya = Math.sin(walkAngle);
		int prevX = x;
		int prevY = y;
		move(xa, ya);
		if (x == prevX && y == prevY) {
			walkAngle += Math.PI / 2;
		} else {
			moving = true;
			updateDirection(xa, ya);
		}
	}

	private void handleFireBreath() {
		if (Game.player == null) return;
		if (fireCooldown > 0) {
			fireCooldown--;
			return;
		}
		double angle = Math.atan2(Game.player.y - y, Game.player.x - x);
		for (int i = -2; i <= 2; i++) {
			double spread = angle + i * 0.12;
			int targetX = x + (int) (Math.cos(spread) * 300);
			int targetY = y + (int) (Math.sin(spread) * 300);
			level.add(new FireSlug(level, this, x, y - 20, targetX, targetY));
		}
		fireCooldown = 90;
	}

	private void updateDirection(double xa, double ya) {
		if (Math.abs(xa) > Math.abs(ya)) {
			direction = xa > 0 ? 3 : 2;
		} else {
			direction = ya > 0 ? 1 : 0;
		}
	}

	private void switchPhase() {
		if (phase == Phase.FLYING) {
			phase = Phase.RESTING;
			phaseDuration = randomPhaseDuration(120, 240);
			walkingPhase = random.nextBoolean();
			walkAngle = random.nextDouble() * Math.PI * 2;
			fireCooldown = 30;
		} else {
			phase = Phase.FLYING;
			phaseDuration = randomPhaseDuration(60, 240);
			chooseFlightTarget();
		}
		phaseTime = 0;
	}

	private boolean reachedFlightTarget() {
		double dx = flightTargetX - x;
		double dy = flightTargetY - y;
		return dx * dx + dy * dy < 16 * 16;
	}

	private void chooseFlightTarget() {
		if (Game.player == null) return;
		int maxX = (level.width << 3) - 16;
		int maxY = (level.height << 3) - 16;
		double baseX = Game.player.x + random.nextInt(241) - 120;
		double baseY = Game.player.y + random.nextInt(241) - 120;
		flightTargetX = Math.max(16, Math.min(maxX, baseX));
		flightTargetY = Math.max(16, Math.min(maxY, baseY));
		hasFlightTarget = true;
		Sound.scary2.play();
	}

	private boolean isOnScreen() {
		if (Game.screen == null) return false;
		int screenX = Game.screen.xOffset;
		int screenY = Game.screen.yOffset;
		int screenWidth = Game.screen.width;
		int screenHeight = Game.screen.height;
		int left = x + xMin;
		int right = x + xMax;
		int top = y + yMax;
		int bottom = y + yMin;
		return right > screenX && left < screenX + screenWidth && bottom > screenY && top < screenY + screenHeight;
	}

	public void render(Screen screen) {
		for (int i = 0; i < tentacles.size(); i++) {
			tentacles.get(i).render(screen);
		}
		int xStart = x - (SPRITE_WIDTH / 2);
		int yStart = y - (SPRITE_HEIGHT / 2) - 16;
		for (int yy = 0; yy < SPRITE_HEIGHT; yy++) {
			int yPixel = yy + yStart - screen.yOffset;
			if (yPixel < 0 || yPixel >= screen.height) continue;
			for (int xx = 0; xx < SPRITE_WIDTH; xx++) {
				int colorIndex = SPRITE_PIXELS[xx + yy * SPRITE_WIDTH];
				if (colorIndex == 255) continue;
				int xPixel = xx + xStart - screen.xOffset;
				if (xPixel < 0 || xPixel >= screen.width) continue;
				screen.pixels[xPixel + yPixel * screen.width] = colorIndex;
			}
		}
	}

	protected void die() {
		super.die();
		if (!teleporterSpawned) {
			level.setTile(teleporterX, teleporterY, Tile.teleporter, 0);
			teleporterSpawned = true;
		}
		tentacles.clear();
	}

	private class Tentacle {
		private final double baseAngle;
		private final double angularSpeed;
		private final int segmentCount;
		private double tick = random.nextDouble() * Math.PI * 2;
		private final List<int[]> segments = new ArrayList<int[]>();

		private Tentacle(double baseAngle, double angularSpeed, int segmentCount) {
			this.baseAngle = baseAngle;
			this.angularSpeed = angularSpeed;
			this.segmentCount = segmentCount;
		}

		private void tick() {
			tick += angularSpeed;
			segments.clear();
			for (int i = 0; i < segmentCount; i++) {
				double angle = baseAngle + tick + i * 0.4;
				double radius = 36 + i * 14 + Math.sin(tick + i) * 6;
				int sx = Dragon.this.x + (int) (Math.cos(angle) * radius);
				int sy = Dragon.this.y + (int) (Math.sin(angle) * radius * 0.6) - 10;
				segments.add(new int[] { sx, sy });
			}
			damagePlayer();
		}

		private void damagePlayer() {
			if (Game.player == null) return;
			if (Game.tickCount % 12 != 0) return;
			for (int i = 0; i < segments.size(); i++) {
				int[] pos = segments.get(i);
				int dx = Game.player.x - pos[0];
				int dy = Game.player.y - pos[1];
				if (dx * dx + dy * dy <= 144) {
					Game.player.hurt(10, -1, 4);
					Game.player.burn(60);
					break;
				}
			}
		}

		private void render(Screen screen) {
			for (int i = 0; i < segments.size(); i++) {
				int[] pos = segments.get(i);
				screen.render(pos[0] - 4, pos[1] - 4, 0 + 8 * 32, Color.get(-1, 520, 430, 550), 0x00, 1);
			}
		}
	}
}
