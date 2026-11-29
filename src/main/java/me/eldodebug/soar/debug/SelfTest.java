package me.eldodebug.soar.debug;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.mods.HUDMod;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModManager;
import me.eldodebug.soar.management.mods.settings.Setting;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.mods.settings.impl.ColorSetting;
import me.eldodebug.soar.management.mods.settings.impl.ComboSetting;
import me.eldodebug.soar.management.mods.settings.impl.ImageSetting;
import me.eldodebug.soar.management.mods.settings.impl.KeybindSetting;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.management.mods.settings.impl.SoundSetting;
import me.eldodebug.soar.management.mods.settings.impl.TextSetting;
import me.eldodebug.soar.management.mods.settings.impl.combo.Option;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ScreenShotHelper;

import org.lwjgl.input.Keyboard;

/** Developer smoke test driven by the client tick. */
public final class SelfTest {
	private static final String DIRECTORY = System.getProperty("confu.selftest");
	private static final SelfTest INSTANCE = DIRECTORY == null ? null : new SelfTest();

	private final Queue<Runnable> steps = new ArrayDeque<>();
	private final List<Mod> originallyEnabled = new ArrayList<>();
	private final Set<Mod> failures = Collections.newSetFromMap(new ConcurrentHashMap<Mod, Boolean>());
	private final List<Runnable> settingRestores = new ArrayList<>();
	private final List<Runnable> hudRestores = new ArrayList<>();
	private volatile Path output;
	private Path fixtureDirectory;
	private File imageFixture, soundFixture;
	private WorldClient world;
	private Mod current;
	private boolean hudHidden;
	private boolean finished;
	private boolean logErrorReported;
	private int wait = 40;
	private int ticksWithoutPlayer;

	private SelfTest() {}

	public static boolean active() {
		return INSTANCE != null;
	}

	public static boolean handlerDisabled(Mod mod) {
		return INSTANCE.failures.contains(mod);
	}

	public static void handlerFailed(Mod mod, String handler, Throwable error) {
		SelfTest test = INSTANCE;
		test.record(mod, handler, error);
		Minecraft mc = Minecraft.getMinecraft();
		mc.addScheduledTask(() -> {
			if (mod.isToggled()) {
				test.setEnabled(mod, false);
			}
		});
	}

	public static void tick(Minecraft mc) {
		if (active() && !INSTANCE.finished) {
			INSTANCE.advance(mc);
		}
	}

	private void advance(Minecraft mc) {
		if (world == null) {
			if (mc.theWorld == null || mc.thePlayer == null) {
				wait = 40;
				return;
			}
			if (wait-- > 0) {
				return;
			}
			try {
				start(mc);
			} catch (Exception e) {
				record(null, "start", e);
				finish(mc);
			}
			return;
		}

		ticksWithoutPlayer = mc.thePlayer == null ? ticksWithoutPlayer + 1 : 0;
		if (mc.theWorld != world || ticksWithoutPlayer >= 200) {
			record(current, "lost the test world or player", null);
			if (current != null) {
				log("FAIL " + id(current));
			}
			finish(mc);
			return;
		}
		if (mc.thePlayer == null || wait-- > 0) {
			return;
		}
		Runnable step = steps.poll();
		if (step == null) {
			finish(mc);
			return;
		}
		try {
			step.run();
		} catch (Throwable error) {
			record(current, "step", error);
			if (current != null && current.isToggled()) {
				setEnabled(current, false);
			}
		}
	}

