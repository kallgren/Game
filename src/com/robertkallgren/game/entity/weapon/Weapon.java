package com.robertkallgren.game.entity.weapon;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.level.Level;

public abstract class Weapon {

	public static Weapon[] weapons = new Weapon[256];
	public static Weapon pistol = new Pistol();
	public static Weapon firegun = new Firegun();
	public static Weapon bazooka = new Bazooka();
	public static Weapon bouncegun = new Bouncegun();

	public final String name;
	public final byte id;
	private static byte idIndex = 0;
	public final int cooldown;

	public Weapon(String name, int cooldown) {
		this.name = name;
		this.cooldown = cooldown;
		weapons[id = idIndex++] = this;
	}

	public abstract void use(Level level, Mob mob, int targetX, int targetY);

}
