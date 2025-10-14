package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class GrassTile extends Tile {

	public GrassTile() {
		super("Grass", false, false, 0xFF00FF00);
		tile = 0 + 0 * 32;
		color = Color.get(-1, 131, 141, -1);
	}

	public void tick(Level level, int x, int y) {
	}

	public void render(Screen screen, Level level, int x, int y) {
		color = Color.get(-1, 131, 141, -1);
		screen.render(x << 3, y << 3, tile, color, level.getData(x, y), 1);
	}

	public void interact(Level level, int x, int y, Mob mob) {
		level.setTile(x, y, Tile.dirt, 0);
	}

}
