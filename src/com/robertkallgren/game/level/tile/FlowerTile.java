package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class FlowerTile extends Tile {

	public FlowerTile() {
		super("Flower", false, false, 0xFF);
		tile = 8 + 0 * 32;
		color = Color.get(111, 131, 550, 555);
	}

	public void tick(Level level, int x, int y) {
	}

	public void render(Screen screen, Level level, int x, int y) {
		int tile = 8 + 0 * 32;
		int color = Color.get(111, 131, 550, 555);

		if (level.getData(x, y) == 1) {
			tile = 9 + 0 * 32;
			color = Color.get(111, 131, 440, 555);
		}

		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}

	public void stepOn(Level level, int x, int y, Mob mob) {
		level.setData(x, y, 1);
	}

	public void interact(Level level, int x, int y, Mob mob) {
		level.setTile(x, y, Tile.grass, 0);
	}

}
