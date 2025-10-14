package com.robertkallgren.game.gfx.hud;

import com.robertkallgren.game.Game;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Font;
import com.robertkallgren.game.gfx.Screen;

public class SandboxHud extends Hud {

	public void tick() {
	}

	public void render(Screen screen) {
		int x = screen.xOffset;
		int y = screen.yOffset + screen.height - 8 - 1;
		int r = 1 + Game.player.tile.name.length() * 8 + 1 + 8 + 1;

		screen.drawRect(0, 0, ("Frags: " + Game.player.frags).length() * 8 + 1, 9, 0);
		Font.render("Frags: " + Game.player.frags, screen, x, screen.yOffset, Color.get(-1, -1, -1, 555), 1);
		screen.drawRect(0, screen.height - 10, Game.player.weapon.name.length() * 8 + 1, 10, 0);
		Font.render(Game.player.weapon.name, screen, x, y, Color.get(-1, -1, -1, 555), 1);
		screen.drawRect(screen.width - r, screen.height - 10, r, 10, 0);
		Font.render(Game.player.tile.name, screen, x + screen.width - r, y, Color.get(-1, -1, -1, 555), 1);
		screen.render(x + screen.width - 9, y, Game.player.tile.tile, Game.player.tile.color, 0x00, 1);
	}

}
