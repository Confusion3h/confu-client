package me.eldodebug.soar.management.mods.impl;

import java.io.IOException;

import com.google.gson.JsonSyntaxException;

import me.eldodebug.soar.injection.interfaces.IMixinShaderGroup;
import me.eldodebug.soar.logger.GlideLogger;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventShader;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderUniform;
import net.minecraft.util.ResourceLocation;

public class MotionBlurMod extends Mod {

	private static final ResourceLocation SHADER = new ResourceLocation("minecraft:shaders/post/motion_blur.json");

	private final NumberSetting amountSetting = new NumberSetting(TranslateText.AMOUNT, this, 0.5, 0.1, 0.9, false);
	private ShaderGroup group;
	private float previousAmount = Float.NaN;
	private int width, height;
	private boolean loadFailed;

	public MotionBlurMod() {
		super(TranslateText.MOTION_BLUR, TranslateText.MOTION_BLUR_DESCRIPTION, ModCategory.RENDER);
	}

	@EventTarget
	public void onShader(EventShader event) {
		if (loadFailed || mc.theWorld == null || !OpenGlHelper.areShadersSupported() || !OpenGlHelper.isFramebufferEnabled()) {
			return;
		}
		if (group == null) {
			try {
				group = new ShaderGroup(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(), SHADER);
			} catch (IOException | JsonSyntaxException e) {
				loadFailed = true;
				GlideLogger.error("Could not load Motion Blur shader", e);
				return;
			}
		}
		if (width != mc.displayWidth || height != mc.displayHeight) {
			width = mc.displayWidth;
			height = mc.displayHeight;
			group.createBindFramebuffers(width, height);
		}

		float amount = amountSetting.getValueFloat();
		if (previousAmount != amount) {
			((IMixinShaderGroup) group).getListShaders().forEach(shader -> {
				ShaderUniform factor = shader.getShaderManager().getShaderUniform("BlurFactor");
				if (factor != null) {
					factor.set(amount);
				}
			});
			previousAmount = amount;
		}
		event.getGroups().add(group);
	}

	@Override
	public void onDisable() {
		if (group != null) {
			group.deleteShaderGroup();
			group = null;
		}
		width = height = 0;
		previousAmount = Float.NaN;
		loadFailed = false;
		super.onDisable();
	}
}
