package com.robertkallgren.game.entity.bot;

import java.util.Random;

import com.robertkallgren.game.Game;
import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.entity.weapon.Weapon;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.sound.Sound;

public class Enemy extends Mob {

	private double xa, ya;
	private int walkTime, pauseTime;
	private boolean chosenDir;
	private Random random = new Random();

	public Enemy(Level level, String name, int x, int y) {
		super(level, name, x, y, Color.get(-1, 000, 500, 543));
		xMin = -4;
		xMax = 3;
		yMin = 0;
		yMax = -5;
	}

	public void tick() {
		int xd = Game.player.x - x;
		int yd = Game.player.y - y;
		int radius = xd * xd + yd * yd;

		if (inLava)
			findLand();
		else if (onFire)
			panic();
		else {
			if (radius < 100 * 100) {
				weapon = Weapon.firegun;
				if (radius < 75 * 75) weapon = Weapon.bazooka;
				if (radius < 50 * 50) weapon = Weapon.pistol;

				if (radius >= 40 * 40) chase(xd, yd);

				if (tickCount % 60 < 20) attack();
			} else
				walk();
		}

		super.tick();
	}

	public void attack() {
		if (attackTime == 0) {
			attacking = true;
			attackTime = weapon.cooldown;

			weapon.use(level, this, Game.player.x + random.nextInt(9) - 4, Game.player.y + random.nextInt(9) - 4);
		}

		double dir = Math.toDegrees(Math.atan2(Game.player.x - x, Game.player.y - y));

		if (Math.abs(dir) > 135)
			direction = 0;
		else if (dir > 45)
			direction = 3;
		else if (dir > -45)
			direction = 1;
		else
			direction = 2;
	}

	public void chase(int dx, int dy) {
		double abs = Math.sqrt(dx * dx + dy * dy);
		xa = (1 / abs) * dx;
		ya = (1 / abs) * dy;

		speed = swimming ? 0.33 : 0.5;
		move(xa, ya);
	}

	public void walk() {
		if (tickCount == 0) {
			xa = random.nextDouble() * 2 - 1;
			ya = random.nextDouble() * 2 - 1;
			walkTime = random.nextInt(120);
			pauseTime = walkTime + random.nextInt(120);
		} else if (walkTime < tickCount && tickCount <= pauseTime) {
			xa = ya = 0;
		} else if (pauseTime < tickCount) {
			tickCount = -1;
		}

		speed = swimming ? 0.33 : 0.5;
		move(xa, ya);
	}

	public void panic() {
		chosenDir = false;

		if (tickCount == 0) {
			xa = random.nextInt(3) - 1;
			ya = (xa == 0) ? 1 : random.nextInt(3) - 1;
			walkTime = 10;
		} else if (walkTime < tickCount) {
			tickCount = -1;
		}

		speed = 1;
		move(xa, ya);
	}

	public void findLand() {
		if (!chosenDir) {
			int r = random.nextInt(4);
			xa = r == 1 ? 1 : r == 3 ? -1 : 0;
			ya = r == 0 ? -1 : r == 2 ? 1 : 0;
			chosenDir = true;
		}

		speed = 0.25;
		move(xa, ya);
	}

	public void die() {
		Sound.mobdeath.play2d(x, y);
		super.die();
	}

	public void render(Screen screen) {
		if (!alive) color = Color.get(-1, 500, 500, 500);

		int xTile = 0;
		int yTile = 26;
		int flipTop = 0;
		int flipBottom = 0;

		int xOffset = x - 8;
		int yOffset = y - 15;

		if (direction == 0)
			xTile = 2;
		else if (direction == 1)
			xTile = 0;
		else if (direction == 2) {
			xTile = 4;
			flipTop = 1;
		} else if (direction == 3) {
			xTile = 4;
			flipTop = 0;
		}

		if (inWater) {
			int waterColour = 0;
			if (tickCount % 60 < 15) {
				waterColour = Color.get(-1, -1, 225, -1);
			} else if (tickCount % 60 < 30) {
				waterColour = Color.get(-1, 225, 115, -1);
			} else if (tickCount % 60 < 45) {
				waterColour = Color.get(-1, 115, -1, 225);
			} else {
				waterColour = Color.get(-1, 225, 115, -1);
			}

			yOffset++;
			screen.render(xOffset, yOffset + 11, 0 + 6 * 32, waterColour, 0x00, 1);
			screen.render(xOffset + 8, yOffset + 11, 0 + 6 * 32, waterColour, 0x01, 1);
		}

		if (swimming) {
			int waterColour = 0;
			yOffset += 8;
			if (tickCount % 60 < 15) {
				waterColour = Color.get(-1, -1, 225, -1);
			} else if (tickCount % 60 < 30) {
				yOffset -= 1;
				waterColour = Color.get(-1, 225, 115, -1);
			} else if (tickCount % 60 < 45) {
				waterColour = Color.get(-1, 115, -1, 225);
			} else {
				yOffset -= 1;
				waterColour = Color.get(-1, 225, 115, -1);
			}

			yOffset++;
			screen.render(xOffset, yOffset + 3, 0 + 6 * 32, waterColour, 0x00, 1);
			screen.render(xOffset + 8, yOffset + 3, 0 + 6 * 32, waterColour, 0x01, 1);
		}

		if (inLava) {
			yOffset += 8;
			if (tickCount % 60 < 30) yOffset--;
		}

		if (getCurrentTile().solid) yOffset -= 2;

		screen.render(xOffset + (8 * flipTop), yOffset, xTile + yTile * 32, color, flipTop, 1);
		screen.render(xOffset + 8 - (8 * flipTop), yOffset, (xTile + 1) + yTile * 32, color, flipTop, 1);
		if (!swimming && !inLava) {
			screen.render(xOffset + (8 * flipBottom), yOffset + 8, xTile + (yTile + 1) * 32, color, flipBottom, 1);
			screen.render(xOffset + 8 - (8 * flipBottom), yOffset + 8, (xTile + 1) + (yTile + 1) * 32, color, flipBottom, 1);
		}

		if (inSnow && moving) {
			int snowColour = Color.get(-1, -1, 445, -1);
			if (tickCount % 30 < 8) {
				snowColour = Color.get(-1, 444, -1, -1);
			} else if (tickCount % 30 < 16) {
				snowColour = Color.get(-1, -1, 445, -1);
			} else if (tickCount % 30 < 24) {
				snowColour = Color.get(-1, -1, -1, 444);
			}
			screen.render(xOffset, yOffset + 10, 1 + 6 * 32, snowColour, 0x00, 1);
			screen.render(xOffset + 8, yOffset + 10, 1 + 6 * 32, snowColour, 0x01, 1);
		}

		if (onFire) {
			int tile = 2 + 5 * 32;
			if (tickCount % 60 <= 20) {
				tile = 2 + 5 * 32;
			} else if (tickCount % 60 <= 40) {
				tile = 3 + 5 * 32;
			} else if (tickCount % 60 <= 60) {
				tile = 4 + 5 * 32;
			}

			screen.render(xOffset + 2, yOffset, tile, Color.get(-1, -1, 420, 530), 0x00, 1);
			screen.render(xOffset + 6, yOffset, tile, Color.get(-1, -1, 420, 530), 0x00, 1);
			if (!inLava) {
				screen.render(xOffset + 2, yOffset + 8, tile, Color.get(-1, -1, 420, 530), 0x00, 1);
				screen.render(xOffset + 6, yOffset + 8, tile, Color.get(-1, -1, 420, 530), 0x00, 1);
			}
		}
	}

}
