package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventRender2D;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.SimpleHUDMod;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.nanovg.font.LegacyIcon;
import net.minecraft.util.BlockPos;


public class WeatherDisplayMod extends SimpleHUDMod {

	private BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);
	
	public WeatherDisplayMod() {
		super(TranslateText.WEATHER_DISPLAY, TranslateText.WEATHER_DISPLAY_DESCRIPTION);
	}

	@EventTarget
	public void onRender2D(EventRender2D event) {
		this.draw();
	}
	
	@Override
	public String getText() {
		switch (getWeather()) {
			case THUNDER: return "Weather: Thundering";
			case SNOW: return "Weather: Snowing";
			case RAIN: return "Weather: Raining";
			case CLEAR: return "Weather: Clear";
			default: return "Weather: --";
		}
	}

	@Override
	public String getIcon() {
		if (!iconSetting.isToggled()) {
			return null;
		}
		switch (getWeather()) {
			case THUNDER: return LegacyIcon.CLOUD_LIGHTING;
			case SNOW: return LegacyIcon.CLOUD_SNOW;
			case RAIN: return LegacyIcon.CLOUD_RAIN;
			case CLEAR: return LegacyIcon.SUN;
			default: return null;
		}
	}

	private Weather getWeather() {
		if (mc.theWorld == null || mc.thePlayer == null) {
			return Weather.UNAVAILABLE;
		}
		if (mc.theWorld.isThundering()) {
			return Weather.THUNDER;
		}
		if (!mc.theWorld.isRaining()) {
			return Weather.CLEAR;
		}

		WeatherChangerMod changer = WeatherChangerMod.getInstance();
		BlockPos pos = new BlockPos(mc.thePlayer);
		boolean snow = changer.isToggled() && changer.getWeather() == TranslateText.SNOW
				|| mc.theWorld.getBiomeGenForCoords(pos).getFloatTemperature(pos) < 0.15F;
		return snow ? Weather.SNOW : Weather.RAIN;
	}

	private enum Weather {
		UNAVAILABLE, CLEAR, RAIN, SNOW, THUNDER
	}
}
