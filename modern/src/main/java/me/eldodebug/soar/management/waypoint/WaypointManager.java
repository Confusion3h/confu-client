package me.eldodebug.soar.management.waypoint;

import java.awt.Color;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.utils.ColorUtils;
import me.eldodebug.soar.utils.JsonUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.util.WorldSavePath;

/** 1.8.9 WaypointManager: waypoints per server/world/dimension, saved to glide/Waypoint.json. */
public class WaypointManager {

	private static WaypointManager instance;

	private final ArrayList<Waypoint> waypoints = new ArrayList<Waypoint>();
	private final File file;

	public static WaypointManager get() {
		if (instance == null) {
			instance = new WaypointManager();
		}
		return instance;
	}

	private WaypointManager() {
		file = new File(Glide.getInstance().getFileManager().getGlideDir(), "Waypoint.json");
		Glide.getInstance().getFileManager().createFile(file);
		load();
	}

	private void load() {
		try (FileReader reader = new FileReader(file)) {
			Gson gson = new Gson();
			JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);
			if (jsonObject == null) {
				return;
			}
			JsonArray jsonArray = JsonUtils.getArrayProperty(jsonObject, "Waypoints");
			if (jsonArray == null) {
				return;
			}
			for (JsonElement element : jsonArray) {
				if (!element.isJsonObject()) {
					continue;
				}
				JsonObject w = element.getAsJsonObject();
				waypoints.add(new Waypoint(JsonUtils.getStringProperty(w, "World", ""),
						JsonUtils.getStringProperty(w, "Name", ""),
						JsonUtils.getDoubleProperty(w, "X", 0),
						JsonUtils.getDoubleProperty(w, "Y", 0),
						JsonUtils.getDoubleProperty(w, "Z", 0),
						ColorUtils.getColorByInt(JsonUtils.getIntProperty(w, "Color", Color.RED.getRGB()))));
			}
		} catch (Exception e) {
		}
	}

	public void save() {
		try (FileWriter writer = new FileWriter(file)) {
			JsonObject jsonObject = new JsonObject();
			JsonArray jsonArray = new JsonArray();
			for (Waypoint waypoint : waypoints) {
				JsonObject w = new JsonObject();
				w.addProperty("World", waypoint.getWorld());
				w.addProperty("Name", waypoint.getName());
				w.addProperty("X", waypoint.getX());
				w.addProperty("Y", waypoint.getY());
				w.addProperty("Z", waypoint.getZ());
				w.addProperty("Color", waypoint.getColor().getRGB());
				jsonArray.add(w);
			}
			jsonObject.add("Waypoints", jsonArray);
			new Gson().toJson(jsonObject, writer);
		} catch (Exception e) {
		}
	}

	/** "server-<ip>-<dimension>" or "local-<world folder>-<dimension>", like 1.8.9. */
	public String getWorld() {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null) {
			return "";
		}
		String dimension = mc.world.getRegistryKey().getValue().toString();
		ServerInfo server = mc.getCurrentServerEntry();
		if (mc.getServer() != null) {
			String folder;
			try {
				folder = mc.getServer().getSavePath(WorldSavePath.ROOT).normalize().getFileName().toString();
			} catch (RuntimeException e) {
				folder = "world";
			}
			return "local-" + folder + "-" + dimension;
		}
		return "server-" + (server == null ? "unknown" : server.address) + "-" + dimension;
	}

	public ArrayList<Waypoint> getWaypoints() {
		return waypoints;
	}

	public void addWaypoint(String name, double x, double y, double z, Color color) {
		waypoints.add(new Waypoint(getWorld(), name, x, y, z, color));
	}
}
