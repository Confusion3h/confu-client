package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.NumberSetting;
import me.eldodebug.confu.util.CombatHooks;
import net.minecraft.sound.SoundEvents;

/** 1.8.9 KillSoundsMod: play a sound when a recently attacked entity dies. */
public final class KillSoundsModule extends Module {

	private final NumberSetting volume = number("volume", "tt:VOLUME", 0.5, 0, 1, 0.05);

	public KillSoundsModule() {
		super("kill_sounds", Category.OTHER, "tt:KILL_SOUNDS", "tt:KILL_SOUNDS_DESCRIPTION");
		CombatHooks.onKill(entity -> {
			if (isEnabled() && mc.player != null) {
				mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, volume.getFloat(), 1F);
			}
		});
	}
}
