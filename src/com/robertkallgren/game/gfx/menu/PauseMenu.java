package com.robertkallgren.game.gfx.menu;

import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Font;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.sound.Sound;

public class PauseMenu extends Menu {

	private int selected = 0;
	private static final String[] options = { "Resume", "Help", "Main Menu" };

	public PauseMenu(Menu prev) {
		this.prev = prev;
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
				game.setMenu(prev);
			}
			if (selected == 1) {
				game.setMenu(new HelpMenu(this));
			}
			if (selected == 2) game.setMenu(new MainMenu());
		}

		if (input.escape.clicked) {
			game.setMenu(prev);
			Sound.select.play();
		}
	}

	public void render(Screen screen) {
		screen.fill(0);

		Font.render("Paused", screen, screen.xOffset + (screen.width - ("Paused".length() * 16)) / 2 + 3, screen.yOffset + 50, Color.get(-1, -1, -1, 555), 2);

		for (int i = 0; i < options.length; i++) {
			String text = options[i];
			int color = Color.get(-1, -1, -1, 333);
			if (i == selected) {
				color = Color.get(-1, -1, -1, 555);
			}
			Font.render(text, screen, screen.xOffset + (screen.width - text.length() * 8) / 2, screen.yOffset + ((9 + i) * 8), color, 1);
		}
	}

}