package me.eldodebug.confu.mixin;

import me.eldodebug.confu.module.impl.HypixelModule;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hypixel Auto GG / Auto Play: the win and lose screens are titles. */
@Mixin(InGameHud.class)
public abstract class InGameHudTitleMixin {

	@Inject(method = "setTitle", at = @At("HEAD"))
	private void confu$hypixelTitle(Text title, CallbackInfo ci) {
		HypixelModule mod = HypixelModule.get();
		if (mod != null) {
			mod.onTitle(title);
		}
	}
}
