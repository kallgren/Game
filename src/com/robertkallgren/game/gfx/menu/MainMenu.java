package com.robertkallgren.game.gfx.menu;

import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Font;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.sound.Sound;

public class MainMenu extends Menu {

	private int selected = 0;
	private static final String[] options = { "Normal", "Sandbox", "Help" };
	private String footer = "";

	public MainMenu() {
	}

	public void tick() {
		if (input.up.clicked) {
			selected--;
			Sound.select.play();
		}
		if (input.down.clicked) {
			selected++;
			Sound.select.play();
		}

		if (selected < 0) selected = 0;
		if (selected >= options.length) selected = 2;

		if (input.attack.clicked) {
			Sound.click.play();

			if (selected == 0) {
				game.startNormal();
				game.setMenu(null);
			}
			if (selected == 1) {
				game.startSandbox();
				game.setMenu(null);
			}
			if (selected == 2) game.setMenu(new HelpMenu(this));
		}
	}

	public void render(Screen screen) {
		screen.fill(7);

		Font.render("Game", screen, screen.xOffset + (screen.width - ("Game".length() * 16)) / 2 + 3, screen.yOffset + 50, Color.get(-1, -1, -1, 555), 2);

		for (int i = 0; i < options.length; i++) {
			String text = options[i];
			int color = Color.get(-1, -1, -1, 333);
			if (i == selected) {
				color = Color.get(-1, -1, -1, 555);
			}
			Font.render(text, screen, screen.xOffset + (screen.width - text.length() * 8) / 2, screen.yOffset + ((9 + i) * 8), color, 1);
		}
		Font.render(footer, screen, screen.xOffset, screen.yOffset + screen.height - 8, Color.get(-1, -1, -1, 555), 1);
	}

}
