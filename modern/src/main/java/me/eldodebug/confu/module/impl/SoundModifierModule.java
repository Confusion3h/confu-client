package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.NumberSetting;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

/** 1.8.9 SoundModifierMod: per-group volume (note blocks, TNT, portals, steps, mobs, records, fireworks). */
public final class SoundModifierModule extends Module {

	private final NumberSetting note = number("note", "tt:NOTE", 100, 0, 100, 1);
	private final NumberSetting tnt = number("tnt", "tt:TNT", 100, 0, 100, 1);
	private final NumberSetting portal = number("portal", "tt:PORTAL", 100, 0, 100, 1);
	private final NumberSetting step = number("step", "tt:STEP", 100, 0, 100, 1);
	private final NumberSetting mobs = number("mobs", "tt:MOBS", 100, 0, 100, 1);
	private final NumberSetting records = number("records", "tt:RECORDS", 100, 0, 100, 1);
	private final NumberSetting fireworks = number("fireworks", "tt:FIREWORKS", 100, 0, 100, 1);

	public SoundModifierModule() {
		super("sound_modifier", Category.OTHER, "tt:SOUND_MODIFIER", "tt:SOUND_MODIFIER_DESCRIPTION");
	}

	public static SoundModifierModule get() {
		ConfuClient client = ConfuClient.get();
		return client == null || client.modules() == null ? null : client.modules().get(SoundModifierModule.class);
	}

	/** Volume multiplier for a sound id (1.20.1 names of the 1.8.9 groups). */
	public float multiplier(Identifier id, SoundCategory category) {
		if (!isEnabled() || id == null) {
			return 1F;
		}
		String path = id.getPath();
		if (path.startsWith("entity.firework_rocket")) return fireworks.getFloat() / 100F;
		if (path.startsWith("music_disc") || category == SoundCategory.RECORDS) return records.getFloat() / 100F;
		if (path.endsWith(".step")) return step.getFloat() / 100F;
		if (path.startsWith("block.note_block")) return note.getFloat() / 100F;
		if (path.equals("entity.tnt.primed") || path.equals("entity.generic.explode") || path.equals("entity.creeper.primed")) return tnt.getFloat() / 100F;
		if (path.startsWith("block.portal")) return portal.getFloat() / 100F;
		if (category == SoundCategory.HOSTILE || category == SoundCategory.NEUTRAL) return mobs.getFloat() / 100F;
		return 1F;
	}
}
