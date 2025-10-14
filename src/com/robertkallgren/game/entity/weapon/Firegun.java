package com.robertkallgren.game.entity.weapon;

import com.robertkallgren.game.entity.Mob;
import com.robertkallgren.game.entity.projectile.FireSlug;
import com.robertkallgren.game.level.Level;
import com.robertkallgren.game.sound.Sound;

public class Firegun extends Weapon {

	public Firegun() {
		super("Firegun", 5);
	}

	public void use(Level level, Mob mob, int targetX, int targetY) {
		Sound.firegun.play2d(mob.x, mob.y);
		level.add(new FireSlug(level, mob, mob.x, mob.y - 6, targetX, targetY));
	}

}
