package me.eldodebug.confu.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.config.ConfuConfig;
import me.eldodebug.confu.debug.SelfTest;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {

	private final List<Module> modules = new ArrayList<>();
	private boolean failedModulePendingSave;

	public <T extends Module> T register(T module) {
		modules.add(module);
		return module;
	}

	public List<Module> all() {
		return Collections.unmodifiableList(modules);
	}

	public List<Module> inCategory(Category category) {
		List<Module> out = new ArrayList<>();
		for (Module module : modules) {
			if (category == Category.ALL || module.category() == category) {
				out.add(module);
			}
		}
		return out;
	}

	public <T extends Module> T get(Class<T> type) {
		for (Module module : modules) {
			if (type.isInstance(module)) {
				return type.cast(module);
			}
		}
		throw new IllegalStateException("Module not registered: " + type.getName());
	}

	public void tick() {
		for (Module module : modules) {
			module.tickKeys();
			if (module.isEnabled()) {
				try {
					module.onTick();
				} catch (RuntimeException e) {
					fail(module, "tick", e);
				}
			}
		}
		if (failedModulePendingSave) {
			ConfuClient.get().saveConfig();
			failedModulePendingSave = false;
		}
	}

	public void renderHud(DrawContext context, float tickDelta) {
		for (Module module : modules) {
			if (module.isEnabled()) {
				try {
					module.renderHud(context, tickDelta);
				} catch (RuntimeException e) {
					fail(module, "renderHud", e);
				}
			}
		}
	}

	/** A mod that throws is switched off instead of crashing the game (one broken mod must not end the session). */
	private static void fail(Module module, String where, RuntimeException e) {
		reportFailure(module, where, e);
		module.setEnabled(false);
	}

	static void reportFailure(Module module, String where, RuntimeException e) {
		ConfuClient.LOGGER.error("Mod '{}' failed in {} and was disabled", module.id(), where, e);
		SelfTest.error(module, where, e);
		ConfuClient client = ConfuClient.get();
		if (client != null && client.modules() != null) {
			client.modules().failedModulePendingSave = true;
		}
	}

	public void load(ConfuConfig config) {
		JsonObject section = config.modules();
		for (Module module : modules) {
			JsonElement element = section.get(module.id());
			if (element != null && element.isJsonObject()) {
				try {
					module.read(element.getAsJsonObject());
				} catch (RuntimeException e) {
					fail(module, "config load", e);
				}
			}
		}
	}

	public void save(ConfuConfig config) {
		JsonObject section = config.modules();
		for (Module module : modules) {
			JsonObject json = new JsonObject();
			module.write(json);
			section.add(module.id(), json);
		}
	}
}
