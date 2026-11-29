package me.eldodebug.confu.mixin;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.impl.ClearWaterModule;
import me.eldodebug.confu.module.impl.OverlayEditorModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public abstract class InGameOverlayRendererMixin {

	@Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
	private static void confu$clearWater(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
		if (ConfuClient.get().modules().get(ClearWaterModule.class).isEnabled()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
	private static void confu$hideFire(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
		if (ConfuClient.get().modules().get(OverlayEditorModule.class).hideFire()) {
			ci.cancel();
		}
	}
}