	private void start(Minecraft mc) throws IOException {
		output = Paths.get(DIRECTORY);
		Files.createDirectories(output.resolve("screenshots"));
		fixtureDirectory = Files.createTempDirectory("confu-189-selftest-");
		imageFixture = fixtureDirectory.resolve("image.png").toFile();
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = image.createGraphics();
		try {
			graphics.setColor(Color.ORANGE);
			graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
		} finally {
			graphics.dispose();
		}
		ImageIO.write(image, "png", imageFixture);
		soundFixture = fixtureDirectory.resolve("sound.wav").toFile();
		try (InputStream sound = SelfTest.class.getResourceAsStream("/assets/minecraft/soar/audio/oof.wav")) {
			if (sound == null) {
				throw new IOException("Missing bundled self-test sound fixture");
			}
			Files.copy(sound, soundFixture.toPath());
		}

		world = mc.theWorld;
		hudHidden = mc.gameSettings.hideGUI;
		closeScreen(mc);
		mc.gameSettings.hideGUI = false;

		ModManager manager = Glide.getInstance().getModManager();
		for (Mod mod : manager.getMods()) {
			if (mod instanceof HUDMod) {
				saveHudLayout((HUDMod) mod);
			}
			if (mod.isToggled()) {
				originallyEnabled.add(mod);
				setEnabled(mod, false);
			}
		}

		Set<String> only = new HashSet<>(Arrays.asList(System.getProperty("confu.selftest.only", "").split(",")));
		int count = 0;
		for (Mod mod : manager.getMods()) {
			if (only.contains("") || only.contains(id(mod))) {
				queueMod(mc, mod, manager.getSettingsByMod(mod));
				count++;
			}
		}
		log("START modules=" + count);
		if (count == 0) {
			record(null, "no selected mod IDs found", null);
		}
	}

	private void queueMod(Minecraft mc, Mod mod, List<Setting> settings) {
		steps.add(() -> {
			current = mod;
			settingRestores.clear();
			closeScreen(mc);
			log("BEGIN " + id(mod));
			setEnabled(mod, true);
			if (!mod.isToggled() && !failures.contains(mod)) {
				record(mod, "enable was rejected", null);
			}
			wait = 20;
		});

		steps.add(() -> {
			try {
				screenshot(mc, mod);
			} catch (IOException e) {
				record(mod, "screenshot", e);
				setEnabled(mod, false);
			}
			wait = 3;
		});

		if (settings != null) {
			for (Setting setting : settings) {
				queueSetting(mod, setting);
			}
		}
		steps.add(() -> {
			if (!mod.isToggled() && !failures.contains(mod)) {
				record(mod, "disabled during test", null);
			}
			setEnabled(mod, false);
			wait = 3;
		});
		steps.add(() -> {
			log((failures.contains(mod) ? "FAIL " : "PASS ") + id(mod));
			current = null;
		});
	}

	private void queueSetting(Mod mod, Setting setting) {
		List<Runnable> variants = new ArrayList<>();
		Runnable restore;
		if (setting instanceof BooleanSetting) {
			BooleanSetting value = (BooleanSetting) setting;
			boolean original = value.isToggled();
			variants.add(() -> value.setToggled(!original));
			restore = () -> value.setToggled(original);
		} else if (setting instanceof NumberSetting) {
			NumberSetting value = (NumberSetting) setting;
			double original = value.getValue();
			variants.add(() -> value.setValue(value.getMinValue()));
			variants.add(() -> value.setValue(value.getMaxValue()));
			restore = () -> value.setValue(original);
		} else if (setting instanceof ComboSetting) {
			ComboSetting value = (ComboSetting) setting;
			Option original = value.getOption();
			for (Option option : value.getOptions()) {
				variants.add(() -> value.setOption(option));
			}
			restore = () -> value.setOption(original);
		} else if (setting instanceof ColorSetting) {
			ColorSetting value = (ColorSetting) setting;
			Color original = value.getColor();
			variants.add(() -> value.setColor(Color.ORANGE));
			restore = () -> value.setColor(original);
		} else if (setting instanceof KeybindSetting) {
			KeybindSetting value = (KeybindSetting) setting;
			int original = value.getKeyCode();
			variants.add(() -> value.setKeyCode(Keyboard.KEY_NONE));
			variants.add(() -> value.setKeyCode(Keyboard.KEY_F8));
			restore = () -> value.setKeyCode(original);
		} else if (setting instanceof TextSetting) {
			TextSetting value = (TextSetting) setting;
			String original = value.getText();
			variants.add(() -> value.setText("Confu self-test"));
			restore = () -> value.setText(original);
		} else if (setting instanceof ImageSetting) {
			ImageSetting value = (ImageSetting) setting;
			File original = value.getImage();
			variants.add(() -> value.setImage(imageFixture));
			variants.add(() -> value.setImage(null));
			restore = () -> value.setImage(original);
		} else if (setting instanceof SoundSetting) {
			SoundSetting value = (SoundSetting) setting;
			File original = value.getSound();
			variants.add(() -> value.setSound(soundFixture));
			variants.add(() -> value.setSound(null));
			restore = () -> value.setSound(original);
		} else {
			return;
		}

		steps.add(() -> settingRestores.add(restore));
		for (Runnable variant : variants) {
			steps.add(() -> {
				try {
					variant.run();
				} catch (Throwable error) {
					record(mod, "setting " + setting.getNameKey(), error);
					setEnabled(mod, false);
				}
				wait = 2;
			});
		}
		steps.add(() -> {
			restore.run();
			settingRestores.remove(restore);
		});
	}

