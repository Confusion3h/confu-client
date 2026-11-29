package me.eldodebug.confu.module.impl;

import org.lwjgl.glfw.GLFW;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;

/** 1.8.9 BorderlessFullscreenMod: undecorated fullscreen via GLFW. */
public final class BorderlessFullscreenModule extends Module {

	private record WindowState(long monitor, int x, int y, int width, int height, int decorated, int refreshRate) {
	}

	private WindowState previous;

	public BorderlessFullscreenModule() {
		super("borderless_fullscreen", Category.OTHER, "tt:BORDERLESS_FULSCREEN", "tt:BORDERLESS_FULLSCREEN_DESCRIPTION");
	}

	@Override
	protected void onEnable() {
		var window = mc.getWindow();
		long handle = window.getHandle();
		if (handle == 0) {
			return;
		}
		long attached = GLFW.glfwGetWindowMonitor(handle);
		var currentMonitor = window.getMonitor();
		long monitor = attached != 0 ? attached : currentMonitor != null ? currentMonitor.getHandle() : GLFW.glfwGetPrimaryMonitor();
		var mode = monitor == 0 ? null : GLFW.glfwGetVideoMode(monitor);
		if (mode == null) {
			return;
		}
		int[] x = new int[1], y = new int[1], width = new int[1], height = new int[1];
		GLFW.glfwGetWindowPos(handle, x, y);
		GLFW.glfwGetWindowSize(handle, width, height);
		previous = new WindowState(attached, x[0], y[0], width[0], height[0],
				GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_DECORATED), mode.refreshRate());
		GLFW.glfwGetMonitorPos(monitor, x, y);
		GLFW.glfwSetWindowAttrib(handle, GLFW.GLFW_DECORATED, GLFW.GLFW_FALSE);
		GLFW.glfwSetWindowMonitor(handle, 0, x[0], y[0], mode.width(), mode.height(), GLFW.GLFW_DONT_CARE);
	}

	@Override
	protected void onDisable() {
		if (previous == null) {
			return;
		}
		long handle = mc.getWindow().getHandle();
		long monitor = previous.monitor();
		if (monitor != 0 && mc.getWindow().getMonitor() == null) {
			monitor = 0;
		}
		GLFW.glfwSetWindowMonitor(handle, monitor, previous.x(), previous.y(), previous.width(), previous.height(),
				monitor == 0 ? GLFW.GLFW_DONT_CARE : previous.refreshRate());
		GLFW.glfwSetWindowAttrib(handle, GLFW.GLFW_DECORATED, previous.decorated());
		previous = null;
	}
}
