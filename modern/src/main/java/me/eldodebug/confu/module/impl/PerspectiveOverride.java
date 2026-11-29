package me.eldodebug.confu.module.impl;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;

/**
 * Freelook and Taplook both force a camera perspective while their key is held. Overlapping
 * presses used to restore each other's forced view and leave the player stuck in third person.
 * The perspective from before the first press is restored only when the last holder lets go.
 */
final class PerspectiveOverride {

	private static final Map<Object, Perspective> HOLDERS = new LinkedHashMap<>();
	private static Perspective original;

	private PerspectiveOverride() {}

	static void push(Object owner, Perspective perspective) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (HOLDERS.isEmpty()) {
			original = mc.options.getPerspective();
		}
		HOLDERS.remove(owner);
		HOLDERS.put(owner, perspective);
		mc.options.setPerspective(perspective);
	}

	static void pop(Object owner) {
		if (HOLDERS.remove(owner) == null) {
			return;
		}
		MinecraftClient mc = MinecraftClient.getInstance();
		if (HOLDERS.isEmpty()) {
			if (original != null) {
				mc.options.setPerspective(original);
			}
			original = null;
		} else {
			Perspective last = null;
			for (Perspective p : HOLDERS.values()) {
				last = p;
			}
			mc.options.setPerspective(last);
		}
	}
}
