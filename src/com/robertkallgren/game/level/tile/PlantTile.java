package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class PlantTile extends Tile {

	public PlantTile() {
		super("Plant", false, false, 0xFF00CC00);
		tile = 3 + 0 * 32;
		color = Color.get(111, 131, 050, -1);
	}

	public void tick(Level level, int x, int y) {
		int d = level.getData(x, y);
		if (d > 0) level.setData(x, y, d - 1);
	}

	public void render(Screen screen, Level level, int x, int y) {
		int color = Color.get(120, 131, 050, -1);

		if (level.getTile(x, y + 1) == Tile.sand || level.getTile(x, y - 1) == Tile.sand || level.getTile(x + 1, y) == Tile.sand || level.getTile(x - 1, y) == Tile.sand) {
			boolean steppedOn = level.getData(x, y) > 0;
			color = steppedOn ? Color.get(-1, 442, 050, -1) : Color.get(-1, 542, 050, -1);
		}

		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}

	public void stepOn(Level level, int x, int y, Mob mob) {
		if (mob.moving) level.setData(x, y, 180);
	}

	public void interact(Level level, int x, int y, Mob mob) {
		level.setTile(x, y, Tile.grass, 0);
	}

}
