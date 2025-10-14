package com.robertkallgren.game.gfx.menu;

import com.robertkallgren.game.Game;
import com.robertkallgren.game.InputHandler;
import com.robertkallgren.game.gfx.Screen;

public abstract class Menu {

	protected Game game;
	protected InputHandler input;
	protected Menu prev = null;

	public void init(Game game, InputHandler input) {
		this.input = input;
		this.game = game;
	}

	public abstract void tick();

	public abstract void render(Screen screen);

}
