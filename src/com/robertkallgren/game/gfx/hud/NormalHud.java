package com.robertkallgren.game.gfx.hud;

import com.robertkallgren.game.Game;
import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Font;
import com.robertkallgren.game.gfx.Screen;

public class NormalHud extends Hud {

	public void tick() {
	}

	public void render(Screen screen) {
		screen.drawRect(0, 0, 8 * 7 + 1, 9, 0);
		String hpText = Game.player.isImmortal() ? "HP: INF" : "HP: " + Game.player.health;
		Font.render(hpText, screen, screen.xOffset, screen.yOffset, Color.get(-1, -1, -1, 555), 1);
		screen.drawRect(screen.width - 8 * 7 - 1, 0, 8 * 7 + 1, 9, 0);
		Font.render("Level " + Game.levelIndex, screen, screen.xOffset + screen.width - 8 * 7 - 1, screen.yOffset, Color.get(-1, -1, -1, 555), 1);
		screen.drawRect(0, screen.height - 10, Game.player.weapon.name.length() * 8 + 1, 10, 0);
		Font.render(Game.player.weapon.name, screen, screen.xOffset, screen.yOffset + screen.height - 8 - 1, Color.get(-1, -1, -1, 555), 1);
	}

}
