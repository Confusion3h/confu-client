package me.eldodebug.soar.utils;

import java.io.BufferedInputStream;
import java.io.File;
import java.net.URL;

import javax.sound.sampled.*;

import me.eldodebug.soar.management.mods.impl.InternalSettingsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

public class Sound {

	private Clip clip;
	private float volume = 1;

	public void loadClip(ResourceLocation location) throws Exception {
		try (BufferedInputStream input = new BufferedInputStream(Minecraft.getMinecraft().getResourceManager()
				.getResource(location).getInputStream());
			 AudioInputStream audio = AudioSystem.getAudioInputStream(input)) {
			openClip(audio);
		}
	}

	public void loadClip(File file) throws Exception {
		try (AudioInputStream audio = AudioSystem.getAudioInputStream(file)) {
			openClip(audio);
		}
	}

	private void openClip(AudioInputStream audio) throws Exception {
		Clip replacement = AudioSystem.getClip();
		try {
			replacement.open(audio);
		} catch (Exception e) {
			replacement.close();
			throw e;
		}
		close();
		clip = replacement;
		setVolume(volume);
	}

	public void close() {
		if (clip != null) {
			clip.close();
			clip = null;
		}
	}

	public void play() {
		if (clip != null && volume > 0) {
			clip.stop();
			clip.setFramePosition(0);
			clip.start();
		}
	}

	public void setVolume(float volume) {
		this.volume = volume;
		if (clip == null) {
			return;
		}
		if (volume <= 0) {
			clip.stop();
		}
		if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
			FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
			float decibels = volume > 0 ? (float) (20 * Math.log10(volume)) : gain.getMinimum();
			gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
		}
	}

	public static void play(String location, boolean uiSound) {
		if(uiSound && !InternalSettingsMod.getInstance().getSoundsUISetting().isToggled()) return;
		URL diskPath = Sound.class.getClassLoader().getResource("assets/minecraft/" + location);
		if (diskPath != null) {
			try {
				Clip clip = AudioSystem.getClip();
				AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(diskPath);
				clip.open(audioInputStream);
				clip.start();

				clip.addLineListener(event -> {
					if (event.getType() == LineEvent.Type.STOP) {
						clip.close();
						try { audioInputStream.close(); } catch (Exception ignored) {}
					}
				});
			} catch (Exception ignored) {}
		}
	}
}
