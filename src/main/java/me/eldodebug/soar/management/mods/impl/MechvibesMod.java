package me.eldodebug.soar.management.mods.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventTick;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.logger.GlideLogger;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.mods.settings.impl.ComboSetting;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.management.mods.settings.impl.combo.Option;
import me.eldodebug.soar.utils.Multithreading;
import me.eldodebug.soar.utils.RandomUtils;
import me.eldodebug.soar.utils.Sound;
import net.minecraft.util.ResourceLocation;

public class MechvibesMod extends Mod {

	private static final String[] KEY_SAMPLES = {
			"1", "2", "3", "4", "5", "tab", "backspace", "capslock", "enter", "space", "shift"
	};

	private Map<String, Sound> sounds = new HashMap<>();
	private final boolean[] pressedKeys = new boolean[Keyboard.KEYBOARD_SIZE];
	private boolean mouseLeftPressed, mouseRightPressed;
	private String requestedMode;
	private int loadGeneration;

	private BooleanSetting keyboardSetting = new BooleanSetting(TranslateText.KEYBOARD, this, true);
	private ComboSetting keyTypeSetting = new ComboSetting(TranslateText.TYPE, this, TranslateText.NK_CREAM, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.NK_CREAM), new Option(TranslateText.MX_BLUE),
			new Option(TranslateText.MX_SILVER), new Option(TranslateText.RAZER_GREEN),
			new Option(TranslateText.HYPERX_AQUA), new Option(TranslateText.MX_BLACK), new Option(TranslateText.TOPRE_PURPLE))));
	private NumberSetting keyboardVolumeSetting = new NumberSetting(TranslateText.KEYBOARD_VOLUME, this, 0.5, 0.0, 1.0, false);
	
	private BooleanSetting mouseSetting = new BooleanSetting(TranslateText.MOUSE, this, true);
	private NumberSetting mouseVolumeSetting = new NumberSetting(TranslateText.MOUSE_VOLUME, this, 0.5, 0.0, 1.0, false);
	
	public MechvibesMod() {
		super(TranslateText.MECHVIBES, TranslateText.MECHVIBES_DESCRIPTION, ModCategory.OTHER);
	}
	

	@Override
	public void onEnable() {
		super.onEnable();
		if (isToggled()) {
			loadSounds(getKeyboardType());
		}
	}

	@Override
	public void onDisable() {
		loadGeneration++;
		sounds.values().forEach(Sound::close);
		sounds.clear();
		Arrays.fill(pressedKeys, false);
		mouseLeftPressed = mouseRightPressed = false;
		super.onDisable();
	}

	@EventTarget
	public void onTick(EventTick event) {
		String mode = getKeyboardType();
		if (!mode.equals(requestedMode)) {
			loadSounds(mode);
		}
		boolean uiSounds = InternalSettingsMod.getInstance().getSoundsUISetting().isToggled();
		if (Keyboard.isCreated()) {
			for (int key = 1; key < pressedKeys.length; key++) {
				boolean down = Keyboard.isKeyDown(key);
				if (down && !pressedKeys[key] && uiSounds && keyboardSetting.isToggled()) {
					play(keySample(key), keyboardVolumeSetting.getValueFloat());
				}
				pressedKeys[key] = down;
			}
		}
		if (Mouse.isCreated()) {
			boolean left = Mouse.isButtonDown(0);
			boolean right = Mouse.isButtonDown(1);
			if (uiSounds && mouseSetting.isToggled()) {
				if (left && !mouseLeftPressed) {
					play("mouse-left", mouseVolumeSetting.getValueFloat());
				}
				if (right && !mouseRightPressed) {
					play("mouse-right", mouseVolumeSetting.getValueFloat());
				}
			}
			mouseLeftPressed = left;
			mouseRightPressed = right;
		}
	}

	private void play(String sample, float volume) {
		Sound sound = sounds.get(sample);
		if (sound != null) {
			sound.setVolume(volume);
			sound.play();
		}
	}

	private void loadSounds(String mode) {
		requestedMode = mode;
		int generation = ++loadGeneration;
		Multithreading.runAsync(() -> {
			Map<String, Sound> loaded = new HashMap<>();
			try {
				for (String sample : KEY_SAMPLES) {
					loadSample(loaded, sample, mode + "/" + sample);
				}
				loadSample(loaded, "mouse-left", "mouse");
				loadSample(loaded, "mouse-right", "mouse");
			} catch (Exception e) {
				loaded.values().forEach(Sound::close);
				GlideLogger.warn("Could not load Mechvibes sound pack " + mode + ": " + e);
				return;
			}
			mc.addScheduledTask(() -> {
				if (generation == loadGeneration && isToggled()) {
					sounds.values().forEach(Sound::close);
					sounds = loaded;
				} else {
					loaded.values().forEach(Sound::close);
				}
			});
		});
	}

	private void loadSample(Map<String, Sound> destination, String name, String path) throws Exception {
		Sound sound = new Sound();
		sound.loadClip(new ResourceLocation("soar/mechvibes/" + path + ".wav"));
		destination.put(name, sound);
	}

	private static String keySample(int key) {
		switch (key) {
			case Keyboard.KEY_TAB: return "tab";
			case Keyboard.KEY_BACK: return "backspace";
			case Keyboard.KEY_CAPITAL: return "capslock";
			case Keyboard.KEY_RETURN: return "enter";
			case Keyboard.KEY_SPACE: return "space";
			case Keyboard.KEY_LSHIFT:
			case Keyboard.KEY_RSHIFT: return "shift";
			default: return String.valueOf(RandomUtils.getRandomInt(1, 5));
		}
	}

	private String getKeyboardType() {
		switch (keyTypeSetting.getOption().getTranslate()) {
			case MX_BLUE: return "mx_blue";
			case MX_SILVER: return "mx_silver";
			case RAZER_GREEN: return "razer_green";
			case HYPERX_AQUA: return "hyperX_aqua";
			case MX_BLACK: return "mx_black";
			case TOPRE_PURPLE: return "topre_purple";
			default: return "nk_cream";
		}
	}
}
