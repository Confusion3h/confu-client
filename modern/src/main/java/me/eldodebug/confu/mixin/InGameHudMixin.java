package me.eldodebug.confu.mixin;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.impl.AppleSkinModule;
import me.eldodebug.confu.module.impl.BossHealthModule;
import me.eldodebug.confu.module.impl.ScoreboardModule;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.scoreboard.ScoreboardObjective;
import me.eldodebug.confu.module.impl.CrosshairModule;
import me.eldodebug.confu.module.impl.ModernHotbarModule;
import me.eldodebug.confu.module.impl.OverlayEditorModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

	@Shadow
	private int ticks;

	@Shadow
	private void renderScoreboardSidebar(DrawContext context, ScoreboardObjective objective) {
		throw new AssertionError();
	}

	@Redirect(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/hud/BossBarHud;render(Lnet/minecraft/client/gui/DrawContext;)V"))
	private void confu$bossBarScale(BossBarHud hud, DrawContext context) {
		float scale = ConfuClient.get().modules().get(BossHealthModule.class).scale();
		float center = context.getScaledWindowWidth() / 2F;
		context.getMatrices().push();
		try {
			context.getMatrices().translate(center * (1F - scale), 0, 0);
			context.getMatrices().scale(scale, scale, 1F);
			hud.render(context);
		} finally {
			context.getMatrices().pop();
		}
	}

	@Redirect(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/hud/InGameHud;renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"))
	private void confu$scaleScoreboard(InGameHud hud, DrawContext context, ScoreboardObjective objective) {
		float scale = ConfuClient.get().modules().get(ScoreboardModule.class).scale();
		context.getMatrices().push();
		try {
			context.getMatrices().translate(context.getScaledWindowWidth() * (1F - scale),
					context.getScaledWindowHeight() / 2F * (1F - scale), 0);
			context.getMatrices().scale(scale, scale, 1F);
			renderScoreboardSidebar(context, objective);
		} finally {
			context.getMatrices().pop();
		}
	}

	@Redirect(method = "renderScoreboardSidebar", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"))
	private void confu$scoreboardBackdrop(DrawContext context, int x1, int y1, int x2, int y2, int color) {
		if (ConfuClient.get().modules().get(ScoreboardModule.class).showBackground()) {
			context.fill(x1, y1, x2, y2, color);
		}
	}

	@Redirect(method = "renderScoreboardSidebar", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;IIIZ)I"))
	private int confu$scoreboardNumber(DrawContext context, TextRenderer font, String number, int x, int y, int color, boolean shadow) {
		return ConfuClient.get().modules().get(ScoreboardModule.class).showNumbers()
				? context.drawText(font, number, x, y, color, shadow) : x;
	}

	@Inject(method = "renderStatusBars", at = @At("HEAD"))
	private void confu$startHungerBar(DrawContext context, CallbackInfo ci) {
		var appleSkin = ConfuClient.get().modules().get(AppleSkinModule.class);
		if (appleSkin.isEnabled()) {
			appleSkin.beginHungerBar();
		}
	}

	@Redirect(method = "renderStatusBars", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIIIII)V"))
	private void confu$hungerIcon(DrawContext context, Identifier texture, int x, int y, int u, int v, int w, int h) {
		context.drawTexture(texture, x, y, u, v, w, h);
		var appleSkin = ConfuClient.get().modules().get(AppleSkinModule.class);
		if (appleSkin.isEnabled() && v == 27 && (u == 16 || u == 133)) {
			appleSkin.recordHungerIcon(x, y, context.getScaledWindowWidth() / 2 + 91);
		}
	}

	@Inject(method = "renderStatusBars", at = @At("TAIL"))
	private void confu$finishHungerBar(DrawContext context, CallbackInfo ci) {
		var appleSkin = ConfuClient.get().modules().get(AppleSkinModule.class);
		if (appleSkin.isEnabled()) {
			appleSkin.drawHungerBar(context, context.getScaledWindowWidth() / 2 + 91, ticks);
		}
	}

	private static ModernHotbarModule confu$modernHotbar() {
		ConfuClient client = ConfuClient.get();
		if (client == null || client.modules() == null) {
			return null;
		}
		try {
			ModernHotbarModule mod = client.modules().get(ModernHotbarModule.class);
			return mod.isEnabled() ? mod : null;
		} catch (RuntimeException e) {
			return null;
		}
	}

	@Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
	private void confu$modernHotbar(float tickDelta, DrawContext context, CallbackInfo ci) {
		if (confu$modernHotbar() != null) {
			ci.cancel();
		}
	}

	@Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
	private void confu$modernHotbarXp(DrawContext context, int x, CallbackInfo ci) {
		ModernHotbarModule mod = confu$modernHotbar();
		if (mod != null && !mod.chill()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderHeldItemTooltip", at = @At("HEAD"), cancellable = true)
	private void confu$modernHotbarTooltip(DrawContext context, CallbackInfo ci) {
		if (confu$modernHotbar() != null) {
			ci.cancel();
		}
	}

	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void confu$hideVanillaCrosshair(DrawContext context, CallbackInfo ci) {
		if (ConfuClient.get().modules().get(CrosshairModule.class).hidesVanillaCrosshair()) {
			ci.cancel();
		}
	}

	@Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
	private void confu$overlays(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
		OverlayEditorModule overlay = ConfuClient.get().modules().get(OverlayEditorModule.class);
		String path = texture.getPath();
		if (overlay.hidePumpkin() && path.contains("pumpkin")) {
			ci.cancel();
		}
	}
}
