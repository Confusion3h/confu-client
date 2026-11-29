package me.eldodebug.confu.mixin;

import me.eldodebug.confu.module.impl.ShinyPotsModule;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

	@Inject(method = "hasGlint", at = @At("HEAD"), cancellable = true)
	private void confu$potionGlint(CallbackInfoReturnable<Boolean> cir) {
		ItemStack stack = (ItemStack) (Object) this;
		if (ShinyPotsModule.active() && stack.getItem() instanceof PotionItem) {
			cir.setReturnValue(true);
		}
	}
}
