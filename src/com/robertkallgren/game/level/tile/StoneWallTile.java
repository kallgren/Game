package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class StoneWallTile extends Tile {

	public StoneWallTile() {
		super("Stone Wall", true, false, 0xFF555555);
		tile = 4 + 0 * 32;
		color = Color.get(111, 222, 333, 444);
	}

	public void tick(Level level, int x, int y) {
	}

	public void render(Screen screen, Level level, int x, int y) {

		boolean u = level.getTile(x, y - 1) == this || level.getTile(x, y - 1) == Tile.nothing;
		boolean d = level.getTile(x, y + 1) == this || level.getTile(x, y + 1) == Tile.nothing;
		boolean l = level.getTile(x - 1, y) == this || level.getTile(x - 1, y) == Tile.nothing;
		boolean r = level.getTile(x + 1, y) == this || level.getTile(x + 1, y) == Tile.nothing;

		if (u && l && d && r)
			screen.render(x << 3, y << 3, 0 + 0 * 32, Color.get(-1, 333, -1, -1), 0x00, 1);
		else if (u && l && d)
			screen.render(x << 3, y << 3, 2 + 2 * 32, color, 0x00, 1);
		else if (u && l && r)
			screen.render(x << 3, y << 3, 1 + 3 * 32, color, 0x00, 1);
		else if (u && l)
			screen.render(x << 3, y << 3, 2 + 3 * 32, color, 0x00, 1);
		else if (u && r && d)
			screen.render(x << 3, y << 3, 0 + 2 * 32, color, 0x00, 1);
		else if (u && r)
			screen.render(x << 3, y << 3, 0 + 3 * 32, color, 0x00, 1);
		else if (u && d)
			screen.render(x << 3, y << 3, 3 + 2 * 32, color, 0x00, 1);
		else if (u)
			screen.render(x << 3, y << 3, 3 + 3 * 32, color, 0x00, 1);
		else if (d && l && r)
			screen.render(x << 3, y << 3, 1 + 1 * 32, color, 0x00, 1);
		else if (d && l)
			screen.render(x << 3, y << 3, 2 + 1 * 32, color, 0x00, 1);
		else if (d && r)
			screen.render(x << 3, y << 3, 0 + 1 * 32, color, 0x00, 1);
		else if (d)
			screen.render(x << 3, y << 3, 3 + 1 * 32, color, 0x00, 1);
		else if (l && r)
			screen.render(x << 3, y << 3, 5 + 1 * 32, color, 0x00, 1);
		else if (l)
			screen.render(x << 3, y << 3, 6 + 1 * 32, color, 0x00, 1);
		else if (r)
			screen.render(x << 3, y << 3, 4 + 1 * 32, color, 0x00, 1);
		else
			screen.render(x << 3, y << 3, 4 + 0 * 32, color, 0x00, 1);
	}
}
