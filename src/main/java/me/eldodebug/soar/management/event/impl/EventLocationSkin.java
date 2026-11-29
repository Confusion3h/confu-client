package me.eldodebug.soar.management.event.impl;

import me.eldodebug.soar.management.event.Event;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;

public class EventLocationSkin extends Event {
	
	private final AbstractClientPlayer player;
	private ResourceLocation skin;

	public EventLocationSkin(AbstractClientPlayer player) {
		this.player = player;
	}
	
	public AbstractClientPlayer getPlayer() {
		return player;
	}

	public ResourceLocation getSkin() {
		return skin;
	}

	public void setSkin(ResourceLocation skin) {
		this.skin = skin;
	}
}
