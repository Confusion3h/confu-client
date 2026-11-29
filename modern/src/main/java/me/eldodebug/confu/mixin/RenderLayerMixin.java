package me.eldodebug.confu.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.impl.GlintColorModule;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderLayer.class)
public abstract class RenderLayerMixin extends RenderPhase {

	protected RenderLayerMixin(String name, Runnable beginAction, Runnable endAction) {
		super(name, beginAction, endAction);
	}

	@Unique private float[] confu$glintColorBefore;

	@Inject(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/RenderLayer;startDrawing()V"))
	private void confu$tintGlint(CallbackInfo ci) {
		if (!name.contains("glint") || ConfuClient.get() == null) {
			return;
		}
		float[] color = ConfuClient.get().modules().get(GlintColorModule.class).rgbaOrNull();
		if (color != null) {
			confu$glintColorBefore = RenderSystem.getShaderColor().clone();
			RenderSystem.setShaderColor(color[0] * color[3], color[1] * color[3], color[2] * color[3], color[3]);
		}
	}

	@Inject(method = "draw", at = @At("RETURN"))
	private void confu$restoreGlintColor(CallbackInfo ci) {
		float[] color = confu$glintColorBefore;
		if (color != null) {
			confu$glintColorBefore = null;
			RenderSystem.setShaderColor(color[0], color[1], color[2], color[3]);
		}
	}
}
