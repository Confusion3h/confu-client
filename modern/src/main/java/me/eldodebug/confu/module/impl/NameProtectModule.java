package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.ComboSetting;

/** 1.8.9 NameProtectMod: replace own username in rendered text. */
public final class NameProtectModule extends Module {

	private final ComboSetting name = combo("name", "tt:NAME", "You", "You", "Player", "Hidden");

	public NameProtectModule() {
		super("name_protect", Category.PLAYER, "tt:NAME_PROTECT", "tt:NAME_PROTECT_DESCRIPTION");
	}

	public static NameProtectModule get() {
		me.eldodebug.confu.ConfuClient client = me.eldodebug.confu.ConfuClient.get();
		return client == null || client.modules() == null ? null : client.modules().get(NameProtectModule.class);
	}

	public String protect(String text) {
		if (!isEnabled() || mc.getSession() == null || text == null) {
			return text;
		}
		String user = mc.getSession().getUsername();
		if (user == null || user.isEmpty() || !text.contains(user)) {
			return text;
		}
		return text.replace(user, name.get());
	}

	/** Same replacement for styled text: the replaced name keeps the style of the name's first character. */
	public net.minecraft.text.OrderedText protect(net.minecraft.text.OrderedText text) {
		if (!isEnabled() || mc.getSession() == null || text == null) {
			return text;
		}
		String user = mc.getSession().getUsername();
		if (user == null || user.isEmpty()) {
			return text;
		}
		StringBuilder plain = new StringBuilder();
		java.util.List<net.minecraft.text.Style> styles = new java.util.ArrayList<>();
		text.accept((index, style, codePoint) -> {
			int start = plain.length();
			plain.appendCodePoint(codePoint);
			for (int i = start; i < plain.length(); i++) {
				styles.add(style);
			}
			return true;
		});
		String raw = plain.toString();
		if (!raw.contains(user)) {
			return text;
		}
		String replacement = name.get();
		return visitor -> {
			int i = 0;
			int out = 0;
			while (i < raw.length()) {
				if (raw.startsWith(user, i)) {
					net.minecraft.text.Style style = styles.get(i);
					for (int j = 0; j < replacement.length(); ) {
						int cp = replacement.codePointAt(j);
						if (!visitor.accept(out++, style, cp)) {
							return false;
						}
						j += Character.charCount(cp);
					}
					i += user.length();
				} else {
					int cp = raw.codePointAt(i);
					if (!visitor.accept(out++, styles.get(i), cp)) {
						return false;
					}
					i += Character.charCount(cp);
				}
			}
			return true;
		};
	}
}
