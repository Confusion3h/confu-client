package me.eldodebug.soar.utils.buffer;

import java.nio.FloatBuffer;

import org.lwjgl.nanovg.NVGLUFramebuffer;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL11;
import org.lwjgl.BufferUtils;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.compat.Minecraft;
import me.eldodebug.soar.compat.ScaledResolution;

public class ScreenStencil {

	private Minecraft mc = Minecraft.getMinecraft();
	
	private int fbWidth, fbHeight;
	private NVGLUFramebuffer fb;
	
	public void wrap(Runnable task, float x, float y, float width, float height, float radius, float alpha) {
		
		ScaledResolution sr = new ScaledResolution(mc);
		NanoVGManager nvg = Glide.getInstance().getNanoVGManager();
		int factor = sr.getScaleFactor();
		
		if(fbWidth != mc.displayWidth() || fbHeight != mc.displayHeight()) {
			close();
		}
		
		if (fb == null) {
			fbWidth = mc.displayWidth();
			fbHeight = mc.displayHeight();
			// GL framebuffers are bottom-up while Minecraft draws top-down: without FLIPY the map lands outside the clip and the minimap shows an empty panel
			fb = NanoVGGL3.nvgluCreateFramebuffer(nvg.getContext(), mc.displayWidth(), mc.displayHeight(), NanoVG.NVG_IMAGE_FLIPY);
		}

		NanoVGGL3.nvgluBindFramebuffer(nvg.getContext(), fb);
		
		GL11.glViewport(0, 0, mc.displayWidth(), mc.displayHeight());

		FloatBuffer floaty = BufferUtils.createFloatBuffer(16);
		GL11.glGetFloatv(GL11.GL_COLOR_CLEAR_VALUE, floaty);

		GL11.glClearColor(0, 0, 0, 0);
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);

		GL11.glClearColor(floaty.get(0), floaty.get(1), floaty.get(2), floaty.get(3));

		nvg.setupAndDraw(task);
		
		mc.raw().getFramebuffer().beginWrite(true);
		
		nvg.setupAndDraw(() -> {
			
			NVGPaint paint = NVGPaint.create();
			
			NanoVG.nvgGlobalAlpha(nvg.getContext(), alpha);
			NanoVG.nvgBeginPath(nvg.getContext());
			NanoVG.nvgRoundedRect(nvg.getContext(), x * factor, y * factor, width * factor, height * factor, radius * factor);
			NanoVG.nvgFillPaint(nvg.getContext(), NanoVG.nvgImagePattern(nvg.getContext(), 0, 0, mc.displayWidth(),  mc.displayHeight(), 0, fb.image(), 1, paint));
			NanoVG.nvgFill(nvg.getContext());
		}, false);
	}
	
	public void wrap(Runnable task, float x, float y, float width, float height, float radius) {
		wrap(task, x, y, width, height, radius, 1);
	}
	
	public void close() {
		
		NanoVGManager nvg = Glide.getInstance().getNanoVGManager();
		
		if(fb != null) {
			NanoVGGL3.nvgluDeleteFramebuffer(nvg.getContext(), fb);
			fb = null;
		}
	}
}
