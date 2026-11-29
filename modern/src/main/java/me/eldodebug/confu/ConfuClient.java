package me.eldodebug.confu;

import me.eldodebug.confu.config.ConfuConfig;
import me.eldodebug.confu.cosmetic.CosmeticRegistry;
import me.eldodebug.soar.gui.CarpyyWelcomeScreen;
import me.eldodebug.confu.lang.Lang;
import me.eldodebug.confu.module.ModuleManager;
import me.eldodebug.confu.module.impl.*;
import me.eldodebug.confu.module.impl.FreelookModule;
import me.eldodebug.confu.module.impl.KeystrokesModule;
import me.eldodebug.confu.module.impl.ZoomModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConfuClient implements ClientModInitializer {

	public static final String MOD_ID = "confu";
	public static final Logger LOGGER = LoggerFactory.getLogger("Confu");

	private static ConfuClient instance;

	private ConfuConfig config;
	private ModuleManager modules;
	private KeyBinding menuKey;
	/** 1.8.9 Settings > Appearance > HUD Theme, shared by every HUD mod. */
	private final me.eldodebug.confu.module.setting.ComboSetting hudTheme = new me.eldodebug.confu.module.setting.ComboSetting(
			"hud_theme", "tt:HUD_THEME", "normal", java.util.List.of("normal", "glow", "outline", "vanilla", "outline_glow",
					"vanilla_glow", "shadow", "dark", "light", "rect", "modern", "text", "gradient_simple"));

	public me.eldodebug.confu.module.setting.ComboSetting hudTheme() {
		return hudTheme;
	}

	public static ConfuClient get() {
		return instance;
	}

	public ModuleManager modules() {
		return modules;
	}

	public ConfuConfig config() {
		return config;
	}

	public KeyBinding menuKey() {
		return menuKey;
	}

	public String version() {
		return FabricLoader.getInstance().getModContainer(MOD_ID)
				.map(container -> container.getMetadata().getVersion().getFriendlyString())
				.orElse("dev");
	}

	@Override
	public void onInitializeClient() {
		instance = this;

		config = ConfuConfig.load(FabricLoader.getInstance().getConfigDir().resolve("confu-modern.json"));
		Lang.setLanguage(config.language(Lang.detectFromGame()));

		modules = new ModuleManager();
		modules.register(new ZoomModule());
		modules.register(new FreelookModule());
		modules.register(new CrosshairModule());
		modules.register(new KeystrokesModule());
		modules.register(new CpsModule());
		modules.register(new FpsModule());
		modules.register(new PingModule());
		modules.register(new CoordsModule());
		modules.register(new ClockModule());
		modules.register(new ArmorStatusModule());
		modules.register(new ToggleSprintModule());
		modules.register(new FullbrightModule());
		modules.register(new ReachDisplayModule());
		modules.register(new HealthDisplayModule());
		modules.register(new DayCounterModule());
		modules.register(new MemoryUsageModule());
		modules.register(new ComboCounterModule());
		modules.register(new NameDisplayModule());
		modules.register(new PlayTimeDisplayModule());
		modules.register(new PlayerCounterModule());
		modules.register(new PotionCounterModule());
		modules.register(new ServerIpDisplayModule());
		modules.register(new WeatherDisplayModule());
		modules.register(new SpeedometerModule());
		modules.register(new StopwatchModule());
		modules.register(new CompassModule());
		modules.register(new PotionStatusModule());
		modules.register(new BlockInfoModule());
		modules.register(new ChunkBordersModule());
		modules.register(new HitBoxModule());
		modules.register(new ToggleSneakModule());
		modules.register(new ArrayListModule());
		modules.register(new SessionInfoModule());
		modules.register(new CalendarModule());
		modules.register(new MinimalViewBobbingModule());
		modules.register(new MinimalDamageShakeModule());
		modules.register(new TimeChangerModule());
		modules.register(new FovModifierModule());
		modules.register(new NameProtectModule());
		modules.register(new TntTimerModule());
		modules.register(new DamageTiltModule());
		modules.register(new BorderlessFullscreenModule());
		modules.register(new WeatherChangerModule());
		modules.register(new BowZoomModule());
		modules.register(new FarCameraModule());
		modules.register(new FpsLimiterModule());
		modules.register(new AutoTextModule());
		modules.register(new SlowSwingModule());
		modules.register(new ClearWaterModule());
		modules.register(new OverlayEditorModule());
		modules.register(new HorseStatsModule());
		modules.register(new PackDisplayModule());
		modules.register(new TaplookModule());
		modules.register(new RawInputModule());
		modules.register(new ClientSpooferModule());
		modules.register(new FpsSpooferModule());
		modules.register(new SkinProtectModule());
		modules.register(new AsyncScreenshotModule());
		modules.register(new HitColorModule());
		modules.register(new DamageTintModule());
		modules.register(new BlockOverlayModule());
		modules.register(new MouseStrokesModule());
		modules.register(new BossHealthModule());
		modules.register(new ScoreboardModule());
		modules.register(new FpsBoostModule());
		modules.register(new QuickSwitchModule());
		modules.register(new Items2DModule());
		modules.register(new ItemPhysicsModule());
		modules.register(new GlintColorModule());
		modules.register(new SoundModifierModule());
		modules.register(new KillSoundsModule());
		modules.register(new ReachCirclesModule());
		modules.register(new BreadcrumbsModule());
		modules.register(new AppleSkinModule());
		modules.register(new JumpCircleModule());
		modules.register(new TargetInfoModule());
		modules.register(new InventoryDisplayModule());
		modules.register(new ImageDisplayModule());
		modules.register(new GodbridgeAssistModule());
		modules.register(new WaypointModule());
		modules.register(new NametagModule());
		modules.register(new TabEditorModule());
		modules.register(new SoundSubtitlesModule());
		modules.register(new UhcOverlayModule());
		modules.register(new HypixelModule());
		modules.register(new HypixelQuickPlayModule());
		modules.register(new MinemenModule());
		modules.register(new AnimationsModule());
		modules.register(new BloodParticlesModule());
		modules.register(new ChatModule());
		modules.register(new ChatTranslateModule());
		modules.register(new ClearGlassModule());
		modules.register(new ColorSaturationModule());
		modules.register(new CustomHeldItemsModule());
		modules.register(new DamageParticlesModule());
		modules.register(new DiscordRpcModule());
		modules.register(new EarsModule());
		modules.register(new EntityCullingModule());
		modules.register(new FemaleGenderModule());
		modules.register(new InventoryModule());
		modules.register(new ItemInfoModule());
		modules.register(new KillEffectsModule());
		modules.register(new MechvibesModule());
		modules.register(new MinimapModule());
		modules.register(new MoBendsModule());
		modules.register(new ModernHotbarModule());
		modules.register(new MotionBlurModule());
		modules.register(new ParticleCustomizerModule());
		modules.register(new PlayerDisplayModule());
		modules.register(new PlayerListModule());
		modules.register(new PlayerPredicatorModule());
		modules.register(new ProjectileTrailModule());
		modules.register(new RearviewModule());
		modules.register(new ShinyPotsModule());
		modules.register(new Skin3DModule());
		modules.register(new TargetIndicatorModule());
		modules.register(new WaveyCapesModule());
		modules.register(new TotemCounterModule());
		modules.register(new ElytraStatusModule());
		modules.register(new MusicPlayerModule());
		modules.register(new CapeModule());
		modules.load(config);
		com.google.gson.JsonElement ui = config.modules().get("_ui");
		if (ui != null && ui.isJsonObject()) {
			hudTheme.read(ui.getAsJsonObject());
		}

		menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.confu.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.confu"));

		// 1.8.9 GUI texts (TranslateText) follow the saved language from the first frame on
		me.eldodebug.soar.Glide.getInstance().getLanguageManager();

		CosmeticRegistry.register();
		ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
		// 1.8.9 GlideHandler.onJoinServer: a profile with a server IP loads itself on join
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			modules.get(SessionInfoModule.class).onJoinedServer();
			net.minecraft.client.network.ServerInfo server = client.getCurrentServerEntry();
			if (server == null) {
				return;
			}
			me.eldodebug.soar.Glide glide = me.eldodebug.soar.Glide.getInstance();
			for (me.eldodebug.soar.management.profile.Profile p : glide.getProfileManager().getProfiles()) {
				if (!p.getServerIp().isEmpty() && server.address.toLowerCase().contains(p.getServerIp().toLowerCase())) {
					glide.getModManager().disableAll();
					glide.getProfileManager().load(p.getJsonFile());
					break;
				}
			}
		});
		HudRenderCallback.EVENT.register((context, tickDelta) -> modules.renderHud(context, tickDelta));
	}

	private void onClientTick(MinecraftClient client) {
		me.eldodebug.confu.debug.SelfTest.tick(client);
		while (menuKey.wasPressed()) {
			if (client.currentScreen == null) {
				client.setScreen(me.eldodebug.soar.Glide.getInstance().getModMenu());
			}
		}
		me.eldodebug.confu.util.CombatHooks.tick(client.world);
		modules.tick();
		CarpyyWelcomeScreen.showWhenReady();
	}

	public void saveConfig() {
		modules.save(config);
		com.google.gson.JsonObject ui = new com.google.gson.JsonObject();
		hudTheme.write(ui);
		config.modules().add("_ui", ui);
		config.save();
	}
}
