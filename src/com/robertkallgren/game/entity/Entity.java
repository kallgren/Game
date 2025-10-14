package com.robertkallgren.game.entity;

import java.util.List;

import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.level.tile.Tile;

public abstract class Entity {

	public double xp, yp;
	public int x, y;
	public int xMin = 0;
	public int xMax = 0;
	public int yMin = 0;
	public int yMax = 0;
	public double speed = 1;
	protected int direction = 1;
	protected int xKnockback, yKnockback;
	protected int tickCount = 0;
	public boolean moving, removed;
	protected Level level;
	public final boolean blocks;

	public Entity(Level level, int x, int y, boolean blocks) {
		this.xp = this.x = x;
		this.yp = this.y = y;
		this.blocks = blocks;
		init(level);
	}

	public final void init(Level level) {
		this.level = level;
	}

	public void move(double xa, double ya) {
		if (xKnockback < 0) {
			speed = 1;
			canMove(-1, 0);
			xKnockback++;
			return;
		} else if (xKnockback > 0) {
			speed = 1;
			canMove(1, 0);
			xKnockback--;
			return;
		} else if (yKnockback < 0) {
			speed = 1;
			canMove(0, -1);
			yKnockback++;
			return;
		} else if (yKnockback > 0) {
			speed = 1;
			canMove(0, 1);
			yKnockback--;
			return;
		}

		moving = false;

		if (xa != 0 || ya != 0) {
			double abs = Math.sqrt(xa * xa + ya * ya);
			xa = (1 / abs) * xa;
			ya = (1 / abs) * ya;

			if (xa > 0.5) direction = 3;
			if (xa < -0.5) direction = 2;
			if (ya > 0.5) direction = 1;
			if (ya < -0.5) direction = 0;

			if (xa != 0 && canMove(xa, 0)) moving = true;
			if (ya != 0 && canMove(0, ya)) moving = true;
		}
	}

	protected boolean canMove(double xa, double ya) {
		xa *= speed;
		ya *= speed;

		int xar = xa < 0 ? (int) Math.floor(xa) : (int) Math.ceil(xa);
		int yar = ya < 0 ? (int) Math.floor(ya) : (int) Math.ceil(ya);

		for (int yt = (y + yar + yMax) >> 3; yt <= (y + yar + yMin) >> 3; yt++)
			for (int xt = (x + xar + xMin) >> 3; xt <= (x + xar + xMax) >> 3; xt++) {
				if (xt >= (x + xMin) >> 3 && xt <= (x + xMax) >> 3 && yt >= (y + yMax) >> 3 && yt <= (y + yMin) >> 3) continue;
				if ((level.getTile(xt, yt).solid && !getCurrentTile().solid) || level.getTile(xt, yt) == Tile.nothing) {
					return false;
				}
			}

		List<Entity> entitiesInside = level.getEntities(x + xar + xMin, y + yar + yMax, x + xar + xMax, y + yar + yMin);

		for (int i = 0; i < entitiesInside.size(); i++) {
			Entity e = entitiesInside.get(i);
			if (e != this && e.blocks) {
				e.touched(this);
				return false;
			}
		}

		x = (int) (xp += xa);
		y = (int) (yp += ya);

		return true;
	}

	public abstract void tick();

	public abstract void render(Screen screen);

	public boolean intersects(int x0, int y0, int x1, int y1) {
		return !(x + xMax < x0 || y + yMin < y0 || x + xMin > x1 || y + yMax > y1);
	}

	public void remove() {
		removed = true;
	}

	public void touched(Entity entity) {
	}

	public Tile getCurrentTile() {
		return level.getTile(x >> 3, y >> 3);
	}

}
