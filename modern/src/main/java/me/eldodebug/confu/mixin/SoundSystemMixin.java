package me.eldodebug.confu.mixin;

import me.eldodebug.confu.module.impl.SoundModifierModule;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sound Modifier: scales the final volume of the 1.8.9 sound groups. */
@Mixin(SoundSystem.class)
public abstract class SoundSystemMixin {

	@Inject(method = "getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F", at = @At("RETURN"), cancellable = true)
	private void confu$soundModifier(SoundInstance sound, CallbackInfoReturnable<Float> cir) {
		SoundModifierModule mod = SoundModifierModule.get();
		if (mod == null) {
			return;
		}
		float mul = mod.multiplier(sound.getId(), sound.getCategory());
		if (mul != 1F) {
			cir.setReturnValue(cir.getReturnValueF() * mul);
		}
	}
}
