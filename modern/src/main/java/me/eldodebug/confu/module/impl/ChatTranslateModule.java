package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import com.google.gson.JsonObject;
import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.setting.ComboSetting;

/** 1.8.9 ChatTranslateMod: click-to-translate icon and translated outgoing chat. */
public final class ChatTranslateModule extends Module {

	private static boolean suppressIcon;

	private final ComboSetting language = combo("language", "tt:LANGUAGE", "japanese", "japanese", "english", "chinese", "polish");

	public ChatTranslateModule() {
		super("chat_translate", Category.OTHER, "tt:CHAT_TRANSLATE", "tt:CHAT_TRANSLATE_DESCRIPTION");
	}

	public String language() {
		return language.get();
	}

	/** 1.8.9's GuiChat "Translate: On/Off" state, toggled in the chat screen. */
	private boolean outgoing;
	private String target = "ja";
	private int generation;

	public int generation() {
		return generation;
	}

	@Override
	protected void onDisable() {
		generation++;
	}

	@Override
	public void read(JsonObject json) {
		var enabled = json.get("outgoing");
		outgoing = enabled != null && enabled.isJsonPrimitive()
				&& enabled.getAsJsonPrimitive().isBoolean() && enabled.getAsBoolean();
		var selected = json.get("target");
		if (selected != null && selected.isJsonPrimitive()) {
			target = switch (selected.getAsString()) {
				case "en", "zh-Hant", "zh-Hans" -> selected.getAsString();
				default -> "ja";
			};
		}
		super.read(json);
	}

	@Override
	public void write(JsonObject json) {
		super.write(json);
		json.addProperty("outgoing", outgoing);
		json.addProperty("target", target);
	}

	public boolean outgoing() {
		return isEnabled() && outgoing;
	}

	public void toggleOutgoing() {
		outgoing = !outgoing;
		generation++;
		ConfuClient.get().saveConfig();
	}

	public String targetLanguage() {
		return target;
	}

	public void cycleTargetLanguage() {
		switch (target) {
			case "ja" -> target = "en";
			case "en" -> target = "zh-Hant";
			case "zh-Hant" -> target = "zh-Hans";
			default -> target = "ja";
		}
		ConfuClient.get().saveConfig();
	}

	public static boolean iconSuppressed() {
		return suppressIcon;
	}

	public static void setIconSuppressed(boolean value) {
		suppressIcon = value;
	}
}
