package com.robertkallgren.game.sound;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/**
 * Streams a simple bytebeat/bitbeat pattern directly to the audio device so we
 * don't have to ship a pre-rendered track.
 */
public class BitbeatMusic implements Runnable {

	private static final int SAMPLE_RATE = 11025;
	private static final int BUFFER_SIZE = 1024;

	private Thread thread;
	private volatile boolean running;
	private volatile boolean muted;
	private SourceDataLine line;
	private int time;

	public synchronized void start() {
		if (thread != null) return;
		running = true;
		thread = new Thread(this, "BitbeatMusic");
		thread.setDaemon(true);
		thread.start();
	}

	public synchronized void stop() {
		running = false;
		if (thread != null) {
			thread.interrupt();
			try {
				thread.join();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			thread = null;
		}
	}

	public void setMuted(boolean muted) {
		this.muted = muted;
		if (muted && line != null) line.flush();
	}

	public void run() {
		AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
		try {
			line = AudioSystem.getSourceDataLine(format);
			line.open(format, SAMPLE_RATE);
			line.start();
			byte[] buffer = new byte[BUFFER_SIZE];
			while (running) {
				if (muted) {
					try {
						Thread.sleep(10);
					} catch (InterruptedException e) {
						Thread.currentThread().interrupt();
						break;
					}
					continue;
				}

				for (int i = 0; i < buffer.length; i++) {
					buffer[i] = computeSample();
				}
				line.write(buffer, 0, buffer.length);
			}
		} catch (LineUnavailableException e) {
			e.printStackTrace();
		} finally {
			if (line != null) {
				line.stop();
				line.flush();
				line.close();
				line = null;
			}
		}
	}

	private byte computeSample() {
		int value = (time * ((time >> 5) | (time >> 8)));
		value = (value >> 3) & 0xFF;
		time++;
		return (byte) ((value - 128) / 4);
	}
}
