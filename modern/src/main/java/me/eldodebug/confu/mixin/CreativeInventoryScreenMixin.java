package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import me.eldodebug.confu.util.InventoryAnimation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;

/** The creative inventory draws its background outside HandledScreen.render, so animate from here. */
@Mixin(CreativeInventoryScreen.class)
public abstract class CreativeInventoryScreenMixin {

	@Inject(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screen/ingame/CreativeInventoryScreen;renderBackground(Lnet/minecraft/client/gui/DrawContext;)V",
			shift = At.Shift.AFTER))
	private void confu$animationBegin(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		InventoryAnimation.push(context, (Screen) (Object) this);
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void confu$animationEnd(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		InventoryAnimation.pop(context);
	}

	// Recipe book / creative tabs are drawn inside the animation transform, so their hit-tests must use the
	// animated mouse too. Map once here; HandledScreen's own mapping then skips (isMappedByOuter).
	@ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private int confu$mapRenderX(int mouseX) {
		return (int) Math.floor(InventoryAnimation.mapX((Screen) (Object) this, mouseX));
	}

	@ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private int confu$mapRenderY(int mouseY) {
		Screen screen = (Screen) (Object) this;
		int mapped = (int) Math.floor(InventoryAnimation.mapY(screen, mouseY));
		InventoryAnimation.enterMapped(screen);
		return mapped;
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void confu$renderMappedEnd(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		InventoryAnimation.exitMapped((Screen) (Object) this);
	}

	@ModifyVariable(method = {"mouseClicked", "mouseReleased", "mouseDragged"}, at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
	private double confu$mapClickX(double mouseX) {
		return InventoryAnimation.mapX((Screen) (Object) this, mouseX);
	}

	@ModifyVariable(method = {"mouseClicked", "mouseReleased", "mouseDragged"}, at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
	private double confu$mapClickY(double mouseY) {
		Screen screen = (Screen) (Object) this;
		double mapped = InventoryAnimation.mapY(screen, mouseY);
		InventoryAnimation.enterMapped(screen);
		return mapped;
	}

	@Inject(method = {"mouseClicked", "mouseReleased", "mouseDragged"}, at = @At("RETURN"), require = 0)
	private void confu$clickMappedEnd(CallbackInfoReturnable<Boolean> cir) {
		InventoryAnimation.exitMapped((Screen) (Object) this);
	}
}
