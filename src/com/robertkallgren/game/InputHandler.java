package com.robertkallgren.game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.util.ArrayList;
import java.util.List;

import com.robertkallgren.game.gfx.Color;
import com.robertkallgren.game.gfx.Screen;

public class InputHandler implements KeyListener, MouseListener, MouseMotionListener, MouseWheelListener {

	private Game game;
	private int x, y;

	public InputHandler(Game game) {
		this.game = game;
		game.addKeyListener(this);
		game.addMouseListener(this);
		game.addMouseMotionListener(this);
		game.addMouseWheelListener(this);
	}

	public class Key {
		public int presses, absorbs;
		public boolean down, clicked;

		public Key() {
			keys.add(this);
		}

		public void toggle(boolean pressed) {
			if (pressed != down) down = pressed;
			if (pressed) presses++;

		}

		public void tick() {
			if (absorbs < presses)
				clicked = ++absorbs == presses;
			else
				clicked = false;
		}
	}

	public List<Key> keys = new ArrayList<Key>();

	public Key up = new Key();
	public Key down = new Key();
	public Key left = new Key();
	public Key right = new Key();
	public Key attack = new Key();
	public Key sprint = new Key();
	public Key escape = new Key();
	public Key prevWeap = new Key();
	public Key nextWeap = new Key();
	public Key prevTile = new Key();
	public Key nextTile = new Key();
	public Key addTile = new Key();
	public Key addEnemy = new Key();
	public Key addFriend = new Key();
	public Key mute = new Key();
	public Key toggleImmortal = new Key();
	public Key toggleMusic = new Key();
	public Key toggleFullscreen = new Key();

	public void tick() {
		for (int i = 0; i < keys.size(); i++) {
			keys.get(i).tick();
		}

		if (addTile.down) Game.level.setTile(getTileX(), getTileY(), Game.player.tile, 0);
		if (toggleImmortal.clicked && Game.player != null) Game.player.toggleImmortal();
		if (toggleMusic.clicked) game.toggleMusic();
	}

	public void render(Screen screen, int xOffset, int yOffset) {
		if (Game.level.sandbox) Game.screen.render(getTileX() << 3, getTileY() << 3, 2 + 0 * 32, Color.get(-1, 500, -1, -1), 0x00, 1);
	}

	public void keyPressed(KeyEvent e) {
		toggle(e.getKeyCode(), true);
	}

	public void keyReleased(KeyEvent e) {
		toggle(e.getKeyCode(), false);
	}

	public void keyTyped(KeyEvent e) {

	}

	private void toggle(int keyCode, boolean pressed) {
		if (keyCode == KeyEvent.VK_W || keyCode == KeyEvent.VK_UP) up.toggle(pressed);
		if (keyCode == KeyEvent.VK_A || keyCode == KeyEvent.VK_LEFT) left.toggle(pressed);
		if (keyCode == KeyEvent.VK_S || keyCode == KeyEvent.VK_DOWN) down.toggle(pressed);
		if (keyCode == KeyEvent.VK_D || keyCode == KeyEvent.VK_RIGHT) right.toggle(pressed);
		if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_ENTER) attack.toggle(pressed);
		if (keyCode == KeyEvent.VK_Q) prevWeap.toggle(pressed);
		if (keyCode == KeyEvent.VK_E) nextWeap.toggle(pressed);
		if (keyCode == KeyEvent.VK_M) mute.toggle(pressed);
		if (keyCode == KeyEvent.VK_I) toggleImmortal.toggle(pressed);
		if (keyCode == KeyEvent.VK_N) toggleMusic.toggle(pressed);
		if (keyCode == KeyEvent.VK_SHIFT) sprint.toggle(pressed);
		if (keyCode == KeyEvent.VK_ESCAPE) escape.toggle(pressed);
		if (keyCode == KeyEvent.VK_F11) toggleFullscreen.toggle(pressed);
		if (Game.level.sandbox) {
			if (keyCode == KeyEvent.VK_Z) prevTile.toggle(pressed);
			if (keyCode == KeyEvent.VK_C) nextTile.toggle(pressed);
			if (keyCode == KeyEvent.VK_B) addEnemy.toggle(pressed);
			if (keyCode == KeyEvent.VK_F) addFriend.toggle(pressed);
		}
	}

	public void releaseAll() {
		for (int i = 0; i < keys.size(); i++) {
			keys.get(i).down = false;
		}
	}

	private double horizontalScale() {
		double scale = game.getScaleX();
		return scale <= 0 ? Game.SCALE : scale;
	}

	private double verticalScale() {
		double scale = game.getScaleY();
		return scale <= 0 ? Game.SCALE : scale;
	}

	public int getX() {
		return (int) (x / horizontalScale()) + Game.screen.xOffset;
	}

	public int getY() {
		return (int) (y / verticalScale()) + Game.screen.yOffset;
	}

	public int getTileX() {
		int scaled = (int) ((x - 3) / horizontalScale()) + Game.screen.xOffset;
		return scaled >> 3;
	}

	public int getTileY() {
		int scaled = (int) ((y - 6) / verticalScale()) + Game.screen.yOffset;
		return scaled >> 3;
	}

	public void mouseDragged(MouseEvent e) {
		x = e.getX();
		y = e.getY();
		if (game.menu == null && Game.level.sandbox) {
			if (e.isMetaDown()) Game.level.setTile(getTileX(), getTileY(), Game.player.tile, 0);
		}
	}

	public void mouseMoved(MouseEvent e) {
		x = e.getX();
		y = e.getY();
	}

	public void mouseClicked(MouseEvent e) {

	}

	public void mouseEntered(MouseEvent e) {

	}

	public void mouseExited(MouseEvent e) {

	}

	public void mousePressed(MouseEvent e) {
		if (game.menu == null) {
			if (e.getButton() == 1) attack.toggle(true);

			if (e.getButton() == 3 && Game.level.sandbox) {
				addTile.toggle(true);
				Game.level.setTile(getTileX(), getTileY(), Game.player.tile, 0);
			}
		}
	}

	public void mouseReleased(MouseEvent e) {
		if (game.menu == null) {
			if (e.getButton() == 1) attack.toggle(false);
			if (e.getButton() == 3) addTile.toggle(false);
		}
	}

	public void mouseWheelMoved(MouseWheelEvent e) {
		if (e.getWheelRotation() < 0)
			prevTile.toggle(true);
		else
			nextTile.toggle(true);
	}

}
