package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class BushTile extends Tile {

	public BushTile() {
		super("Bush", true, false, 0xFF009900);
		tile = 5 + 0 * 32;
		color = Color.get(131, 110, 120, 130);
	}

	public void tick(Level level, int x, int y) {

	}

	public void render(Screen screen, Level level, int x, int y) {
		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}

	public void interact(Level level, int x, int y, Mob mob) {
		level.setTile(x, y, Tile.grass, 0);
	}

}
