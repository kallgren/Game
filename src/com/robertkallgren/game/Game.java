package com.robertkallgren.game;

import java.awt.BorderLayout;
import java.awt.Canvas;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

import com.robertkallgren.game.entity.Player;
import com.robertkallgren.game.entity.boss.Dragon;
import com.robertkallgren.game.entity.bot.Enemy;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.gfx.SpriteSheet;
import com.robertkallgren.game.gfx.hud.Hud;
import com.robertkallgren.game.gfx.hud.NormalHud;
import com.robertkallgren.game.gfx.hud.SandboxHud;
import com.robertkallgren.game.gfx.menu.DeadMenu;
import com.robertkallgren.game.gfx.menu.MainMenu;
import com.robertkallgren.game.gfx.menu.Menu;
import com.robertkallgren.game.gfx.menu.PauseMenu;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.sound.BitbeatMusic;
import com.robertkallgren.game.sound.Sound;

public class Game extends Canvas implements Runnable {
	private static final long serialVersionUID = 1L;

	public static final int WIDTH = 320;
	public static final int HEIGHT = WIDTH / 16 * 9;
	public static final int SCALE = 3;
	private static final int BOSS_LEVEL_INDEX = 1;
	private static final int BOSS_TELEPORT_X = 32;
	private static final int BOSS_TELEPORT_Y = 54;

	private static JFrame frame;
	public static String title = "Game";

	public static boolean running = false, applet, mute;
	public static int tickCount = 0;

	private final GraphicsDevice graphicsDevice = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
	private final boolean fullscreenSupported = graphicsDevice.isFullScreenSupported();
	private final Dimension windowedSize = new Dimension(WIDTH * SCALE, HEIGHT * SCALE);
	private boolean fullscreen;

	private BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
	private int[] pixels = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
	private int[] colors = new int[6 * 6 * 6];

	public static Screen screen;
	public Menu menu;
	public Hud hud;
	public static Level[] levels;
	public static Level level;
	public static int levelIndex = 0;
	public static Player player;
	private InputHandler input = new InputHandler(this);
	private final BitbeatMusic music = new BitbeatMusic();
	private boolean musicEnabled = true;

	public Game() {
		setMinimumSize(windowedSize);
		setMaximumSize(windowedSize);
		setPreferredSize(windowedSize);
	}

	public void toggleMusic() {
		musicEnabled = !musicEnabled;
		music.setMuted(mute || !musicEnabled);
	}

	private void init() {
		int index = 0;
		for (int r = 0; r < 6; r++) {
			for (int g = 0; g < 6; g++) {
				for (int b = 0; b < 6; b++) {
					int rr = (r * 255 / 5);
					int gg = (g * 255 / 5);
					int bb = (b * 255 / 5);

					colors[index++] = rr << 16 | gg << 8 | bb;
				}
			}
		}
		try {
			screen = new Screen(WIDTH, HEIGHT, new SpriteSheet(ImageIO.read(Game.class.getResourceAsStream("/spritesheet.png"))));
		} catch (IOException e) {
			e.printStackTrace();
		}

		startSandbox();
		setMenu(new MainMenu());
		music.start();
		music.setMuted(!musicEnabled || mute);
	}

	public synchronized void start() {
		new Thread(this).start();
		running = true;
	}

	public synchronized void stop() {
		running = false;
		music.stop();
	}

	public void setMenu(Menu menu) {
		this.menu = menu;
		if (menu != null)
			menu.init(this, input);
		else
			input.releaseAll();
	}

	public void startNormal() {
		levels = new Level[5];
		try {
			levels[0] = new Level(ImageIO.read(Game.class.getResourceAsStream("/Levels/level0.png")), 252, 484);
			levels[4] = new Level(ImageIO.read(Game.class.getResourceAsStream("/Levels/level1.png")), 20, 20);
			levels[2] = new Level(ImageIO.read(Game.class.getResourceAsStream("/Levels/level3.png")), 88, 88);
			levels[3] = new Level(ImageIO.read(Game.class.getResourceAsStream("/Levels/level2.png")), 300, 300);
			levels[1] = new Level(ImageIO.read(Game.class.getResourceAsStream("/Levels/level4.png")), 32, 56);
		} catch (IOException e) {
			e.printStackTrace();
		}
		levelIndex = 0;
		level = levels[levelIndex];
		level.add(player = new Player(level, input));
		spawnMarkedEnemies(level);
		spawnBossIfNeeded(level);
		hud = new NormalHud();
	}

	public void startSandbox() {
		level = new Level();
		level.add(player = new Player(level, input));
		hud = new SandboxHud();
	}

	public static void nextLevel() {
		if (levelIndex < levels.length - 1) {
			level.remove(player);
			level = levels[++levelIndex];
			level.add(player);
			spawnMarkedEnemies(level);
			spawnBossIfNeeded(level);
		}
	}

