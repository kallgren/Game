package com.robertkallgren.game.entity.weapon;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.entity.projectile.Bouncer;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.sound.Sound;

public class Bouncegun extends Weapon {

	public Bouncegun() {
		super("Bouncegun", 3);
	}

	public void use(Level level, Mob mob, int targetX, int targetY) {
		Sound.bouncegun.play2d(mob.x, mob.y);
		level.add(new Bouncer(level, mob, mob.x, mob.y - 6, targetX, targetY));
	}

}