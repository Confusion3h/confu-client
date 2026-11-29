package me.eldodebug.confu.module.impl;

import java.text.DecimalFormat;

import me.eldodebug.confu.hud.SimpleNvgHudModule;
import me.eldodebug.confu.module.setting.ComboSetting;
import net.minecraft.entity.TntEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/** 1.8.9 TNTTimerMod: "Tag" draws the fuse above every primed TNT (green to red), "HUD" shows the TNT under the crosshair. Hypixel fuses are 28 ticks shorter. */
public final class TntTimerModule extends SimpleNvgHudModule {

	private final ComboSetting type = combo("type", "tt:TYPE", "tag", "tag", "hud");
	private final DecimalFormat timeFormatter = new DecimalFormat("0.00");
	private TntEntity currentTnt;

	private static boolean registered;

	public TntTimerModule() {
		super("tnt_timer", "tt:TNT_TIMER", "tt:TNT_TIMER_DESCRIPTION", 0.30F, 0.42F);
		if (!registered) {
			registered = true;
			net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(TntTimerModule::renderTags);
		}
	}

	private static int fuse(TntEntity tnt) {
		return HypixelModule.onHypixel() ? tnt.getFuse() - 28 : tnt.getFuse();
	}

	private static void renderTags(net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext ctx) {
		TntTimerModule mod;
		try {
			mod = me.eldodebug.confu.ConfuClient.get().modules().get(TntTimerModule.class);
		} catch (RuntimeException e) {
			return;
		}
		if (mod == null || !mod.tagMode() || ctx.world() == null || mod.mc.player == null) {
			return;
		}
		net.minecraft.util.math.Vec3d cam = ctx.camera().getPos();
		float tickDelta = ctx.tickDelta();
		net.minecraft.client.util.math.MatrixStack matrices = ctx.matrixStack();
		net.minecraft.client.render.VertexConsumerProvider.Immediate consumers = mod.mc.getBufferBuilders().getEntityVertexConsumers();
		net.minecraft.client.font.TextRenderer font = mod.mc.textRenderer;
		boolean hypixel = HypixelModule.onHypixel();
		for (net.minecraft.entity.Entity e : ctx.world().getEntities()) {
			if (!(e instanceof TntEntity tnt) || !tnt.isAlive()) {
				continue;
			}
			int fuse = fuse(tnt);
			if (fuse < 1 || tnt.squaredDistanceTo(mod.mc.player) > 4096.0) {
				continue;
			}
			String time = mod.timeFormatter.format((fuse - tickDelta) / 20.0F);
			float green = Math.min(fuse / (hypixel ? 52.0F : 80.0F), 1.0F);
			int color = 0xFF000000 | ((int) ((1 - green) * 255) << 16) | ((int) (green * 255) << 8);
			double x = net.minecraft.util.math.MathHelper.lerp(tickDelta, tnt.prevX, tnt.getX()) - cam.x;
			double y = net.minecraft.util.math.MathHelper.lerp(tickDelta, tnt.prevY, tnt.getY()) + tnt.getHeight() + 0.5 - cam.y;
			double z = net.minecraft.util.math.MathHelper.lerp(tickDelta, tnt.prevZ, tnt.getZ()) - cam.z;
			matrices.push();
			matrices.translate(x, y, z);
			matrices.multiply(ctx.camera().getRotation());
			matrices.scale(-0.02666667F, -0.02666667F, 0.02666667F);
			float w = font.getWidth(time);
			font.draw(time, -w / 2F, 0, color, false, matrices.peek().getPositionMatrix(), consumers,
					net.minecraft.client.font.TextRenderer.TextLayerType.SEE_THROUGH, 0x40000000, 0xF000F0);
			matrices.pop();
		}
		consumers.draw();
	}

	@Override
	protected boolean visible() {
		return type.get().equals("hud");
	}

	@Override
	public String getText() {
		HitResult hit = mc.crosshairTarget;
		if (hit instanceof EntityHitResult ehr && ehr.getEntity() instanceof TntEntity tnt) {
			currentTnt = tnt;
		}
		if (currentTnt != null && currentTnt.isAlive()) {
			float number = (fuse(currentTnt) - mc.getTickDelta()) / 20.0F;
			if (number > 0) {
				return timeFormatter.format(number) + "s";
			}
			currentTnt = null;
		}
		return "There is no TNT";
	}

	public boolean tagMode() {
		return isEnabled() && type.get().equals("tag");
	}

	public String format(TntEntity tnt, float tickDelta) {
		float number = (fuse(tnt) - tickDelta) / 20.0F;
		return number > 0 ? timeFormatter.format(number) : "";
	}
}
