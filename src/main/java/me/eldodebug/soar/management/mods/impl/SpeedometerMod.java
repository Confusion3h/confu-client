package me.eldodebug.soar.management.mods.impl;

import java.awt.Color;
import java.text.DecimalFormat;

import org.lwjgl.opengl.GL11;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventRender2D;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.SimpleHUDMod;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.LegacyIcon;
import me.eldodebug.soar.utils.ColorUtils;
import me.eldodebug.soar.utils.GlUtils;
import me.eldodebug.soar.utils.PlayerUtils;

public class SpeedometerMod extends SimpleHUDMod {

	private BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);
	private BooleanSetting graphSetting = new BooleanSetting(TranslateText.GRAPH, this, true);
	
	private int speedCount = 200;
	private double[] speeds = new double[speedCount];
	private long lastUpdate;
	private DecimalFormat speedFormat = new DecimalFormat("0.00");
	
	public SpeedometerMod() {
		super(TranslateText.SPEEDOMETER, TranslateText.SPEEDOMETER_DESCRIPTION);
	}

	@EventTarget
	public void onRender2D(EventRender2D event) {
		
		NanoVGManager nvg = Glide.getInstance().getNanoVGManager();
		
		if(graphSetting.isToggled()) {
			nvg.setupAndDraw(() -> drawNanoVG());
			
			this.setWidth(155);
			this.setHeight(100);
			if (!mc.isGamePaused() && System.currentTimeMillis() - lastUpdate > 30) {
				addSpeed(PlayerUtils.getSpeed() / 5);
				lastUpdate = System.currentTimeMillis();
			}

			Color color = this.getFontColor();
			GlUtils.startTranslate(this.getX() - 3, this.getY());
			GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_LINE_BIT | GL11.GL_CURRENT_BIT);
			try {
				GL11.glLineWidth(1.5F);
				GL11.glEnable(GL11.GL_BLEND);
				GL11.glDisable(GL11.GL_TEXTURE_2D);
				GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
				GL11.glEnable(GL11.GL_LINE_SMOOTH);
				ColorUtils.setRawColor(color, color.getAlpha() / 255f);

				GL11.glBegin(GL11.GL_LINE_STRIP);
				for (int i = 0; i < speedCount; i++) {
					GL11.glVertex2d((this.getWidth() + 1) * i / (double) speedCount + 3,
							this.getHeight() - speeds[i] * 16 - 10);
				}
				GL11.glEnd();
			} finally {
				GL11.glPopAttrib();
				GlUtils.stopTranslate();
			}
		}else {
			this.draw();
		}
	}
	
	private void drawNanoVG() {
		this.drawBackground(155, 100);
		this.drawRect(0, 17.5F, 155, 1);
		this.drawText("Speed: " + speedFormat.format(PlayerUtils.getSpeed()) + " m/s", 5.5F, 6F, 10.5F, getHudFont(2));
	}
	
	@Override
	public String getText() {
		return "Speed: " + speedFormat.format(PlayerUtils.getSpeed()) + " m/s";
	}
	
	@Override
	public String getIcon() {
		return iconSetting.isToggled() ? LegacyIcon.ACTIVITY : null;
	}
	
	private void addSpeed(double speed) {
		
		if(speed > 3.8) {
			speed = 3.8;
		}
		
		System.arraycopy(speeds, 1, speeds, 0, speedCount - 1);
		speeds[speedCount - 1] = speed;
	}
}
