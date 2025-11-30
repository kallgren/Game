package com.robertkallgren.game.level;

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import javax.imageio.ImageIO;

import com.robertkallgren.game.entity.Entity;
import com.robertkallgren.game.entity.Player;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.tile.Tile;

public class Level {

	private static final int ENEMY_SPAWN_COLOR = 0xFFFF00FF;

	public final int width, height, xSpawn, ySpawn;
	private BufferedImage image;
	private byte[] tiles;
	public byte[] data;
	public boolean sandbox;
	public List<Entity> entities = new ArrayList<Entity>();
	public List<Entity>[] entitiesInTiles;
	private final List<Point> enemySpawns = new ArrayList<Point>();

	@SuppressWarnings("unchecked")
	public Level(BufferedImage image, int xSpawn, int ySpawn) {
		this.image = image;
		width = image.getWidth();
		height = image.getHeight();
		tiles = new byte[width * height];
		data = new byte[width * height];
		this.xSpawn = xSpawn;
		this.ySpawn = ySpawn;
		entitiesInTiles = new ArrayList[width * height];
		for (int i = 0; i < width * height; i++) {
			entitiesInTiles[i] = new ArrayList<Entity>();
		}
		sandbox = false;
		loadTiles();
	}

	@SuppressWarnings("unchecked")
	public Level() {
		width = 256;
		height = 256;
		tiles = new byte[width * height];
		data = new byte[width * height];
		this.xSpawn = (width / 2) << 3;
		this.ySpawn = (height / 2) << 3;
		entitiesInTiles = new ArrayList[width * height];
		for (int i = 0; i < width * height; i++) {
			entitiesInTiles[i] = new ArrayList<Entity>();
		}
		sandbox = true;
		loadSandBox();
	}