	private void screenshot(Minecraft mc, Mod mod) throws IOException {
		String name = id(mod) + ".png";
		Path path = output.resolve("screenshots").resolve(name);
		Files.deleteIfExists(path);
		IChatComponent result = ScreenShotHelper.saveScreenshot(output.toFile(), name, mc.displayWidth, mc.displayHeight,
				mc.getFramebuffer());
		if (!Files.isRegularFile(path) || (result instanceof ChatComponentTranslation
				&& ((ChatComponentTranslation) result).getKey().equals("screenshot.failure"))) {
			throw new IOException(result.getUnformattedText());
		}
	}

	private void setEnabled(Mod mod, boolean enabled) {
		try {
			if (mod.isToggled() != enabled) {
				mod.setToggled(enabled);
			}
		} catch (Throwable error) {
			record(mod, enabled ? "enable" : "disable", error);
			if (enabled) {
				setEnabled(mod, false);
			}
		} finally {
			if (!mod.isToggled()) {
				Glide.getInstance().getEventManager().unregister(mod);
			}
		}
	}

	private void saveHudLayout(HUDMod mod) {
		int x = mod.getX();
		int y = mod.getY();
		int width = mod.getUnscaledWidth();
		int height = mod.getUnscaledHeight();
		float scale = mod.getScale();
		boolean draggable = mod.isDraggable();
		hudRestores.add(() -> {
			mod.setX(x);
			mod.setY(y);
			mod.setWidth(width);
			mod.setHeight(height);
			mod.setScale(scale);
			mod.setDraggable(draggable);
		});
	}

	private void finish(Minecraft mc) {
		finished = true;
		for (Runnable restore : settingRestores) {
			try {
				restore.run();
			} catch (Throwable error) {
				record(current, "restore setting", error);
			}
		}
		if (current != null) {
			setEnabled(current, false);
		}
		hudRestores.forEach(Runnable::run);
		for (Mod mod : originallyEnabled) {
			if (!failures.contains(mod)) {
				setEnabled(mod, true);
			}
		}
		if (world != null) {
			mc.gameSettings.hideGUI = hudHidden;
		}
		if (fixtureDirectory != null) {
			try {
				Files.deleteIfExists(fixtureDirectory.resolve("image.png"));
				Files.deleteIfExists(fixtureDirectory.resolve("sound.wav"));
				Files.deleteIfExists(fixtureDirectory);
			} catch (IOException e) {
				record(null, "remove fixtures", e);
			}
		}
		log("DONE");
		mc.shutdown();
	}

	private static void closeScreen(Minecraft mc) {
		if (mc.currentScreen != null) {
			mc.displayGuiScreen(null);
		}
	}

	private void record(Mod mod, String where, Throwable error) {
		if (mod != null) {
			failures.add(mod);
		}
		String label = "ERROR " + (mod == null ? "selftest" : id(mod)) + " @" + where;
		log(error == null ? label : label + " " + error);
		if (error != null) {
			StringWriter trace = new StringWriter();
			error.printStackTrace(new PrintWriter(trace));
			appendLog(trace.toString());
		}
	}

	private void log(String text) {
		System.out.println("[SELFTEST] " + text);
		appendLog(text + System.lineSeparator());
	}

	private synchronized void appendLog(String text) {
		if (output == null) {
			return;
		}
		try {
			Files.write(output.resolve("selftest.log"), text.getBytes(StandardCharsets.UTF_8),
					StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			if (!logErrorReported) {
				logErrorReported = true;
				System.out.println("[SELFTEST] Could not write selftest.log: " + e);
			}
		}
	}

	private static String id(Mod mod) {
		return mod.getNameKey().replaceAll("[^A-Za-z0-9_.-]", "_");
	}
}
