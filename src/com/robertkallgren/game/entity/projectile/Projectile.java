package com.robertkallgren.game.entity.projectile;

import java.util.List;

import com.robertkallgren.game.entity.Entity;
import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.entity.bot.Enemy;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.level.tile.Tile;

public abstract class Projectile extends Entity {

	protected double xp, yp, xa, ya, speed;
	protected Mob mob;

	public Projectile(Level level, Mob mob, int x, int y, int targetX, int targetY, double speed) {
		super(level, x, y, false);
		this.mob = mob;
		this.speed = speed;

		this.xp = x;
		this.yp = y;

		double dx = targetX - x;
		double dy = targetY - y;

		double abs = Math.sqrt(dx * dx + dy * dy);
		xa = ((1 / abs) * dx) * speed;
		ya = ((1 / abs) * dy) * speed;
	}

	public void tick() {
		int xar = xa < 0 ? (int) Math.floor(xa) : (int) Math.ceil(xa);
		int yar = ya < 0 ? (int) Math.floor(ya) : (int) Math.ceil(ya);

		for (int yt = (y + yar + yMax) >> 3; yt <= (y + yar + yMin) >> 3; yt++)
			for (int xt = (x + xar + xMin) >> 3; xt <= (x + xar + xMax) >> 3; xt++) {
				if (xt >= (x + xMin) >> 3 && xt <= (x + xMax) >> 3 && yt >= (y + yMax) >> 3 && yt <= (y + yMin) >> 3) continue;
				if ((level.getTile(xt, yt).solid && !getCurrentTile().solid) || level.getTile(xt, yt) == Tile.nothing) {
					hit();
				}
			}

		List<Entity> entities = level.getEntities(x + xar + xMin, y + yar + yMax, x + xar + xMax, y + yar + yMin);

		for (int i = 0; i < entities.size(); i++) {
			Entity e = entities.get(i);
			if (e != mob) {
				if (!(mob instanceof Enemy && e instanceof Enemy) && e instanceof Mob) hit((Mob) e);
			}
		}

		x = (int) (xp += xa);
		y = (int) (yp += ya);
	}

	public abstract void hit(Mob mob);

	public abstract void hit();

	public abstract void render(Screen screen);

}
