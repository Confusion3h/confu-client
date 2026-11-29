package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;

/** 1.8.9 DamageTiltMod: derives directional hurt tilt from the incoming knockback. */
public final class DamageTiltModule extends Module {

	public DamageTiltModule() {
		super("damage_tilt", Category.PLAYER, "tt:DAMAGE_TILT", "tt:DAMAGE_TILT_DESCRIPTION");
	}
}
