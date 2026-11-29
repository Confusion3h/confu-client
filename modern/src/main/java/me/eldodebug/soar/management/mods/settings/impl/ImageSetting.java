package me.eldodebug.soar.management.mods.settings.impl;

import java.io.File;

import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.settings.Setting;

/** 1.8.9 ImageSetting over a 1.20.1 FileSetting. */
public class ImageSetting extends Setting {

	private final me.eldodebug.confu.module.setting.FileSetting raw;

	public ImageSetting(Mod parent, me.eldodebug.confu.module.setting.FileSetting raw) {
		super(parent, raw);
		this.raw = raw;
	}

	public File getImage() {
		return raw.file();
	}

	public void setImage(File image) {
		raw.setFile(image);
		changed();
	}
}
