package com.robertkallgren.game.level.tile;

import java.util.Random;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class SnowTile extends Tile {

	public SnowTile() {
		super("Snow", false, false, 0xFFFFFFFF);
		tile = 0 + 0 * 32;
		color = Color.get(555, 555, 444, 555);
	}

	public void tick(Level level, int x, int y) {
	}

	public void render(Screen screen, Level level, int x, int y) {
		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}

	public void interact(Level level, int x, int y, Mob mob) {
		level.setTile(x, y, new Random().nextInt(5) == 0 ? Tile.grass : Tile.dirt, 0);
	}

}
