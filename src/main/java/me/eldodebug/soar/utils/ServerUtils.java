package me.eldodebug.soar.utils;

import java.util.Locale;

import com.google.common.net.HostAndPort;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;

public class ServerUtils {

	private static Minecraft mc = Minecraft.getMinecraft();
	
	public static boolean isInTablist(Entity entity) {
		NetHandlerPlayClient handler = mc.getNetHandler();
		return isJoinServer() && handler != null && handler.getPlayerInfo(entity.getUniqueID()) != null;
	}
	
	public static boolean isJoinServer() {
		return !mc.isSingleplayer() && mc.getCurrentServerData() != null;
	}
	
	public static String getServerIP() {
		
		String ip;
		
		if(isJoinServer()) {
			ip = mc.getCurrentServerData().serverIP;
		}else {
			ip = "Single Player";
		}
		
		return ip;
	}
	
	public static int getPing() {
		if(mc.isSingleplayer() || !isJoinServer()) {
			return 0;
		}else {
			// ServerData.pingToServer is only filled by the multiplayer server-list
			// pinger, so it stays -1 on direct connect / quick join. The live value
			// is the tab-list latency the server sends for our own player.
			if(mc.thePlayer != null && mc.getNetHandler() != null) {
				NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
				if(info != null && info.getResponseTime() > 0) {
					return info.getResponseTime();
				}
			}
			long listPing = mc.getCurrentServerData().pingToServer;
			return listPing > 0 ? (int) listPing : 0;
		}
	}
	
	public static boolean isHypixel() {
		return isServerDomain("hypixel.net");
	}
	
	public static boolean isMinemen() {
		return isServerDomain("minemen.club");
	}

	private static boolean isServerDomain(String domain) {
		ServerData server = mc.getCurrentServerData();
		if (mc.isSingleplayer() || server == null || server.serverIP == null) {
			return false;
		}
		try {
			String host = HostAndPort.fromString(server.serverIP).getHostText().toLowerCase(Locale.ROOT);
			if (host.endsWith(".")) {
				host = host.substring(0, host.length() - 1);
			}
			return host.equals(domain) || host.endsWith("." + domain);
		} catch (IllegalArgumentException e) {
			return false;
		}
	}
}
