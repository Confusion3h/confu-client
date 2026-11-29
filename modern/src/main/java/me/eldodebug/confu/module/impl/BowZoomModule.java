package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.NumberSetting;
import net.minecraft.item.Items;

/** 1.8.9 BowZoomMod. */
public final class BowZoomModule extends Module {

	private final NumberSetting factor = number("factor", "tt:FACTOR", 5, 1, 15, 1);

	public BowZoomModule() {
		super("bow_zoom", Category.PLAYER, "tt:BOW_ZOOM", "tt:BOW_ZOOM_DESCRIPTION");
	}

	public float fovMultiplier() {
		if (!isEnabled() || mc.player == null) {
			return 1F;
		}
		if (!(mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.BOW))) {
			return 1F;
		}
		int duration = Math.min(mc.player.getItemUseTime(), 20);
		float draw = duration / 20F;
		float strength = factor.getFloat();
		// Preserve the legacy range through its default and taper stronger values before the FOV reaches zero.
		float zoom = strength <= 5F ? 0.15F * strength : 0.75F + 0.02F * (strength - 5F);
		return Math.max(0.05F, 1F - draw * draw * zoom);
	}
}
