package com.robertkallgren.game.entity.projectile;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.sound.Sound;

public class Bullet extends Projectile {

	public Bullet(Level level, Mob mob, int x, int y, int targetX, int targetY) {
		super(level, mob, x, y, targetX, targetY, 5);
		xMin = -1;
		xMax = 0;
		yMin = 0;
		yMax = -1;
	}

	public void hit(Mob mob) {
		Sound.hit.play2d(x, y);
		mob.hurt(30, -1, 6);
		remove();
	}

	public void hit() {
		Sound.wallhit.play2d(x, y);
		remove();
	}

	public void render(Screen screen) {
		int xOffset = -4;
		int yOffset = -4;

		screen.render(x + xOffset, y + yOffset, 0 + 8 * 32, Color.get(-1, -1, -1, 000), 0x00, 1);
	}

}
