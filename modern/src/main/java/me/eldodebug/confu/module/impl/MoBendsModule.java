package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.impl.mobends.data.Data_Player;
import me.eldodebug.confu.module.setting.BooleanSetting;
import me.eldodebug.confu.module.setting.ColorSetting;
import net.minecraft.entity.Entity;

/** 1.8.9 MoBendsMod: bending player animations (ported model + animations) with the sword trail colour settings. */
public final class MoBendsModule extends Module {

	private static MoBendsModule instance;

	private final BooleanSetting customColor = bool("custom_color", "tt:CUSTOM_COLOR", false);
	private final ColorSetting color = color("color", "tt:COLOR", 0xFFFF0000, false);

	public MoBendsModule() {
		super("mo_bends", Category.PLAYER, "tt:MO_BENDS", "tt:MO_BENDS_DESCRIPTION");
		instance = this;
	}

	public static boolean active() {
		return instance != null && instance.isEnabled();
	}

	/** Trail colour: custom colour when enabled, otherwise white (1.8.9 SwordTrail). */
	public static int trailRgb() {
		if (instance != null && instance.customColor.get()) {
			return instance.color.get() & 0xFFFFFF;
		}
		return 0xFFFFFF;
	}

	@Override
	protected void onEnable() {
		disable(Skin3DModule.class);
		disable(WaveyCapesModule.class);
		disable(FemaleGenderModule.class);
		Data_Player.dataList.clear();
	}

	@Override
	protected void onDisable() {
		Data_Player.dataList.clear();
	}

	private static void disable(Class<? extends Module> type) {
		Module m = ConfuClient.get().modules().get(type);
		if (m != null && m.isEnabled()) {
			m.setEnabled(false);
		}
	}

	/** 1.8.9 onTick: per-tick motion from position deltas; drop data of entities that left the world. */
	@Override
	public void onTick() {
		if (mc.world == null) {
			Data_Player.dataList.clear();
			return;
		}
		Data_Player.dataList.removeIf(data -> {
			Entity entity = mc.world.getEntityById(data.entityID);
			if (entity == null) {
				return true;
			}
			data.motion_prev.set(data.motion);
			data.motion.set((float) entity.getX() - data.position.x, (float) entity.getY() - data.position.y,
					(float) entity.getZ() - data.position.z);
			data.position.set((float) entity.getX(), (float) entity.getY(), (float) entity.getZ());
			return false;
		});
	}

	/** 1.8.9 onPreRenderTick. */
	public static void preRender(float partialTicks) {
		if (!active() || instance.mc.world == null) {
			return;
		}
		for (int i = 0; i < Data_Player.dataList.size(); i++) {
			Data_Player.dataList.get(i).update(partialTicks);
		}
	}
}
