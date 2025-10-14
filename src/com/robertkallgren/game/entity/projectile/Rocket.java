package com.robertkallgren.game.entity.projectile;

import com.robertkallgren.game.entity.Explosion;
import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class Rocket extends Projectile {

	public Rocket(Level level, Mob mob, int x, int y, int targetX, int targetY) {
		super(level, mob, x, y, targetX, targetY, 2.2);
		xMin = -4;
		xMax = 3;
		yMin = 3;
		yMax = -4;
	}

	public void hit(Mob mob) {
		mob.hurt(0, -1, 10);
		level.add(new Explosion(level, x, y, 24));
		remove();
	}

	public void hit() {
		level.add(new Explosion(level, x, y, 24));
		remove();
	}

	public void render(Screen screen) {
		int xOffset = x - 4;
		int yOffset = y - 4;

		screen.render(xOffset, yOffset, 0 + 8 * 32, Color.get(-1, 000, 111, 222), 0x00, 1);
	}

}
