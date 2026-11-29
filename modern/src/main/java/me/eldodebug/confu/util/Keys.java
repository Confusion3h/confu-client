package me.eldodebug.confu.util;

import me.eldodebug.confu.lang.Lang;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.util.InputUtil;

public final class Keys {

	public static final int NONE = -1;

	private Keys() {
	}

	/** Developer self-test only (see debug.SelfTest): a key code reported as held. */
	public static int forcedDown = NONE;

	public static boolean isDown(int code) {
		if (code == NONE) {
			return false;
		}
		if (code == forcedDown) {
			return true;
		}
		long handle = MinecraftClient.getInstance().getWindow().getHandle();
		return InputUtil.isKeyPressed(handle, code);
	}

	public static boolean isDown(KeyBinding binding) {
		InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(binding);
		if (key.getCategory() == InputUtil.Type.MOUSE) {
			long window = MinecraftClient.getInstance().getWindow().getHandle();
			return GLFW.glfwGetMouseButton(window, key.getCode()) == GLFW.GLFW_PRESS;
		}
		if (key.getCategory() == InputUtil.Type.SCANCODE) {
			for (int code = GLFW.GLFW_KEY_SPACE; code <= GLFW.GLFW_KEY_LAST; code++) {
				if (GLFW.glfwGetKeyScancode(code) == key.getCode()) {
					return isDown(code);
				}
			}
			return false;
		}
		return isDown(key.getCode());
	}

	public static String name(int code) {
		if (code == NONE) {
			return Lang.get("menu.module.none");
		}
		return InputUtil.fromKeyCode(code, 0).getLocalizedText().getString();
	}
}
