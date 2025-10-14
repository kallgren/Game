package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.Game;
import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public class FireTile extends Tile {

	private int[][] tiles = { { 2, 5 }, { 3, 5 }, { 4, 5 } };
	private int index;
	private long lastTime;

	public FireTile() {
		super("Fire", false, false, 0xFFFFAA00);
		lastTime = Game.tickCount;
		tile = tiles[0][0] + tiles[0][1] * 32;
		color = Color.get(-1, 200, 420, 530);
	}

	public void tick(Level level, int x, int y) {
		if ((Game.tickCount - lastTime) >= 20) {
			lastTime = Game.tickCount;
			index = (index + 1) % tiles.length;
			tile = (tiles[index][0] + (tiles[index][1] * 32));
		}
	}

	public void render(Screen screen, Level level, int x, int y) {
		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}

	public void stepOn(Level level, int x, int y, Mob mob) {
		mob.burn(120);
	}

}
