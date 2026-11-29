package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.hud.SimpleNvgHudModule;
import me.eldodebug.confu.module.setting.BooleanSetting;
import me.eldodebug.confu.util.CombatHooks;
import me.eldodebug.soar.management.nanovg.font.LegacyIcon;

/** 1.8.9 ComboCounterMod. */
public final class ComboCounterModule extends SimpleNvgHudModule {

	private final BooleanSetting icon = bool("icon", "tt:ICON", true);
	private long hitTime = -1;
	private int combo;
	private net.minecraft.client.world.ClientWorld world;

	public ComboCounterModule() {
		super("combo_counter", "tt:COMBO_COUNTER", "tt:COMBO_COUNTER_DESCRIPTION", 0.15F, 0.34F);
		CombatHooks.onDamage((entity, source) -> {
			if (!isEnabled() || mc.player == null) {
				return;
			}
			checkWorld();
			if (entity == mc.player) {
				combo = 0;
			} else if (source.getAttacker() == mc.player && source.getSource() == mc.player
					&& entity instanceof net.minecraft.entity.LivingEntity) {
				combo++;
				hitTime = System.currentTimeMillis();
			}
		});
	}

	@Override
	public void onTick() {
		checkWorld();
		if (hitTime >= 0 && System.currentTimeMillis() - hitTime > 2000) {
			combo = 0;
		}
	}

	private void checkWorld() {
		if (world != mc.world) {
			world = mc.world;
			onDisable();
		}
	}

	@Override
	protected void onDisable() {
		combo = 0;
		hitTime = -1;
	}

	@Override
	public String getText() {
		return combo == 0 ? "No Combo" : combo + " Combo";
	}

	@Override
	public String getIcon() {
		return icon.enabled() ? LegacyIcon.BAR_CHERT : null;
	}
}
