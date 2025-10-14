package com.robertkallgren.game.entity;

import com.robertkallgren.game.Game;
import com.robertkallgren.game.entity.weapon.Weapon;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.level.tile.Tile;
import com.robertkallgren.game.sound.Sound;

public abstract class Mob extends Entity {

	public final String name;
	public int health = 100;
	protected int color;
	public Weapon weapon;
	protected int distance = 0;
	protected int fireTime = 0;
	protected int attackTime = 0;
	public boolean alive = true;
	public boolean attacking, inWater, swimming, inSnow, inLava, onFire;

	public Mob(Level level, String name, int x, int y, int color) {
		super(level, x, y, true);
		this.name = name;
		this.x = x;
		this.y = y;
		this.color = color;
	}

	public void tick() {
		getCurrentTile().stepOn(level, x >> 3, y >> 3, this);

		inWater = getCurrentTile() == Tile.shallowWater;
		swimming = getCurrentTile() == Tile.deepWater;
		inSnow = getCurrentTile() == Tile.snow;
		inLava = getCurrentTile() == Tile.lava;

		if (attacking) attacking = --attackTime > 0;

		if (onFire) {
			if (Game.tickCount % 60 == 0) hurt(20, -1, 0);
			onFire = --fireTime > 0;
		}

		if (inWater || swimming) onFire = (fireTime = 0) != 0;

		if (moving) distance++;

		tickCount++;
	}

	public void attack() {

	}

	public void hurt(int hp, int direction, int knockback) {
		health -= hp;

		if (direction == 0) yKnockback = -knockback;
		if (direction == 1) yKnockback = knockback;
		if (direction == 2) xKnockback = -knockback;
		if (direction == 3) xKnockback = knockback;

		if (health <= 0) die();
	}

	public void burn(int s) {
		if (!onFire) Sound.burn.play2d(x, y);
		onFire = (fireTime = s) != 0;
	}

	protected void die() {
		alive = false;
		remove();
		Game.player.frags++;
	}

	public void touched(Entity entity) {
		if (((Mob) entity).onFire) burn(120);
	}

	public abstract void render(Screen screen);

}