	public void run() {
		long lastTime = System.nanoTime();
		double nsPerTick = 1000000000D / 60D;

		int ticks = 0;
		int frames = 0;

		long lastTimer = System.currentTimeMillis();
		double delta = 0;

		init();

		while (running) {
			long now = System.nanoTime();
			delta += (now - lastTime) / nsPerTick;
			lastTime = now;
			boolean shouldRender = true;

			while (delta >= 1) {
				ticks++;
				tick();
				delta -= 1;
				shouldRender = true;
			}

			try {
				Thread.sleep(2);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}

			if (shouldRender) {
				frames++;
				render();
			}

			if (System.currentTimeMillis() - lastTimer >= 1000) {
				lastTimer += 1000;
			if (!applet && frame != null) frame.setTitle(title + " - " + ticks + " Updates, " + frames + " FPS");
				frames = 0;
				ticks = 0;
			}
		}
	}

	public void tick() {
		if (!hasFocus()) {
			input.releaseAll();
		}

		if (menu != null)
			menu.tick();
		else {
			level.tick();
			tickCount++;
			if (!player.alive) setMenu(new DeadMenu());
			if (input.escape.clicked) {
				setMenu(new PauseMenu(null));
				Sound.select.play();
			}
		}
		if (input.mute.clicked) {
			mute = !mute;
			music.setMuted(mute || !musicEnabled);
		}
		if (!applet && input.toggleFullscreen.clicked) {
			toggleFullscreenMode();
		}

		input.tick();
	}

	public double getScaleX() {
		if (getWidth() <= 0) return SCALE;
		return (double) getWidth() / WIDTH;
	}

	public double getScaleY() {
		if (getHeight() <= 0) return SCALE;
		return (double) getHeight() / HEIGHT;
	}

	public void render() {
		BufferStrategy bs = getBufferStrategy();
		if (bs == null) {
			createBufferStrategy(3);
			requestFocus();
			return;
		}

		int xOffset = player.x - (screen.width / 2);
		int yOffset = player.y - (screen.height / 2);

		if (menu != null)
			menu.render(screen);
		else {
			level.render(screen, xOffset, yOffset);
			input.render(screen, xOffset, yOffset);
			hud.render(screen);
		}

		for (int y = 0; y < screen.height; y++) {
			for (int x = 0; x < screen.width; x++) {
				int cc = screen.pixels[x + y * screen.width];
				if (cc < 255) pixels[x + y * WIDTH] = colors[cc];
			}
		}

		Graphics g = bs.getDrawGraphics();
		g.drawImage(image, 0, 0, getWidth(), getHeight(), null);
		g.dispose();
		bs.show();
	}

	private void toggleFullscreenMode() {
		setDisplayMode(!fullscreen);
	}

	private void setDisplayMode(boolean enableFullscreen) {
		if (applet) return;
		if (frame != null && fullscreen == enableFullscreen) return;

		JFrame previous = frame;
		if (previous != null) {
			graphicsDevice.setFullScreenWindow(null);
			previous.remove(this);
			previous.dispose();
			frame = null;
		}

		JFrame newFrame = new JFrame(title);
		newFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		newFrame.setLayout(new BorderLayout());
		newFrame.add(this, BorderLayout.CENTER);
		newFrame.setAlwaysOnTop(true);

		if (enableFullscreen) {
			newFrame.setUndecorated(true);
		} else {
			newFrame.setUndecorated(false);
			newFrame.setResizable(false);
		}

		newFrame.pack();

		if (enableFullscreen) {
			newFrame.setVisible(true);
			if (fullscreenSupported) {
				graphicsDevice.setFullScreenWindow(newFrame);
			} else {
				newFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
			}
		} else {
			newFrame.setLocationRelativeTo(null);
			newFrame.setVisible(true);
		}

		frame = newFrame;
		fullscreen = enableFullscreen;
		requestFocus();
	}

	private static void spawnMarkedEnemies(Level activeLevel) {
		for (Point spawn : activeLevel.getEnemySpawns()) {
			activeLevel.add(new Enemy(activeLevel, "Enemy", spawn.x, spawn.y));
		}
	}

	private static void spawnBossIfNeeded(Level activeLevel) {
		if (levelIndex == BOSS_LEVEL_INDEX) {
			int centerX = (activeLevel.width / 2) << 3;
			int centerY = (activeLevel.height / 2) << 3;
			activeLevel.add(new Dragon(activeLevel, centerX, centerY, BOSS_TELEPORT_X, BOSS_TELEPORT_Y));
		}
	}

	public static void main(String[] args) {
		Game game = new Game();
		game.setDisplayMode(false);
		game.start();
	}

}
