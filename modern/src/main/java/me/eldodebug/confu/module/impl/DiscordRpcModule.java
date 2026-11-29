package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.discord.DiscordRPC;
import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.StringSetting;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.notification.NotificationType;

/** 1.8.9 DiscordRPCMod: rich presence through the user's own Discord application. */
public final class DiscordRpcModule extends Module {

	private final DiscordRPC discord = new DiscordRPC();
	private final StringSetting appId = string("app_id", "tt:DISCORD_APP_ID", "");

	public DiscordRpcModule() {
		super("discord_rpc", Category.OTHER, "tt:DISCORD_RPC", "tt:DISCORD_RPC_DESCRIPTION");
	}

	private String lastId;

	@Override
	public void onTick() {
		String id = appId.get().trim();
		if (id.equals(lastId)) {
			return;
		}
		stop();
		lastId = id;
		long parsed;
		try {
			if (!id.matches("[0-9]{17,20}")) {
				throw new NumberFormatException();
			}
			parsed = Long.parseUnsignedLong(id);
			if (parsed == 0L) {
				throw new NumberFormatException();
			}
		} catch (NumberFormatException e) {
			Glide.getInstance().getNotificationManager().post("Discord RPC",
					"Set your Discord Application ID in this mod's settings", NotificationType.WARNING);
			return;
		}
		discord.start(parsed);
	}

	@Override
	protected void onDisable() {
		lastId = null;
		stop();
	}

	private void stop() {
		if (discord.isStarted()) {
			discord.stop();
		}
	}
}
