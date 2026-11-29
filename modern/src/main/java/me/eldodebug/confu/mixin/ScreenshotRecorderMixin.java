package me.eldodebug.confu.mixin;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.impl.AsyncScreenshotModule;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Consumer;

@Mixin(ScreenshotRecorder.class)
public abstract class ScreenshotRecorderMixin {

	/** Vanilla owns the framebuffer read and transfers the PNG write to its IO executor. */
	@ModifyVariable(method = "saveScreenshotInner", at = @At("HEAD"), argsOnly = true)
	private static Consumer<Text> confu$screenshotResult(Consumer<Text> callback) {
		ConfuClient client = ConfuClient.get();
		if (client == null) {
			return callback;
		}
		AsyncScreenshotModule module = client.modules().get(AsyncScreenshotModule.class);
		return module.isEnabled() ? module.wrapResult(callback) : callback;
	}
}
