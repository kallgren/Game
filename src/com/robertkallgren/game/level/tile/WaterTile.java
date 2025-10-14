package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.Game;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class WaterTile extends Tile {
	private int[][] tiles = { { 0, 0 }, { 0, 5 }, { 1, 5 }, { 1, 0 } };
	private int index;
	private long lastTime;

	public WaterTile(boolean deep) {
		super(deep ? "Deep Water" : "Shallow Water", false, false, deep ? 0xFF0000FF : 0xFF00FFFF);
		lastTime = Game.tickCount;
		tile = tiles[0][0] + tiles[0][1] * 32;
		color = deep ? Color.get(-1, 003, 115, -1) : Color.get(-1, 004, 115, -1);
	}

	public void tick(Level level, int x, int y) {
		if ((Game.tickCount - lastTime) >= 30) {
			lastTime = Game.tickCount;
			index = (index + 1) % tiles.length;
			tile = (tiles[index][0] + (tiles[index][1] * 32));
		}
	}

	public void render(Screen screen, Level level, int x, int y) {
		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}
}
