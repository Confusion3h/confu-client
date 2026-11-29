package me.eldodebug.confu.module.impl.rearview;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import me.eldodebug.confu.mixin.MinecraftClientFramebufferAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;

/**
 * 1.8.9 RearviewCamera — re-enters the world render into an 800x600 FBO with the
 * view entity's yaw flipped 180 degrees. hideGUI/currentScreen/fov overrides and the
 * second RenderGlobal have no 1.20.1 counterparts: the HUD, fire/water/pumpkin overlays
 * and the hand live outside renderWorld there, so only the hand needs muting.
 */
public final class RearviewCamera {

	public static final int MIRROR_WIDTH = 800;
	public static final int MIRROR_HEIGHT = 600;

	private static boolean recording;

	public static boolean isRecording() {
		return recording;
	}

	private final MinecraftClient mc = MinecraftClient.getInstance();

	private static float currentFov = 70F;
	private SimpleFramebuffer mirror;
	private boolean firstUpdate;
	private float fov;
	private boolean lockCamera = true;

	public RearviewCamera() {
		fov = 70;
	}

	private void initGl() {
		mirror = new SimpleFramebuffer(MIRROR_WIDTH, MIRROR_HEIGHT, true, MinecraftClient.IS_SYSTEM_MAC);
		mirror.setClearColor(0F, 0F, 0F, 0F);
	}

	/** Field of view used by the mirror projection while recording (1.8.9 overrode fovSetting). */
	public static float recordingFov() {
		return currentFov;
	}

	public void updateMirror(float partialTicks) {

		if (!firstUpdate) {
			initGl();
			firstUpdate = true;
		}

		Entity view = mc.getCameraEntity();
		if (view == null) {
			return;
		}

		GameRenderer renderer = mc.gameRenderer;
		Perspective perspective = mc.options.getPerspective();

		int prevUnit = GL13.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
		int prevTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);

		mc.options.setPerspective(Perspective.FIRST_PERSON);
		renderer.setRenderHand(false);

		Framebuffer main = mc.getFramebuffer();
		MinecraftClientFramebufferAccessor access = (MinecraftClientFramebufferAccessor) mc;
		access.confu$setFramebuffer(mirror);
		mirror.beginWrite(true);

		float y = view.getYaw();
		float py = view.prevYaw;
		float p = view.getPitch();
		float pp = view.prevPitch;

		view.setYaw(y + 180F);
		view.prevYaw = py + 180F;
		if (lockCamera) {
			view.setPitch(0F);
			view.prevPitch = 0F;
		} else {
			view.setPitch(-p + 18F);
			view.prevPitch = -pp + 18F;
		}

		currentFov = fov;
		recording = true;
		try {
			renderer.renderWorld(partialTicks, System.nanoTime(), new MatrixStack());
		} finally {
			recording = false;

			view.setYaw(y);
			view.prevYaw = py;
			view.setPitch(p);
			view.prevPitch = pp;
			if (perspective != Perspective.FIRST_PERSON) {
				mc.options.setPerspective(perspective);
			}
			renderer.setRenderHand(true);

			access.confu$setFramebuffer(main);
			main.beginWrite(true);
			GL13.glActiveTexture(prevUnit);
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTexture);
		}
	}

	public int getTexture() {
		return mirror == null ? 0 : mirror.getColorAttachment();
	}

	public void setFov(float fov) {
		this.fov = fov;
	}

	public void setLockCamera(boolean lockCamera) {
		this.lockCamera = lockCamera;
	}
}
