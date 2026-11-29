package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.util.Keys;

/** 1.8.9 ToggleSneakMod. */
public final class ToggleSneakModule extends Module {

	private boolean toggle;
	private boolean wasDown;
	private net.minecraft.client.network.ClientPlayerEntity player;

	public ToggleSneakModule() {
		super("toggle_sneak", Category.PLAYER, "tt:TOGGLE_SNEAK", "tt:TOGGLE_SNEAK_DESCRIPTION");
	}

	@Override
	protected void onEnable() {
		player = mc.player;
		wasDown = Keys.isDown(mc.options.sneakKey);
	}

	@Override
	protected void onDisable() {
		toggle = false;
		wasDown = false;
		mc.options.sneakKey.setPressed(mc.currentScreen == null && Keys.isDown(mc.options.sneakKey));
		player = null;
		wasDown = false;
	}

	@Override
	public void onTick() {
		boolean down = Keys.isDown(mc.options.sneakKey);
		if (player != mc.player) {
			onDisable();
			player = mc.player;
			wasDown = down;
		}
		if (player == null || mc.currentScreen != null) {
			wasDown = down;
			return;
		}
		if (down && !wasDown) {
			toggle = !toggle;
		}
		wasDown = down;
		if (mc.currentScreen != null) {
			mc.options.sneakKey.setPressed(false);
		} else {
			mc.options.sneakKey.setPressed(toggle);
		}
	}
}
