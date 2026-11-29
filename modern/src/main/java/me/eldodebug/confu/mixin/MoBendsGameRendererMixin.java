package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.eldodebug.confu.module.impl.MoBendsModule;
import net.minecraft.client.render.GameRenderer;

/** Mo' Bends 1.8.9 onPreRenderTick: advance every player's animation data once per frame. */
@Mixin(GameRenderer.class)
public abstract class MoBendsGameRendererMixin {

	@Inject(method = "render(FJZ)V", at = @At("HEAD"))
	private void confu$mobendsFrame(float tickDelta, long startTime, boolean tick, CallbackInfo ci) {
		MoBendsModule.preRender(tickDelta);
	}
}
