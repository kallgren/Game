package com.robertkallgren.game.level.tile;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.gfx.Screen;
import com.robertkallgren.game.level.Level;

public abstract class Tile {
	public static Tile[] tiles = new Tile[256];
	public static Tile nothing = new VoidTile();
	public static Tile grass = new GrassTile();
	public static Tile stone = new StoneTile();
	public static Tile dirt = new DirtTile();
	public static Tile sand = new SandTile();
	public static Tile snow = new SnowTile();
	public static Tile deepWater = new WaterTile(true);
	public static Tile shallowWater = new WaterTile(false);
	public static Tile plant = new PlantTile();
	public static Tile flower = new FlowerTile();
	public static Tile bush = new BushTile();
	public static Tile stoneFloor = new StoneFloorTile();
	public static Tile stoneWall = new StoneWallTile();
	public static Tile lava = new LavaTile();
	public static Tile fire = new FireTile();
	public static Tile teleporter = new TeleportTile();
	public static Tile bridge = new BridgeTile();

	public final String name;
	public final byte id;
	public int tile;
	public int color;
	public final boolean solid;
	public final boolean emitter;
	public final int levelColor;
	private static byte idIndex = 0;

	public Tile(String name, boolean solid, boolean emitter, int levelColor) {
		this.name = name;
		this.solid = solid;
		this.emitter = emitter;
		this.levelColor = levelColor;
		tiles[id = idIndex++] = this;
	}

	public void stepOn(Level level, int x, int y, Mob mob) {
	}

	public void interact(Level level, int x, int y, Mob mob) {
	}

	public abstract void tick(Level level, int x, int y);

	public abstract void render(Screen screen, Level level, int x, int y);

}
