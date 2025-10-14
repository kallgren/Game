package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class DirtTile extends Tile {

	public DirtTile() {
		super("Dirt", false, false, 0xFF553300);
		tile = 0 + 0 * 32;
		color = Color.get(-1, 432, 444, -1);
	}

	public void tick(Level level, int x, int y) {
	}

	public void render(Screen screen, Level level, int x, int y) {
		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}
}
