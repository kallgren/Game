package com.robertkallgren.game.entity.projectile;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.sound.Sound;

public class FireSlug extends Projectile {

	public FireSlug(Level level, Mob mob, int x, int y, int targetX, int targetY) {
		super(level, mob, x, y, targetX, targetY, 2.3);
		xMin = -3;
		xMax = 2;
		yMin = 2;
		yMax = -3;
	}

	public void hit(Mob mob) {
		mob.burn(60);
		remove();
	}

	public void hit() {
		Sound.wallhit.play2d(x, y);
		remove();
	}

	public void render(Screen screen) {
		int xOffset = x - 4;
		int yOffset = y - 4;

		screen.render(xOffset, yOffset, 0 + 8 * 32, Color.get(-1, 520, 430, 550), 0x00, 1);
	}

}
