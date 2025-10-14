package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class StoneTile extends Tile {

	public StoneTile() {
		super("Stone", false, false, 0xFFCCCCCC);
		color = Color.get(-1, 444, -1, -1);
		tile = 0 + 0 * 32;
	}

	public void tick(Level level, int x, int y) {
	}

	public void render(Screen screen, Level level, int x, int y) {
		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}

}
