package me.eldodebug.confu.module.impl;

import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.BooleanSetting;
import me.eldodebug.confu.module.setting.NumberSetting;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * 1.8.9 HypixelMod: Auto GG (on the win/lose title), Auto GL (on "The game starts in 5"),
 * Auto Play (re-sends the last /play command after the game ends), Auto Tip every 20 minutes
 * and Anti L (hides chat lines that are just "L"). Only active on hypixel.net.
 */
public final class HypixelModule extends Module {

	private static final Pattern ANTI_L = Pattern.compile(".*\\b[Ll]+\\b.*");
	private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(r -> {
		Thread t = new Thread(r, "Confu Hypixel");
		t.setDaemon(true);
		return t;
	});

	private final BooleanSetting autoGg = bool("autogg", "tt:AUTO_GG", false);
	private final NumberSetting autoGgDelay = number("autogg_delay", "tt:AUTO_GG_DELAY", 3, 0, 5, 1);
	private final BooleanSetting autoGl = bool("autogl", "tt:AUTO_GL", false);
	private final NumberSetting autoGlDelay = number("autogl_delay", "tt:AUTO_GL_DELAY", 1, 0, 5, 1);
	private final BooleanSetting autoPlay = bool("autoplay", "tt:AUTO_PLAY", false);
	private final NumberSetting autoPlayDelay = number("autoplay_delay", "tt:AUTO_PLAY_DELAY", 3, 0, 5, 1);
	private final BooleanSetting autoTip = bool("autotip", "tt:AUTO_TIP", true);
	private final BooleanSetting antiL = bool("antil", "tt:ANTI_L", false);

	private volatile String lastPlayCommand = "play solo_normal";
	private volatile int generation;
	private long tipTimer = System.currentTimeMillis();
	private static boolean hooked;

	public HypixelModule() {
		super("hypixel", Category.OTHER, "tt:HYPIXEL", "tt:HYPIXEL_DESCRIPTION");
	}

	public static HypixelModule get() {
		ConfuClient client = ConfuClient.get();
		return client == null || client.modules() == null ? null : client.modules().get(HypixelModule.class);
	}

	@Override
	protected void onEnable() {
		if (!hooked) {
			hooked = true;
			ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
				HypixelModule m = get();
				return m == null || overlay || m.onChat(message.getString());
			});
			ClientSendMessageEvents.COMMAND.register(command -> {
				HypixelModule m = get();
				if (m != null && command.startsWith("play ")) {
					m.lastPlayCommand = command;
				}
			});
		}
		tipTimer = System.currentTimeMillis();
	}

	@Override
	protected void onDisable() {
		generation++;
	}

	public static boolean onHypixel() {
		net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
		ServerInfo server = mc.getCurrentServerEntry();
		if (mc.getNetworkHandler() == null || server == null || server.address == null) {
			return false;
		}
		String host = ServerAddress.parse(server.address.trim()).getAddress().toLowerCase(Locale.ROOT);
		if (host.endsWith(".")) {
			host = host.substring(0, host.length() - 1);
		}
		return host.equals("hypixel.net") || host.endsWith(".hypixel.net");
	}

	@Override
	public void onTick() {
		if (!onHypixel() || mc.player == null) {
			tipTimer = System.currentTimeMillis();
			return;
		}
		if (autoTip.enabled() && System.currentTimeMillis() - tipTimer > 20 * 60 * 1000L) {
			mc.player.networkHandler.sendChatCommand("tip all");
			tipTimer = System.currentTimeMillis();
		}
	}

	/** @return false to hide the chat line. */
	private boolean onChat(String text) {
		if (!isEnabled() || !onHypixel()) {
			return true;
		}
		if (autoGl.enabled() && text.contains("The game starts in 5")) {
			schedule("achat gl", autoGl, autoGlDelay);
		}
		return !(antiL.enabled() && ANTI_L.matcher(text).find());
	}

	/** Called from InGameHud#setTitle. The 1.8.9 check was a bold gold title (win/lose screens). */
	public void onTitle(Text title) {
		if (!isEnabled() || !onHypixel() || title == null) {
			return;
		}
		net.minecraft.text.Style[] first = new net.minecraft.text.Style[1];
		title.visit((style, segment) -> {
			if (!segment.isBlank()) {
				first[0] = style;
				return java.util.Optional.of(Boolean.TRUE);
			}
			return java.util.Optional.empty();
		}, net.minecraft.text.Style.EMPTY);
		net.minecraft.text.Style style = first[0] == null ? title.getStyle() : first[0];
		String plain = title.getString().trim();
		boolean goldBold = style.getColor() != null
				&& style.getColor().equals(net.minecraft.text.TextColor.fromFormatting(Formatting.GOLD)) && style.isBold();
		boolean redY = plain.startsWith("Y") && style.getColor() != null
				&& style.getColor().equals(net.minecraft.text.TextColor.fromFormatting(Formatting.RED)) && style.isBold();
		if (goldBold && autoGg.enabled()) {
			schedule("achat gg", autoGg, autoGgDelay);
		}
		if ((goldBold || redY) && autoPlay.enabled()) {
			schedule(lastPlayCommand, autoPlay, autoPlayDelay);
		}
	}

	private void schedule(String command, BooleanSetting setting, NumberSetting delay) {
		ClientPlayNetworkHandler handler = mc.getNetworkHandler();
		int gen = generation;
		SCHEDULER.schedule(() -> mc.execute(() -> {
			if (gen == generation && isEnabled() && setting.enabled() && onHypixel()
					&& mc.getNetworkHandler() == handler && handler != null && mc.player != null) {
				handler.sendChatCommand(command);
			}
		}), delay.getInt(), TimeUnit.SECONDS);
	}
}
