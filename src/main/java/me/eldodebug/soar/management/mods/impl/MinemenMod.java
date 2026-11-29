package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventReceivePacket;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.utils.ServerUtils;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.event.ClickEvent;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.IChatComponent;

public class MinemenMod extends Mod {

	private BooleanSetting autoPlaySetting = new BooleanSetting(TranslateText.AUTO_PLAY, this, false);
	
	public MinemenMod() {
		super(TranslateText.MINEMEN, TranslateText.MINEMEN_DESCRIPTION, ModCategory.OTHER);
	}

	@EventTarget
	public void onReceivePacket(EventReceivePacket event) {
		if (!autoPlaySetting.isToggled() || !ServerUtils.isMinemen() || !(event.getPacket() instanceof S02PacketChat)) {
			return;
		}
		S02PacketChat packet = (S02PacketChat) event.getPacket();
		for (IChatComponent part : packet.getChatComponent()) {
			ClickEvent click = part.getChatStyle().getChatClickEvent();
			if (click != null && click.getAction() == ClickEvent.Action.RUN_COMMAND
					&& (click.getValue().equals("/requeue") || click.getValue().startsWith("/requeue "))) {
				NetworkManager connection = event.getConnection();
				mc.addScheduledTask(() -> {
					NetHandlerPlayClient handler = mc.getNetHandler();
					if (isToggled() && autoPlaySetting.isToggled() && ServerUtils.isMinemen()
							&& handler != null && handler.getNetworkManager() == connection && connection.isChannelOpen()
							&& mc.thePlayer != null) {
						mc.thePlayer.sendChatMessage("/requeue");
					}
				});
				return;
			}
		}
	}
}
