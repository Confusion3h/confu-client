package me.eldodebug.soar.management.event.impl;

import me.eldodebug.soar.management.event.Event;
import net.minecraft.entity.EntityLivingBase;

public class EventEntityDeath extends Event {

	private final EntityLivingBase entity;

	public EventEntityDeath(EntityLivingBase entity) {
		this.entity = entity;
	}

	public EntityLivingBase getEntity() {
		return entity;
	}
}
