package me.eldodebug.soar.management.mods.impl;

import java.io.IOException;

import com.google.gson.JsonSyntaxException;

import me.eldodebug.soar.injection.interfaces.IMixinShaderGroup;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventShader;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.logger.GlideLogger;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderUniform;
import net.minecraft.util.ResourceLocation;

public class ColorSaturationMod extends Mod {

	private ResourceLocation colorsaturation = new ResourceLocation("minecraft:shaders/post/colorsaturation.json");
	private ShaderGroup group;
	private float prevHue;
	private float prevSaturation;
	private float prevBrightness;
	private float prevContrast;
	private int prevWidth, prevHeight;
	private boolean loadFailed;
	
	private NumberSetting hueSetting = new NumberSetting(TranslateText.HUE, this, 0, 0, 1.0, false);
	private NumberSetting brightnessSetting = new NumberSetting(TranslateText.BRIGHTNESS, this, 0.5, 0, 1.0, false);
	private NumberSetting contrastSetting = new NumberSetting(TranslateText.CONTRAST, this, 0.5, 0, 1.0, false);
	private NumberSetting saturationSetting = new NumberSetting(TranslateText.SATURATION, this, 0.5, 0, 1.0, false);
	
	public ColorSaturationMod() {
		super(TranslateText.COLOR_SATURATION, TranslateText.COLOR_SATURATION_DESCRIPTION, ModCategory.RENDER);
	}
	
	@EventTarget
	public void onShader(EventShader event) {
		
		if (loadFailed || mc.theWorld == null || !OpenGlHelper.areShadersSupported() || !OpenGlHelper.isFramebufferEnabled()) {
			return;
		}
		
		float hue = hueSetting.getValueFloat();
		float saturation = saturationSetting.getValueFloat();
		float brightness = brightnessSetting.getValueFloat();
		float contrast = contrastSetting.getValueFloat();
		
		if (group == null) {
			try {
				group = new ShaderGroup(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(), colorsaturation);
			} catch (JsonSyntaxException | IOException error) {
				loadFailed = true;
				GlideLogger.error("Could not load Color Saturation shader", error);
				return;
			}
			prevHue = Float.NaN;
		}
		if (prevWidth != mc.displayWidth || prevHeight != mc.displayHeight) {
			prevWidth = mc.displayWidth;
			prevHeight = mc.displayHeight;
			group.createBindFramebuffers(prevWidth, prevHeight);
		}

		if(prevHue != hue || prevSaturation != saturation || prevBrightness != brightness || prevContrast != contrast) {
			((IMixinShaderGroup) group).getListShaders().forEach((shader) -> {
				
				ShaderUniform hueUniform = shader.getShaderManager().getShaderUniform("hue");
				ShaderUniform contrastUniform = shader.getShaderManager().getShaderUniform("Contrast");
				ShaderUniform brightnessUniform = shader.getShaderManager().getShaderUniform("Brightness");
				ShaderUniform saturationUniform = shader.getShaderManager().getShaderUniform("Saturation");
				
				if(hueUniform != null) {
					hueUniform.set(hue);
				}
				
				if(contrastUniform != null) {
					contrastUniform.set(contrast);
				}
				
				if(brightnessUniform != null) {
					brightnessUniform.set(brightness);
				}
				
				if(saturationUniform != null) {
					saturationUniform.set(saturation);
				}
			});
			
			prevHue = hue;
			prevSaturation = saturation;
			prevBrightness = brightness;
			prevContrast = contrast;
		}
		
		event.getGroups().add(group);
	}
	
	@Override
	public void onDisable() {
		if (group != null) {
			group.deleteShaderGroup();
			group = null;
		}
		prevWidth = prevHeight = 0;
		loadFailed = false;
		super.onDisable();
	}
}
