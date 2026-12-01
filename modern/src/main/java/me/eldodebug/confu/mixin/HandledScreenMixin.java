package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.eldodebug.confu.util.InventoryAnimation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

/** 1.8.9 MixinGuiContainer: container open animation (normal / back-in). */
@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {

	@Inject(method = "render", at = @At("HEAD"))
	private void confu$animationBegin(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		Screen screen = (Screen) (Object) this;
		if (confu$handledByInventoryScreen(screen)) {
			return;
		}
		InventoryAnimation.push(context, screen);
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void confu$animationEnd(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		Screen screen = (Screen) (Object) this;
		if (confu$handledByInventoryScreen(screen)) {
			return;
		}
		InventoryAnimation.pop(context);
	}

	private static boolean confu$handledByInventoryScreen(Screen screen) {
		return screen instanceof InventoryScreen || screen instanceof CreativeInventoryScreen;
	}

	@org.spongepowered.asm.mixin.injection.ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private int confu$renderMouseX(int mouseX) {
		Screen screen = (Screen) (Object) this;
		return InventoryAnimation.isMappedByOuter(screen) ? mouseX : (int) Math.floor(InventoryAnimation.mapX(screen, mouseX));
	}

	@org.spongepowered.asm.mixin.injection.ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private int confu$renderMouseY(int mouseY) {
		Screen screen = (Screen) (Object) this;
		return InventoryAnimation.isMappedByOuter(screen) ? mouseY : (int) Math.floor(InventoryAnimation.mapY(screen, mouseY));
	}

	@org.spongepowered.asm.mixin.injection.ModifyVariable(method = {"mouseClicked", "mouseReleased", "mouseDragged"}, at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private double confu$clickMouseX(double mouseX) {
		Screen screen = (Screen) (Object) this;
		return InventoryAnimation.isMappedByOuter(screen) ? mouseX : InventoryAnimation.mapX(screen, mouseX);
	}

	@org.spongepowered.asm.mixin.injection.ModifyVariable(method = {"mouseClicked", "mouseReleased", "mouseDragged"}, at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private double confu$clickMouseY(double mouseY) {
		Screen screen = (Screen) (Object) this;
		return InventoryAnimation.isMappedByOuter(screen) ? mouseY : InventoryAnimation.mapY(screen, mouseY);
	}
}
