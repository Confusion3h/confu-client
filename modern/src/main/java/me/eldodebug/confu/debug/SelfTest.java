package me.eldodebug.confu.debug;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.BooleanSetting;
import me.eldodebug.confu.module.setting.ColorSetting;
import me.eldodebug.confu.module.setting.ComboSetting;
import me.eldodebug.confu.module.setting.NumberSetting;
import me.eldodebug.confu.module.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Developer-only in-game smoke test. Enabled with -Dconfu.selftest=/output/dir; does nothing otherwise.
 * Once in a world it enables every module one at a time, runs it for a while, cycles every setting
 * through its values, screenshots it, and records any exception the module threw (see ModuleManager).
 * Optional -Dconfu.selftest.only=id1,id2 restricts the run.
 */
public final class SelfTest {

	private static final String DIR = System.getProperty("confu.selftest");
	private static final String ONLY = System.getProperty("confu.selftest.only", "");

	public static boolean active() {
		return DIR != null;
	}

	private static final List<Runnable> steps = new ArrayList<>();
	private static int wait = 200;
	private static int index;
	private static boolean built;
	private static Module current;
	private static final List<String> currentErrors = new ArrayList<>();

	private SelfTest() {
	}

	/** Called by ModuleManager when a module throws. */
	public static void error(Module module, String where, Throwable t) {
		String line = module.id() + " @" + where + ": " + t;
		if (current == module || current == null) {
			currentErrors.add(line);
		}
		log("ERROR " + line);
	}

	private static void log(String s) {
		if (DIR == null) return;
		try {
			File f = new File(DIR, "selftest.log");
			f.getParentFile().mkdirs();
			Files.writeString(f.toPath(), s + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException ignored) {
		}
		System.out.println("[SELFTEST] " + s);
	}

	private static void shot(String name) {
		MinecraftClient mc = MinecraftClient.getInstance();
		ScreenshotRecorder.saveScreenshot(new File(DIR), name.replaceAll("[^A-Za-z0-9_.-]", "_") + ".png", mc.getFramebuffer(), msg -> {});
	}

	/** A 160x90 gradient PNG with a white frame, used for image settings. */
	private static File fixtureImage() {
		File f = new File(DIR, "fixture.png");
		if (!f.isFile()) {
			java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(160, 90, java.awt.image.BufferedImage.TYPE_INT_ARGB);
			for (int y = 0; y < 90; y++) {
				for (int x = 0; x < 160; x++) {
					boolean frame = x < 4 || y < 4 || x > 155 || y > 85;
					img.setRGB(x, y, frame ? 0xFFFFFFFF : 0xFF000000 | (x * 255 / 160) << 16 | (y * 255 / 90) << 8 | 0x80);
				}
			}
			try {
				javax.imageio.ImageIO.write(img, "png", f);
			} catch (IOException ignored) {
			}
		}
		return f;
	}

	private static void build() {
		List<Module> mods = ConfuClient.get().modules().all();
		for (Module m : mods) {
			if (!ONLY.isEmpty() && !(("," + ONLY + ",").contains("," + m.id() + ","))) continue;
			steps.add(() -> {
				current = m;
				currentErrors.clear();
				if (MinecraftClient.getInstance().currentScreen != null) MinecraftClient.getInstance().setScreen(null);
				log("BEGIN " + m.id() + " (" + m.name() + ") settings=" + m.settings().size());
				m.setEnabled(true);
				wait = 60;
			});
			steps.add(() -> { shot(m.id()); wait = 5; });
			if (m.keybind() != null && m.keybind().bound()) {
				steps.add(() -> { me.eldodebug.confu.util.Keys.forcedDown = m.keybind().code(); wait = 30; });
				steps.add(() -> { shot(m.id() + "_key"); wait = 2; });
				steps.add(() -> { me.eldodebug.confu.util.Keys.forcedDown = me.eldodebug.confu.util.Keys.NONE; wait = 10; });
			}
			for (Setting<?> s : m.settings()) {
				if (s instanceof me.eldodebug.confu.module.setting.FileSetting fs) {
					steps.add(() -> { fs.setFile(fixtureImage()); wait = 20; });
					steps.add(() -> { shot(m.id() + "_" + s.key()); wait = 2; });
					steps.add(() -> { fs.setFile(new File(DIR, "missing.png")); wait = 4; });
				}
				for (Runnable r : variants(s)) {
					steps.add(() -> {
						try {
							r.run();
						} catch (Throwable t) {
							error(m, "setting " + s.key(), t);
						}
						wait = 4;
					});
				}
				steps.add(() -> { s.reset(); wait = 1; });
			}
			steps.add(() -> {
				m.setEnabled(false);
				wait = 10;
			});
			steps.add(() -> {
				log((currentErrors.isEmpty() ? "PASS " : "FAIL ") + m.id() + (currentErrors.isEmpty() ? "" : " " + currentErrors));
				current = null;
				wait = 1;
			});
		}
		steps.add(() -> { log("DONE"); wait = 40; });
		steps.add(() -> MinecraftClient.getInstance().scheduleStop());
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static List<Runnable> variants(Setting<?> s) {
		List<Runnable> out = new ArrayList<>();
		if (s instanceof BooleanSetting b) {
			out.add(b::toggle);
		} else if (s instanceof NumberSetting n) {
			out.add(() -> n.set(n.min()));
			out.add(() -> n.set(n.max()));
		} else if (s instanceof ComboSetting c) {
			for (String o : c.options()) out.add(() -> c.set(o));
		} else if (s instanceof ColorSetting c) {
			out.add(() -> ((Setting) c).set(0x80FF0000));
		} else if (s instanceof me.eldodebug.confu.module.setting.StringSetting t) {
			out.add(() -> t.set("SelfTest"));
		}
		return out;
	}

	public static void tick(MinecraftClient mc) {
		if (DIR == null) return;
		if (mc.world == null || mc.player == null) return;
		if (!built) {
			built = true;
			for (Module m : ConfuClient.get().modules().all()) m.setEnabled(false);
			mc.options.hudHidden = false;
			build();
			log("START modules=" + steps.size());
		}
		if (wait-- > 0) return;
		if (index < steps.size()) {
			Runnable r = steps.get(index++);
			try {
				r.run();
			} catch (Throwable t) {
				if (current != null) error(current, "step", t);
				wait = 2;
			}
		}
	}
}
