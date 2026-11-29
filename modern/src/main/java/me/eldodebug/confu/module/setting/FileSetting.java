package me.eldodebug.confu.module.setting;

import java.io.File;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** 1.8.9 ImageSetting / SoundSetting: a picked file, stored as its absolute path ("" = none). */
public final class FileSetting extends Setting<String> {

	public FileSetting(String key, String nameKey) {
		super(key, nameKey, "");
	}

	public File file() {
		String path = get();
		return path == null || path.isEmpty() ? null : new File(path);
	}

	public void setFile(File file) {
		set(file == null ? "" : file.getAbsolutePath());
	}

	@Override
	public void write(JsonObject json) {
		json.addProperty(key(), value);
	}

	@Override
	public void read(JsonObject json) {
		JsonElement element = json.get(key());
		if (element != null && element.isJsonPrimitive()) {
			set(element.getAsString());
		}
	}
}