	private void loadTiles() {
		int[] tileColors = image.getRGB(0, 0, width, height, null, 0, width);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int tileColor = tileColors[x + y * width];
				if (tileColor == ENEMY_SPAWN_COLOR) {
					enemySpawns.add(new Point(x << 3, y << 3));
					setTile(x, y, Tile.grass, 0);
					continue;
				}
				tileCheck: for (Tile t : Tile.tiles) {
					if (t != null && t.levelColor == tileColor) {
						if (t == Tile.grass) {
							if (new Random().nextInt(30) == 0) {
								if (new Random().nextInt(5) == 0)
									setTile(x, y, Tile.flower, 0);
								else
									setTile(x, y, Tile.plant, 0);
							} else {
								setTile(x, y, t, new Random().nextInt(4));
							}
						} else if (t == Tile.sand && new Random().nextInt(100) == 0) {
							setTile(x, y, Tile.plant, 0);
						} else if (t == Tile.bridge)
							setTile(x, y, t, new Random().nextInt(13));
						else {
							setTile(x, y, t, 0);
						}
						break tileCheck;
					}
				}
			}
		}
	}

	@SuppressWarnings("unused")
	private void saveLevelToFile() {
		try {
			ImageIO.write(image, "png", new File(Level.class.getResource("/Levels/save.png").getFile()));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void loadSandBox() {
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				setTile(x, y, Tile.grass, 0);
			}
		}
	}

	public void tick() {
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				getTile(x, y).tick(this, x, y);
			}
		}
		for (int i = 0; i < entities.size(); i++) {
			Entity e = entities.get(i);
			int xto = e.x >> 3;
			int yto = e.y >> 3;

			e.tick();

			if (e.removed) {
				entities.remove(i--);
				removeEntity(xto, yto, e);
			} else {
				int xt = e.x >> 3;
				int yt = e.y >> 3;

				if (xto != xt || yto != yt) {
					removeEntity(xto, yto, e);
					insertEntity(xt, yt, e);
				}
			}
		}
	}

	public void render(Screen screen, int xOffset, int yOffset) {
		renderTiles(screen, xOffset, yOffset);
		renderEntities(screen, xOffset, yOffset);
	}

	public void renderTiles(Screen screen, int xOffset, int yOffset) {
		if (xOffset < 0) xOffset = 0;
		if (xOffset > ((width << 3) - screen.width)) xOffset = ((width << 3) - screen.width);
		if (yOffset < 0) yOffset = 0;
		if (yOffset > ((height << 3) - screen.height)) yOffset = ((height << 3) - screen.height);

		screen.setOffset(xOffset, yOffset);

		for (int y = (yOffset >> 3); y < (yOffset + screen.height >> 3) + 1; y++) {
			for (int x = (xOffset >> 3); x < (xOffset + screen.width >> 3) + 1; x++) {
				getTile(x, y).render(screen, this, x, y);
			}
		}
	}

	public void renderEntities(Screen screen, int xOffset, int yOffset) {
		if (xOffset < 0) xOffset = 0;
		if (xOffset > ((width << 3) - screen.width)) xOffset = ((width << 3) - screen.width);
		if (yOffset < 0) yOffset = 0;
		if (yOffset > ((height << 3) - screen.height)) yOffset = ((height << 3) - screen.height);

		List<Entity> rowSprites = new ArrayList<Entity>();

		Comparator<Entity> sorter = new Comparator<Entity>() {
			public int compare(Entity e0, Entity e1) {
				if (e1.y < e0.y) return 1;
				if (e1.y > e0.y) return -1;
				return 0;
			}
		};

		screen.setOffset(xOffset, yOffset);

		for (int y = (yOffset >> 3); y < (yOffset + screen.height >> 3); y++) {
			for (int x = 0; x < width; x++) {
				if (x < 0 || y < 0 || x >= width || y >= height) continue;
				rowSprites.addAll(entitiesInTiles[x + y * width]);
			}
			if (rowSprites.size() > 0) {

				Collections.sort(entities, sorter);
				for (int i = 0; i < entities.size(); i++) {
					entities.get(i).render(screen);
				}
			}
			rowSprites.clear();
		}
	}

	public Tile getTile(int x, int y) {
		if (0 > x || x >= width || 0 > y || y >= height) return Tile.nothing;
		return Tile.tiles[tiles[x + y * width]];
	}

	public void setTile(int x, int y, Tile tile, int dataVal) {
		if (x < 0 || y < 0 || x >= width || y >= height) return;
		tiles[x + y * width] = tile.id;
		data[x + y * width] = (byte) dataVal;
		// image.setRGB(x, y, tile.levelColor);
	}

	public int getData(int x, int y) {
		if (x < 0 || y < 0 || x >= width || y >= height) return 0;
		return data[x + y * width] & 0xff;
	}

	public void setData(int x, int y, int val) {
		if (x < 0 || y < 0 || x >= width || y >= height) return;
		data[x + y * width] = (byte) val;
	}

	public List<Point> getEnemySpawns() {
		return Collections.unmodifiableList(enemySpawns);
	}

	public void add(Entity entity) {
		entity.removed = false;
		entities.add(entity);
		entity.init(this);
		insertEntity(entity.x >> 3, entity.y >> 3, entity);

		if (entity instanceof Player) {
			entity.x = xSpawn;
			entity.y = ySpawn;
		}
	}

	public void remove(Entity entity) {
		entities.remove(entity);
		removeEntity(entity.x >> 3, entity.y >> 3, entity);
	}

	private void insertEntity(int x, int y, Entity e) {
		if (x < 0 || y < 0 || x >= width || y >= height) return;
		entitiesInTiles[x + y * width].add(e);
	}

	private void removeEntity(int x, int y, Entity e) {
		if (x < 0 || y < 0 || x >= width || y >= height) return;
		entitiesInTiles[x + y * width].remove(e);
	}

	public List<Entity> getEntities(int xMin, int yMax, int xMax, int yMin) {
		List<Entity> result = new ArrayList<Entity>();
		int xt0 = (xMin >> 3) - 1;
		int yt0 = (yMax >> 3) - 1;
		int xt1 = (xMax >> 3) + 1;
		int yt1 = (yMin >> 3) + 1;
		for (int y = yt0; y <= yt1; y++) {
			for (int x = xt0; x <= xt1; x++) {
				if (x < 0 || y < 0 || x >= width || y >= height) continue;
				List<Entity> entities = entitiesInTiles[x + y * width];
				for (int i = 0; i < entities.size(); i++) {
					Entity e = entities.get(i);
					if (e.intersects(xMin, yMax, xMax, yMin)) result.add(e);
				}
			}
		}
		return result;
	}
}
