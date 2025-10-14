package com.robertkallgren.game.gfx.menu;

import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Font;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.sound.Sound;

public class HelpMenu extends Menu {

	private static final String[] topLeft = { "LEFT MOUSE: ", "Q/E: ", "SHIFT: ", "ESC: ", "M: " };
	private static final String[] topRight = { "Attack", "Switch Weapon", "Sprint", "Menu", "Toggle Sound" };
	private static final String[] bottomLeft = { "RIGHT MOUSE: ", "Z/C/SCROLL: ", "F: ", "B: " };
	private static final String[] bottomRight = { "Add tile", "Switch tile", "Add friend", "Add enemy" };

	public HelpMenu(Menu prev) {
		this.prev = prev;
	}

	public void tick() {
		if (input.escape.clicked || input.attack.clicked) {
			Sound.click.play();
			game.setMenu(prev);
		}
	}

	public void render(Screen screen) {
		screen.fill(0);

		int color = Color.get(-1, -1, -1, 555);
		int margin = (3 * 8);

		Font.render("Help", screen, screen.xOffset + (screen.width - ("Help".length() * 16)) / 2 + 3, screen.yOffset + margin, color, 2);

		for (int i = 0; i < topLeft.length; i++) {
			String text = topLeft[i];
			Font.render(text, screen, screen.xOffset + screen.width / 2 - text.length() * 8, screen.yOffset + margin + ((3 + i) * 8), color, 1);
		}
		for (int i = 0; i < topRight.length; i++) {
			String text = topRight[i];
			Font.render(text, screen, screen.xOffset + screen.width / 2, screen.yOffset + margin + ((3 + i) * 8), color, 1);
		}

		Font.render("Sandbox", screen, screen.xOffset + (screen.width - ("Sandbox".length() * 8)) / 2, screen.yOffset + margin + (8 * 8) + 12, color, 1);

		for (int i = 0; i < bottomLeft.length; i++) {
			String text = bottomLeft[i];
			Font.render(text, screen, screen.xOffset + screen.width / 2 - text.length() * 8, screen.yOffset + margin + ((11 + i) * 8), color, 1);
		}
		for (int i = 0; i < bottomRight.length; i++) {
			String text = bottomRight[i];
			Font.render(text, screen, screen.xOffset + screen.width / 2, screen.yOffset + margin + ((11 + i) * 8), color, 1);
		}
	}

}
