package com.robertkallgren.game.entity.weapon;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.entity.projectile.Rocket;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.sound.Sound;

public class Bazooka extends Weapon {

	public Bazooka() {
		super("Bazooka", 60);
	}

	public void use(Level level, Mob mob, int targetX, int targetY) {
		Sound.bazooka.play2d(mob.x, mob.y);
		level.add(new Rocket(level, mob, mob.x, mob.y - 6, targetX, targetY));
	}

}
