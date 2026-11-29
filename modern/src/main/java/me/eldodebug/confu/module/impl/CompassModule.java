package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.hud.SimpleNvgHudModule;
import me.eldodebug.confu.module.setting.BooleanSetting;
import me.eldodebug.confu.module.setting.ComboSetting;
import me.eldodebug.confu.module.setting.NumberSetting;
import me.eldodebug.soar.management.nanovg.font.LegacyIcon;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.nanovg.NanoVG;

/** 1.8.9 CompassMod (simple direction + fancy strip). */
public final class CompassModule extends SimpleNvgHudModule {

	private final ComboSetting design = combo("design", "tt:DESIGN", "simple", "simple", "fancy");
	private final BooleanSetting icon = bool("icon", "tt:ICON", true);
	private final NumberSetting widthSetting = number("width", "tt:WIDTH", 180, 50, 450, 1);

	public CompassModule() {
		super("compass", "tt:COMPASS", "tt:COMPASS_DESCRIPTION", 0.30F, 0.34F);
	}

	@Override
	protected boolean visible() {
		return mc.player != null;
	}

	@Override
	protected void drawNanoVG() {
		if (mc.player == null || design.get().equals("simple")) {
			drawSimple();
			return;
		}
		int width = widthSetting.getInt();
		int base = (int) MathHelper.wrapDegrees(mc.player.getYaw()) * -1 - 360;
		float half = width / 2F;
		this.drawBackground(width, 29);
		NanoVGManager nvg = nvg();
		nvg.save();
		// 1.8.9 wraps the strip in a stencil of the HUD bounds; scissor does the same here.
		nvg.scissor(getX(), getY(), width * getScale(), 29 * getScale());
		renderMarker(getX() + half * getScale(), getY() + 2.5F * getScale());
		String[] cardinal = {"S", "W", "N", "E"};
		String[] ordinal = {"SW", "NW", "NE", "SE"};
		String[][] degrees = {{"15", "105", "195", "285"}, {"30", "120", "210", "300"},
				{"60", "150", "240", "330"}, {"75", "165", "255", "345"}};
		float[] degreeOffsets = {13F, 27F, 60.5F, 74.5F};
		for (int i = 0; i <= 2; i++) {
			for (int q = 0; q < 4; q++) {
				int a = base + i * 360 + q * 90;
				this.drawRect(half + a - 2F, 8, 0.8F, 9, getFontColor());
				this.drawRect(half + a + 12F, 8, 0.8F, 6, getFontColor());
				this.drawRect(half + a + 26F, 8, 0.8F, 6, getFontColor());
				this.drawRect(half + a - 16F, 8, 0.8F, 6, getFontColor());
				this.drawRect(half + a - 30F, 8, 0.8F, 6, getFontColor());
				this.drawCenteredText(cardinal[q], half + a - 1.5F, 19, 8.5F, getHudFont(2));
				this.drawCenteredText(ordinal[q], half + a + 43F, 8.5F, 6.8F, getHudFont(1));
				for (int d = 0; d < 4; d++) {
					this.drawCenteredText(degrees[d][q], half + a + degreeOffsets[d], 17, 5.4F, getHudFont(1));
				}
			}
		}
		nvg.restore();
		this.setWidth(width);
		this.setHeight(29);
	}

	private void renderMarker(float x, float y) {
		long vg = nvg().getContext();
		float scale = getScale();
		NanoVG.nvgBeginPath(vg);
		NanoVG.nvgMoveTo(vg, x, y + 4 * scale);
		NanoVG.nvgLineTo(vg, x + 4 * scale, y);
		NanoVG.nvgLineTo(vg, x - 4 * scale, y);
		NanoVG.nvgClosePath(vg);
		NanoVG.nvgFillColor(vg, nvg().getColor(getFontColor()));
		NanoVG.nvgFill(vg);
	}

	@Override
	public String getText() {
		if (mc.player == null) {
			return "Direction: N";
		}
		String s = "Direction: ";
		double rotation = (mc.player.getHeadYaw() - 90) % 360;
		if (rotation < 0) {
			rotation += 360.0;
		}
		if (0 <= rotation && rotation < 22.5) {
			return s + "W";
		} else if (22.5 <= rotation && rotation < 67.5) {
			return s + "NW";
		} else if (67.5 <= rotation && rotation < 112.5) {
			return s + "N";
		} else if (112.5 <= rotation && rotation < 157.5) {
			return s + "NE";
		} else if (157.5 <= rotation && rotation < 202.5) {
			return s + "E";
		} else if (202.5 <= rotation && rotation < 247.5) {
			return s + "SE";
		} else if (247.5 <= rotation && rotation < 292.5) {
			return s + "S";
		} else if (292.5 <= rotation && rotation < 337.5) {
			return s + "SW";
		} else if (337.5 <= rotation && rotation < 360.0) {
			return s + "W";
		}
		return s + "Error";
	}

	@Override
	public String getIcon() {
		return icon.enabled() ? LegacyIcon.COMPASS : null;
	}
}
