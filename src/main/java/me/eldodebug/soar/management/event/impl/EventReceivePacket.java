package me.eldodebug.soar.management.event.impl;

import me.eldodebug.soar.management.event.Event;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;

public class EventReceivePacket extends Event {

	private Packet<?> packet;
	private final NetworkManager connection;
	
	public EventReceivePacket(Packet<?> packet, NetworkManager connection) {
		this.packet = packet;
		this.connection = connection;
	}

	public NetworkManager getConnection() {
		return connection;
	}

	public Packet<?> getPacket() {
		return packet;
	}

	public void setPacket(Packet<?> packet) {
		this.packet = packet;
	}
}