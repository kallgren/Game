package com.robertkallgren.game.entity.projectile;

import java.util.List;

import com.robertkallgren.game.entity.Entity;
import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.level.tile.Tile;
import com.robertkallgren.game.sound.Sound;

public class Bouncer extends Projectile {

	public int hits = 0;

	public Bouncer(Level level, Mob mob, int x, int y, int targetX, int targetY) {
		super(level, mob, x, y, targetX, targetY, 2.5);
		xMin = -2;
		xMax = 1;
		yMin = 1;
		yMax = -2;
	}

	public void tick() {
		int xar = xa < 0 ? (int) Math.floor(xa) : (int) Math.ceil(xa);
		int yar = ya < 0 ? (int) Math.floor(ya) : (int) Math.ceil(ya);

		if (checkCollision(xar, 0)) xa = -xa;
		if (checkCollision(0, yar)) ya = -ya;

		List<Entity> entities = level.getEntities(x + xar + xMin, y + yar + yMax, x + xar + xMax, y + yar + yMin);

		for (int i = 0; i < entities.size(); i++) {
			Entity e = entities.get(i);
			if (e != mob) {
				if (e instanceof Mob) hit((Mob) e);
			}
		}

		if (hits > 7) remove();

		x = (int) (xp += xa);
		y = (int) (yp += ya);
	}

	public boolean checkCollision(int xar, int yar) {
		for (int yt = (y + yar + yMax) >> 3; yt <= (y + yar + yMin) >> 3; yt++)
			for (int xt = (x + xar + xMin) >> 3; xt <= (x + xar + xMax) >> 3; xt++) {
				if (xt >= (x + xMin) >> 3 && xt <= (x + xMax) >> 3 && yt >= (y + yMax) >> 3 && yt <= (y + yMin) >> 3) continue;
				if ((level.getTile(xt, yt).solid && !getCurrentTile().solid) || level.getTile(xt, yt) == Tile.nothing) {
					hit();
					return true;
				}
			}
		return false;
	}

	public void hit(Mob mob) {
		Sound.hit.play2d(x, y);
		mob.hurt(10, -1, 0);
		remove();
	}

	public void hit() {
		if (hits > 6)
			Sound.wallhit.play2d(x, y);
		else
			Sound.bounce.play2d(x, y);
		hits++;
	}

	public void render(Screen screen) {
		int xOffset = -4;
		int yOffset = -4;

		screen.render(x + xOffset, y + yOffset, 0 + 8 * 32, Color.get(-1, -1, 000, 111), 0x00, 1);
	}

}
