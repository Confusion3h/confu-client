package me.eldodebug.confu.module.impl;

import java.util.ArrayList;
import java.util.List;

import me.eldodebug.confu.hud.NvgHudModule;
import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.setting.NumberSetting;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundInstanceListener;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** 1.8.9 SoundSubtitlesMod: the last sounds with their subtitle and a direction arrow, each shown for 3 seconds. */
public final class SoundSubtitlesModule extends NvgHudModule implements SoundInstanceListener {

	private static final long LIFETIME_MS = 3000L;
	private static final int WIDTH = 120;
	private static final int ROW = 16;

	private final NumberSetting max = number("max", "tt:MAX", 3, 1, 10, 1);
	private final List<Entry> entries = new ArrayList<>();
	private boolean listening;

	private record Entry(String text, Vec3d pos, long time) {
	}

	public SoundSubtitlesModule() {
		super("sound_subtitles", Category.HUD, "tt:SOUND_SUBTITLES", "tt:SOUND_SUBTITLES_DESCRIPTION", 0.02F, 0.80F);
	}

	@Override
	protected void onEnable() {
		entries.clear();
		if (!listening && mc.getSoundManager() != null) {
			mc.getSoundManager().registerListener(this);
			listening = true;
		}
	}

	@Override
	protected void onDisable() {
		if (listening && mc.getSoundManager() != null) {
			mc.getSoundManager().unregisterListener(this);
		}
		listening = false;
		entries.clear();
	}

	@Override
	public void onSoundPlayed(SoundInstance sound, WeightedSoundSet soundSet) {
		if (!isEnabled() || soundSet == null) {
			return;
		}
		Text subtitle = soundSet.getSubtitle();
		if (subtitle == null) {
			return;
		}
		String text = subtitle.getString();
		Vec3d pos = new Vec3d(sound.getX(), sound.getY(), sound.getZ());
		entries.removeIf(e -> e.text.equals(text));
		entries.add(0, new Entry(text, pos, System.currentTimeMillis()));
		while (entries.size() > max.getInt()) {
			entries.remove(entries.size() - 1);
		}
	}

	@Override
	protected void drawNanoVG() {
		long now = System.currentTimeMillis();
		entries.removeIf(e -> now - e.time > LIFETIME_MS);
		List<Entry> show = entries;
		if (show.isEmpty() && isEditing()) {
			show = List.of(new Entry("Footsteps", null, now), new Entry("Zombie groans", null, now), new Entry("Chest opens", null, now));
		}
		int rows = Math.max(show.size(), isEditing() ? 3 : 0);
		this.setWidth(WIDTH);
		this.setHeight(Math.max(ROW, rows * ROW));
		if (show.isEmpty()) {
			return;
		}
		this.drawBackground(WIDTH, show.size() * ROW);
		float y = 4;
		for (Entry e : show) {
			this.drawCenteredText(e.text, WIDTH / 2F, y, 8, getHudFont(1));
			String arrow = arrow(e.pos);
			if (!arrow.isEmpty()) {
				this.drawText(arrow, arrow.equals("<") ? 4 : WIDTH - 9, y, 8, getHudFont(1));
			}
			y += ROW;
		}
	}

	/** "<" or ">" when the sound is clearly to one side of the camera, as on 1.8.9. */
	private String arrow(Vec3d pos) {
		if (pos == null || mc.player == null) {
			return "";
		}
		Vec3d eye = mc.player.getCameraPosVec(1F);
		Vec3d to = pos.subtract(eye).normalize();
		float yaw = mc.player.getYaw() * MathHelper.RADIANS_PER_DEGREE;
		Vec3d right = new Vec3d(-MathHelper.cos(yaw), 0, -MathHelper.sin(yaw));
		double side = to.dotProduct(right);
		if (side > 0.5) return ">";
		if (side < -0.5) return "<";
		return "";
	}
}
