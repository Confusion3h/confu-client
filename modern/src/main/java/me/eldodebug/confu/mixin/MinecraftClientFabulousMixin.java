package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import me.eldodebug.confu.module.impl.rearview.RearviewCamera;
import net.minecraft.client.MinecraftClient;

/** The Rearview pass renders like Fancy: render phases must not target the (detached) Fabulous framebuffers. */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientFabulousMixin {

	@Inject(method = "isFabulousGraphicsOrBetter", at = @At("HEAD"), cancellable = true)
	private static void confu$noFabulousInRearview(CallbackInfoReturnable<Boolean> cir) {
		if (RearviewCamera.isRecording()) {
			cir.setReturnValue(false);
		}
	}
}
