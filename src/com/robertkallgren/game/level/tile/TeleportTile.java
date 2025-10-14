package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.Game;
import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.entity.Player;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.sound.Sound;

public class TeleportTile extends Tile {

	public TeleportTile() {
		super("Teleporter", false, false, 0xFFFF00AA);
		tile = 7 + 0 * 32;
		color = Color.get(111, 222, 333, 444);
	}

	public void tick(Level level, int x, int y) {
		level.setData(x, y, 0);
	}

	public void render(Screen screen, Level level, int x, int y) {
		color = Color.get(111, 222, 333, 444);
		if (level.getData(x, y) == 1) color = Color.get(511, 222, 151, 551);

		screen.render(x << 3, y << 3, tile, color, 0x00, 1);
	}

	public void stepOn(Level level, int x, int y, Mob mob) {
		level.setData(x, y, 1);
		
		if (mob instanceof Player) {
			if (!level.sandbox) {
				Sound.teleport.play();
				Game.nextLevel();
			}
		}
	}
}
