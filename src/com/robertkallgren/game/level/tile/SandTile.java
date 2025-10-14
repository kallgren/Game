package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.Game;
import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class SandTile extends Tile {

	public SandTile() {
		super("Sand", false, false, 0xFFFFFF00);
		tile = 0 + 0 * 32;
		color = Color.get(-1, 542, 553, -1);
	}

	public void tick(Level level, int x, int y) {
		int d = level.getData(x, y);
		if (d > 0 && Game.tickCount % 20 == 0) level.setData(x, y, d - 1);
	}

	public void render(Screen screen, Level level, int x, int y) {
		boolean steppedOn = level.getData(x, y) > 0;
		color = steppedOn ? Color.get(-1, 442, 553, -1) : Color.get(-1, 542, 553, -1);

		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}

	public void stepOn(Level level, int x, int y, Mob mob) {
		if (mob.moving) level.setData(x, y, 60);
	}

	public void interact(Level level, int x, int y, Mob mob) {
		level.setData(x, y, 60);
	}

}
