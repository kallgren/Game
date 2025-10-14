package com.robertkallgren.game.entity.weapon;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.entity.projectile.Bullet;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.sound.Sound;

public class Pistol extends Weapon {

	public Pistol() {
		super("Pistol", 10);
	}

	public void use(Level level, Mob mob, int targetX, int targetY) {
		Sound.pistol.play2d(mob.x, mob.y);
		level.add(new Bullet(level, mob, mob.x, mob.y - 6, targetX, targetY));
	}

}
