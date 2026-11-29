package me.eldodebug.confu.module.impl;

import java.awt.Color;

import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.KeybindSetting;
import me.eldodebug.soar.gui.GuiWaypoint;
import me.eldodebug.soar.management.waypoint.Waypoint;
import me.eldodebug.soar.management.waypoint.WaypointManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

/**
 * 1.8.9 WaypointMod: the key opens the waypoint menu (name + colour, saved per world), and every
 * waypoint of the current world/dimension is drawn as a see-through label "name [distance m]".
 */
public final class WaypointModule extends Module {

	private static boolean registered;
	private final KeybindSetting add = keybind(GLFW.GLFW_KEY_B);

	public WaypointModule() {
		super("waypoint", Category.WORLD, "tt:WAYPOINT", "tt:WAYPOINT_DESCRIPTION");
		if (!registered) {
			registered = true;
			WorldRenderEvents.LAST.register(WaypointModule::render);
		}
	}

	private boolean wasDown;

	@Override
	public void onTick() {
		boolean down = add.bound() && me.eldodebug.confu.util.Keys.isDown(add.code());
		boolean edge = down && !wasDown;
		wasDown = down;
		if (!edge || mc.player == null) {
			return;
		}
		// 1.20.1 binds B to Social Interactions as well; vanilla opens that screen earlier in the same tick.
		boolean sameAsSocial = mc.currentScreen instanceof net.minecraft.client.gui.screen.multiplayer.SocialInteractionsScreen
				&& mc.options.socialInteractionsKey.getDefaultKey() != null
				&& net.minecraft.client.util.InputUtil.fromTranslationKey(mc.options.socialInteractionsKey.getBoundKeyTranslationKey()).getCode() == add.code();
		if (mc.currentScreen == null || sameAsSocial) {
			mc.setScreen(new GuiWaypoint());
		}
	}

	private static void render(WorldRenderContext ctx) {
		WaypointModule mod;
		try {
			mod = me.eldodebug.confu.ConfuClient.get().modules().get(WaypointModule.class);
		} catch (RuntimeException e) {
			return;
		}
		if (mod == null || !mod.isEnabled() || mod.mc.world == null || mod.mc.player == null) {
			return;
		}
		WaypointManager manager = WaypointManager.get();
		String world = manager.getWorld();
		Vec3d cam = ctx.camera().getPos();
		float yaw = ctx.camera().getYaw();
		float pitch = ctx.camera().getPitch();
		MatrixStack matrices = ctx.matrixStack();
		VertexConsumerProvider.Immediate consumers = mod.mc.getBufferBuilders().getEntityVertexConsumers();
		TextRenderer font = mod.mc.textRenderer;
		double renderDistance = mod.mc.options.getClampedViewDistance() * 16 * 0.75;

		for (Waypoint wy : manager.getWaypoints()) {
			if (!world.equals(wy.getWorld())) {
				continue;
			}
			double x = wy.getX() - cam.x;
			double y = 2.0 + wy.getY() - cam.y;
			double z = wy.getZ() - cam.z;
			double distance = Math.sqrt(x * x + y * y + z * z);
			String tag = wy.getName() + " [" + (int) distance + "m]";
			if (distance > renderDistance) {
				x = x / distance * renderDistance;
				y = y / distance * renderDistance;
				z = z / distance * renderDistance;
				distance = renderDistance;
			}
			float scale = (float) (0.016666668F * (1.0 + distance) * 0.15);

			matrices.push();
			matrices.translate(x, y, z);
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
			matrices.scale(-scale, -scale, scale);
			Matrix4f m = matrices.peek().getPositionMatrix();

			int w = font.getWidth(tag);
			float left = -w / 2F - 6;
			float right = w / 2F + 6;
			float top = -4;
			float bottom = font.fontHeight + 3;
			Color c = wy.getColor();
			VertexConsumer bg = consumers.getBuffer(RenderLayer.getTextBackgroundSeeThrough());
			quad(bg, m, left, top, right, bottom, 0x80000000);
			int outline = (0xFF << 24) | (c.getRGB() & 0xFFFFFF);
			float t = 1.25F;
			quad(bg, m, left - t, top - t, right + t, top, outline);
			quad(bg, m, left - t, bottom, right + t, bottom + t, outline);
			quad(bg, m, left - t, top, left, bottom, outline);
			quad(bg, m, right, top, right + t, bottom, outline);
			font.draw(tag, -w / 2F, 0, 0xFFFFFFFF, false, m, consumers, TextRenderer.TextLayerType.SEE_THROUGH, 0, 0xF000F0);
			matrices.pop();
		}
		consumers.draw();
	}

	private static void quad(VertexConsumer buf, Matrix4f m, float x1, float y1, float x2, float y2, int argb) {
		int a = argb >>> 24, r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
		buf.vertex(m, x1, y1, 0.01F).color(r, g, b, a).light(0xF000F0).next();
		buf.vertex(m, x1, y2, 0.01F).color(r, g, b, a).light(0xF000F0).next();
		buf.vertex(m, x2, y2, 0.01F).color(r, g, b, a).light(0xF000F0).next();
		buf.vertex(m, x2, y1, 0.01F).color(r, g, b, a).light(0xF000F0).next();
	}
}
