package me.eldodebug.confu.module.impl;

import java.util.ArrayList;
import java.util.List;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.BooleanSetting;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;

/**
 * 1.8.9 FPSBoostMod "Remove Bot": drops invisible remote players that are not in the tab list
 * (anticheat/NPC bots) from the client world. 1.8.9's "Chunk Delay" targeted the 1.8 chunk
 * uploader, which 1.20.1 does not have, so it is not offered here.
 */
public final class FpsBoostModule extends Module {

	private final BooleanSetting removeBot = bool("remove_bot", "tt:REMOVE_BOT", false);

	public FpsBoostModule() {
		super("fps_boost", Category.OTHER, "tt:FPS_BOOST", "tt:FPS_BOOST_DESCRIPTION");
	}

	@Override
	public void onTick() {
		if (!removeBot.enabled() || mc.world == null || mc.getNetworkHandler() == null || mc.isInSingleplayer()) {
			return;
		}
		List<Integer> remove = new ArrayList<>();
		for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
			if (player instanceof OtherClientPlayerEntity && player.isInvisible()
					&& mc.getNetworkHandler().getPlayerListEntry(player.getUuid()) == null) {
				remove.add(player.getId());
			}
		}
		for (int id : remove) {
			mc.world.removeEntity(id, Entity.RemovalReason.DISCARDED);
		}
	}
}
