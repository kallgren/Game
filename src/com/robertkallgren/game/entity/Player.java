package com.robertkallgren.game.entity;

import com.robertkallgren.game.InputHandler;
import com.robertkallgren.game.entity.bot.Enemy;
import com.robertkallgren.game.entity.bot.Friend;
import com.robertkallgren.game.entity.weapon.Weapon;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.level.tile.Tile;
import com.robertkallgren.game.sound.Sound;

public class Player extends Mob {

	private InputHandler input;
	private int currentTile = 1;
	public Tile tile = Tile.tiles[currentTile];
	private int currentWeapon = 0;
	public int frags = 0;
	private boolean immortal;

	public Player(Level level, InputHandler input) {
		super(level, "Player", level.xSpawn, level.ySpawn, Color.get(-1, 000, 145, 543));
		this.input = input;
		xMin = -4;
		xMax = 3;
		yMin = 0;
		yMax = -5;

		weapon = Weapon.weapons[currentWeapon];
	}

	public void tick() {
		if (level.sandbox) health = 1000000;

		int xa = 0;
		int ya = 0;

		if (input.up.down) ya--;
		if (input.down.down) ya++;
		if (input.left.down) xa--;
		if (input.right.down) xa++;

		speed = swimming ? 0.5 : inLava ? 0.25 : input.sprint.down ? 2 : 1;
		move(xa, ya);

		if (input.attack.down) attack();
		if (input.prevWeap.clicked) weapon = currentWeapon - 1 < 0 ? Weapon.weapons[currentWeapon] : Weapon.weapons[--currentWeapon];
		if (input.nextWeap.clicked) weapon = Weapon.weapons[currentWeapon + 1] == null ? Weapon.weapons[currentWeapon] : Weapon.weapons[++currentWeapon];
		if (input.prevTile.clicked) tile = currentTile - 1 < 1 ? Tile.tiles[currentTile] : Tile.tiles[--currentTile];
		if (input.nextTile.clicked) tile = Tile.tiles[currentTile + 1] == null ? Tile.tiles[currentTile] : Tile.tiles[++currentTile];

		if (input.addEnemy.clicked) {
			Sound.lol.play();
			level.add(new Enemy(level, "Enemy", input.getX(), input.getY()));
		}
		if (input.addFriend.clicked) {
			Sound.lol.play();
			level.add(new Friend(level, "Friend", input.getX(), input.getY()));
		}

		super.tick();
	}

	public void attack() {
		if (attackTime == 0) {
			attacking = true;
			attackTime = weapon.cooldown;

			weapon.use(level, (Mob) this, input.getX(), input.getY());
		}

		double dir = Math.toDegrees(Math.atan2(input.getX() - x, input.getY() - y));

		if (Math.abs(dir) > 135)
			direction = 0;
		else if (dir > 45)
			direction = 3;
		else if (dir > -45)
			direction = 1;
		else
			direction = 2;
	}

	public void hurt(int hp, int direction, int knockback) {
		if (immortal) return;
		super.hurt(hp, direction, knockback);
		if (health > 0) Sound.hurt.play();
	}

	protected void die() {
		Sound.die.play();
		super.die();
	}

	public void render(Screen screen) {
		int xTile = 0;
		int yTile = 28;
		int xOffset = x - 8;
		int yOffset = y - 15;
		int animationSpeed = input.sprint.down ? 2 : 4;
		int flipTop = (distance >> animationSpeed) & 1;
		int flipBottom = (distance >> animationSpeed) & 1;

		if (attacking) {
			if (direction == 0) {
				xTile = 16;
			} else if (direction == 1) {
				xTile = 14;
			} else if (direction == 2) {
				xTile = 12;
				flipBottom = 1;
				flipTop = 1;
			} else if (direction == 3) {
				xTile = 12;
				flipBottom = 0;
				flipTop = 0;
			}
		} else if (moving) {
			if (direction == 1) {
				xTile += 2;
			} else if (direction > 1) {
				xTile += 6 - ((distance >> animationSpeed) & 1) * 2;
				flipTop = (direction - 1) % 2;
			}
		} else {
			distance = 0;
			if (direction == 0) {
				xTile = 8;
			} else if (direction == 1) {
				xTile = 10;
			} else if (direction == 2) {
				xTile = 4;
				flipTop = 1;
			} else if (direction == 3) {
				xTile = 4;
				flipTop = 0;
			}
		}

		if (inWater) {
			int waterColour = Color.get(-1, 225, 115, -1);
			if (tickCount % 60 < 15) {
				waterColour = Color.get(-1, -1, 225, -1);
			} else if (tickCount % 60 < 30) {
				waterColour = Color.get(-1, 225, 115, -1);
			} else if (tickCount % 60 < 45) {
				waterColour = Color.get(-1, 115, -1, 225);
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
				yOffset--;
				waterColour = Color.get(-1, 225, 115, -1);
			} else if (tickCount % 60 < 45) {
				waterColour = Color.get(-1, 115, -1, 225);
			} else {
				yOffset--;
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

	public void toggleImmortal() {
		immortal = !immortal;
	}

	public boolean isImmortal() {
		return immortal;
	}

}
