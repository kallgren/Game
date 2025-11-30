package com.robertkallgren.game.sound;

import java.applet.Applet;
import java.applet.AudioClip;

import com.robertkallgren.game.Game;

public class Sound {

	public static final Sound hit = new Sound("/Sound/hit.wav");
	public static final Sound click = new Sound("/Sound/click.wav");
	public static final Sound select = new Sound("/Sound/select.wav");
	public static final Sound hurt = new Sound("/Sound/hurt3.wav");
	public static final Sound die = new Sound("/Sound/die.wav");
	public static final Sound pickup = new Sound("/Sound/pickup.wav");
	public static final Sound lol = new Sound("/Sound/lol.wav");
	public static final Sound teleport = new Sound("/Sound/teleport.wav");
	public static final Sound pistol = new Sound("/Sound/pistol.wav");
	public static final Sound firegun = new Sound("/Sound/firegun.wav");
	public static final Sound burn = new Sound("/Sound/burn.wav");
	public static final Sound bazooka = new Sound("/Sound/bazooka.wav");
	public static final Sound explosion = new Sound("/Sound/explosion.wav");
	public static final Sound bouncegun = new Sound("/Sound/bouncegun.wav");
	public static final Sound bounce = new Sound("/Sound/bounce.wav");
	public static final Sound mobdeath = new Sound("/Sound/mobdeath.wav");
	public static final Sound frienddeath = new Sound("/Sound/frienddeath.wav");
	public static final Sound wallhit = new Sound("/Sound/wallhit.wav");
	public static final Sound scary = new Sound("/Sound/scary.wav");
	public static final Sound scary2 = new Sound("/Sound/scary2.wav");

	private AudioClip sound;

	private Sound(String name) {
		try {
			sound = Applet.newAudioClip(Sound.class.getResource(name));
		} catch (Throwable e) {
			e.printStackTrace();
		}
	}

	public void play() {
		if (!Game.mute) {
			try {
				new Thread() {
					public void run() {
						sound.play();
					}
				}.start();
			} catch (Throwable e) {
				e.printStackTrace();
			}
		}
	}

	public void play2d(int x, int y) {
		if (!Game.mute) {
			if (Game.screen.xOffset < x && x < Game.screen.xOffset + Game.screen.width && Game.screen.yOffset < y && y < Game.screen.yOffset + Game.screen.height) {
				try {
					new Thread() {
						public void run() {
							sound.play();
						}
					}.start();
				} catch (Throwable e) {
					e.printStackTrace();
				}
			}
		}
	}

	public void stop() {
		sound.stop();
	}

}
