package me.eldodebug.confu.module.impl.mobends.animation;

import java.util.LinkedHashMap;
import java.util.Map;

import me.eldodebug.confu.module.impl.mobends.animation.player.*;

/** 1.8.9 AnimatedEntity "player" registration: the eleven player animations by name. */
public final class MoBendsAnimations {

	private static final Map<String, MoBendsAnimation> BY_NAME = new LinkedHashMap<>();

	static {
		for (MoBendsAnimation a : new MoBendsAnimation[] {new Animation_Stand(), new Animation_Walk(), new Animation_Sneak(),
				new Animation_Sprint(), new Animation_Jump(), new Animation_Attack(), new Animation_Swimming(), new Animation_Bow(),
				new Animation_Riding(), new Animation_Mining(), new Animation_Axe()}) {
			BY_NAME.put(a.getName().toLowerCase(java.util.Locale.ROOT), a);
		}
	}

	private MoBendsAnimations() {
	}

	public static MoBendsAnimation get(String name) {
		return BY_NAME.get(name);
	}
}
