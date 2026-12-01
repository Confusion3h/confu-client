package me.eldodebug.confu.util;

import java.util.Map;
import java.util.WeakHashMap;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.impl.InventoryModule;
import me.eldodebug.soar.utils.animation.normal.easing.EaseBackIn;
import me.eldodebug.soar.utils.animation.simple.SimpleAnimation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/** 1.8.9 InventoryMod animation transform (normal slide / EaseBackIn). */
public final class InventoryAnimation {

	private static final Map<Screen, State> STATES = new WeakHashMap<>();
	/** Screens whose own override (InventoryScreen, CreativeInventoryScreen) already mapped the mouse for this call. */
	private static final Map<Screen, Integer> OUTER = new WeakHashMap<>();
	private static int depth;

	private InventoryAnimation() {
	}

	public static void push(DrawContext context, Screen screen) {
		InventoryModule mod = confu$inventory();
		if (mod == null || !mod.animation()) {
			State old = STATES.get(screen);
			if (old != null) {
				old.sx = old.sy = 1;
				old.xmod = old.ymod = 0;
			}
			return;
		}

		State state = STATES.get(screen);
		if (state == null || state.width != screen.width || state.height != screen.height) {
			state = new State(screen.width, screen.height);
			STATES.put(screen, state);
		}

		double valueX;
		double valueY;

		if (mod.backIn()) {
			if (state.backInX == null) {
				state.backInX = new EaseBackIn(380, screen.width, 2);
				state.backInY = new EaseBackIn(380, screen.height, 2);
			}
			valueX = state.backInX.getValue();
			valueY = state.backInY.getValue();
		} else {
			state.x.setAnimation(screen.width, 18);
			state.y.setAnimation(screen.height, 18);
			valueX = state.x.getValue();
			valueY = state.y.getValue();
		}

		double xmod = screen.width / 2.0 - valueX / 2.0;
		double ymod = screen.height / 2.0 - valueY / 2.0;

		state.xmod = xmod;
		state.ymod = ymod;
		state.sx = valueX / screen.width;
		state.sy = valueY / screen.height;

		context.getMatrices().push();
		context.getMatrices().translate(xmod, ymod, 0);
		context.getMatrices().scale((float) (valueX / screen.width), (float) (valueY / screen.height), 1F);
		depth++;
	}

	/**
	 * Mouse position in the animated (scaled) inventory space. Slot hit-tests and hover run in
	 * this space, so a click during the opening animation lands on the slot drawn under the cursor.
	 */
	public static double mapX(Screen screen, double mouseX) {
		State state = STATES.get(screen);
		return state == null || state.sx <= 0.001 ? mouseX : (mouseX - state.xmod) / state.sx;
	}

	public static double mapY(Screen screen, double mouseY) {
		State state = STATES.get(screen);
		return state == null || state.sy <= 0.001 ? mouseY : (mouseY - state.ymod) / state.sy;
	}

	/** Called by a subclass override after it mapped the mouse, so HandledScreen's super call doesn't map twice. */
	public static void enterMapped(Screen screen) {
		OUTER.merge(screen, 1, Integer::sum);
	}

	public static void exitMapped(Screen screen) {
		OUTER.computeIfPresent(screen, (k, v) -> v <= 1 ? null : v - 1);
	}

	public static boolean isMappedByOuter(Screen screen) {
		return OUTER.containsKey(screen);
	}

	public static void pop(DrawContext context) {
		if (depth > 0) {
			context.getMatrices().pop();
			depth--;
		}
	}

	private static InventoryModule confu$inventory() {
		try {
			return ConfuClient.get().modules().get(InventoryModule.class);
		} catch (RuntimeException e) {
			return null;
		}
	}

	private static final class State {
		private final int width;
		private final int height;
		private final SimpleAnimation x;
		private final SimpleAnimation y;
		private EaseBackIn backInX;
		private EaseBackIn backInY;
		private double xmod, ymod, sx = 1, sy = 1;

		private State(int width, int height) {
			this.width = width;
			this.height = height;
			this.x = new SimpleAnimation(0.0F);
			this.y = new SimpleAnimation(0.0F);
		}
	}
}
