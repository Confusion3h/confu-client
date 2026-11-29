package me.eldodebug.confu.module.impl.mobends.data;

import org.joml.Vector3f;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

/** 1.8.9 MoBends_EntityData: per-entity timing, motion and touchdown/liftoff/punch events. */
public class MoBends_EntityData {

	public int entityID;
	public String entityType;
	public Vector3f position = new Vector3f();
	public Vector3f motion_prev = new Vector3f();
	public Vector3f motion = new Vector3f();
	public float ticks;
	public float ticksPerFrame;
	public boolean updatedThisFrame;
	public float ticksAfterLiftoff;
	public float ticksAfterTouchdown;
	public float ticksAfterPunch;
	public float ticksAfterThrowup;
	public boolean alreadyPunched;
	public boolean onGround;

	public MoBends_EntityData(int entityID) {
		this.entityID = entityID;
		Entity entity = world() == null ? null : world().getEntityById(entityID);
		this.entityType = entity != null ? entity.getName().getString() : "NULL";
	}

	protected static net.minecraft.client.world.ClientWorld world() {
		return MinecraftClient.getInstance().world;
	}

	public boolean canBeUpdated() {
		return !updatedThisFrame;
	}

	public boolean calcOnGround() {
		Entity entity = world() == null ? null : world().getEntityById(entityID);
		if (entity == null) {
			return false;
		}
		return !entity.getWorld().isSpaceEmpty(entity, entity.getBoundingBox().stretch(0, -0.001F, 0));
	}

	public boolean isOnGround() {
		return onGround;
	}

	public void update(float partialTicks) {
		LivingEntity entity = getEntity();
		if (entity == null || MinecraftClient.getInstance().player == null) {
			return;
		}
		float now = MinecraftClient.getInstance().player.age + partialTicks;
		this.ticksPerFrame = now - this.ticks;
		this.ticks = now;
		updatedThisFrame = false;
		boolean ground = calcOnGround();
		if (ground && !this.onGround) {
			onTouchdown();
			this.onGround = true;
		}
		if ((!ground && this.onGround) || (this.motion_prev.y <= 0 && this.motion.y - this.motion_prev.y > 0.4F && this.ticksAfterLiftoff > 2F)) {
			onLiftoff();
			this.onGround = false;
		}
		if (entity.handSwingProgress > 0 || entity.handSwinging) {
			if (!this.alreadyPunched) {
				onPunch();
				this.alreadyPunched = true;
			}
		} else {
			this.alreadyPunched = false;
		}
		if (this.motion_prev.y <= 0 && this.motion.y > 0) {
			onThrowup();
		}
		if (!isOnGround()) {
			this.ticksAfterLiftoff += this.ticksPerFrame;
		}
		if (isOnGround()) {
			this.ticksAfterTouchdown += this.ticksPerFrame;
		}
		this.ticksAfterPunch += this.ticksPerFrame;
		this.ticksAfterThrowup += this.ticksPerFrame;
	}

	public LivingEntity getEntity() {
		Entity entity = world() == null ? null : world().getEntityById(entityID);
		return entity instanceof LivingEntity living ? living : null;
	}

	public void onTouchdown() {
		this.ticksAfterTouchdown = 0.0F;
	}

	public void onLiftoff() {
		this.ticksAfterLiftoff = 0.0F;
	}

	public void onThrowup() {
		this.ticksAfterThrowup = 0.0F;
	}

	public void onPunch() {
		this.ticksAfterPunch = 0.0F;
	}
}
