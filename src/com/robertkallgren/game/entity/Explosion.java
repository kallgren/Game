package com.robertkallgren.game.entity;

import java.util.List;

import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.sound.Sound;

public class Explosion extends Entity {

	private int radius;

	public Explosion(Level level, int x, int y, int radius) {
		super(level, x, y, false);
		xMin = -radius;
		xMax = radius - 1;
		yMin = radius - 1;
		yMax = -radius;
		this.radius = radius;

		explode();
	}

	public void explode() {
		Sound.explosion.play2d(x, y);

		List<Entity> entities = level.getEntities(x + xMin, y + yMax, x + xMax, y + yMin);
		List<Entity> entitiesClose = level.getEntities(x + xMin / 4, y + yMax / 4, x + xMax / 4, y + yMin / 4);

		for (int i = 0; i < entities.size(); i++) {
			Entity e = entities.get(i);
			if (e instanceof Mob) {
				if (entitiesClose.contains(e))
					((Mob) e).hurt(radius * 6, -1, 0);
				else
					((Mob) e).hurt(radius * 3, -1, 0);
			}
		}
	}

	public void tick() {
		if (tickCount++ >= 20) remove();
	}

	public void render(Screen screen) {
		int xOffset = x - 4;
		int yOffset = y - 4;
		int color;

		if (tickCount <= 5)
			color = Color.get(-1, -1, -1, 550);
		else if (5 <= tickCount && tickCount <= 10)
			color = Color.get(-1, -1, 530, 550);
		else if (10 <= tickCount && tickCount <= 15)
			color = Color.get(-1, -1, 530, -1);
		else
			color = Color.get(-1, 500, -1, -1);

		screen.render(xOffset, yOffset, 0 + 7 * 32, color, 0x00, radius / 4);
	}
}
