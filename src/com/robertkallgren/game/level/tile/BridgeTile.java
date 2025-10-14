package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class BridgeTile extends Tile {

	public BridgeTile() {
		super("Bridge", false, false, 0xFF331100);
		color = Color.get(100, 321, 210, -1);
		tile = 10 + 0 * 32;
	}

	public void tick(Level level, int x, int y) {
		if (level.getData(x, y) >= 12) level.setTile(x, y, Tile.deepWater, 0);
	}

	public void render(Screen screen, Level level, int x, int y) {
		tile = 10 + 0 * 32;

		int d = level.getData(x, y);

		if (d >= 6 && d <= 12) tile = 11 + 0 * 32;

		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}

	public void stepOn(Level level, int x, int y, Mob mob) {
		if (mob.moving) {
			int d = level.getData(x, y);
			level.setData(x, y, d + 1);
		}
	}

}
