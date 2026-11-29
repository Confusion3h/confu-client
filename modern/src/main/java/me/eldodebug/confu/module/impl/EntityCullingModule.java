package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.NumberSetting;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public final class EntityCullingModule extends Module {

	private static EntityCullingModule instance;
	private static final Map<UUID, OcclusionQuery> queries = new HashMap<>();

	public static boolean shouldPerformCulling;

	private final NumberSetting delaySetting = number("delay", "tt:DELAY", 2, 1, 3, 1);
	private final NumberSetting distanceSetting = number("distance", "tt:DISTANCE", 45, 10, 150, 1);

	private int destroyTimer;

	public EntityCullingModule() {
		super("entity_culling", Category.OTHER, "tt:ENTITY_CULLING", "tt:ENTITY_CULLING_DESCRIPTIONN");
		instance = this;
	}

	public static EntityCullingModule get() {
		return instance;
	}

	public float distance() {
		return distanceSetting.getFloat();
	}

	private long delayMillis() {
		switch (delaySetting.getInt() - 1) {
			case 0:
				return 10L;
			case 1:
				return 25L;
			case 2:
				return 50L;
			default:
				return 0L;
		}
	}

	@Override
	public void onTick() {
		if (this.destroyTimer++ < 120) {
			return;
		}
		this.destroyTimer = 0;
		if (mc.world == null) {
			return;
		}

		Set<UUID> loaded = new HashSet<>();
		for (Entity entity : mc.world.getEntities()) {
			loaded.add(entity.getUuid());
		}

		List<UUID> remove = new ArrayList<>();
		for (OcclusionQuery query : queries.values()) {
			if (loaded.contains(query.uuid)) {
				continue;
			}
			remove.add(query.uuid);
		}
		for (UUID uuid : remove) {
			queries.remove(uuid);
		}
	}

	@Override
	protected void onDisable() {
		queries.clear();
	}

	public static void checkQueries() {
		EntityCullingModule mod = instance;
		if (mod == null || !mod.isEnabled()) {
			return;
		}
		long delay = mod.delayMillis();
		long now = TimeUnit.NANOSECONDS.toMillis(System.nanoTime());
		for (OcclusionQuery query : queries.values()) {
			if (now - query.executionTime > delay) {
				query.executionTime = now;
				query.refresh = true;
			}
		}
	}

	/**
	 * 1.8.9 issued GL occlusion queries; on 1.20.1 the query box never produced samples in the
	 * entity pass, so every entity read as occluded. Visibility is now a CPU line-of-sight test
	 * from the camera to the box centre and corners through opaque full blocks, refreshed every delay.
	 */
	public static boolean checkEntity(Entity entity, MatrixStack matrices) {
		OcclusionQuery query = queries.computeIfAbsent(entity.getUuid(), OcclusionQuery::new);
		if (query.refresh) {
			query.refresh = false;
			query.occluded = !visible(entity);
		}
		return query.occluded;
	}

	private static boolean visible(Entity entity) {
		net.minecraft.client.world.ClientWorld world = mc().world;
		if (world == null) {
			return true;
		}
		Vec3d eye = mc().gameRenderer.getCamera().getPos();
		Box box = entity.getBoundingBox().expand(0.2);
		if (box.contains(eye)) {
			return true;
		}
		double[] xs = {box.minX, box.maxX};
		double[] ys = {box.minY, box.maxY};
		double[] zs = {box.minZ, box.maxZ};
		if (lineOfSight(world, eye, box.getCenter())) {
			return true;
		}
		for (double x : xs) {
			for (double y : ys) {
				for (double z : zs) {
					if (lineOfSight(world, eye, new Vec3d(x, y, z))) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private static boolean lineOfSight(net.minecraft.client.world.ClientWorld world, Vec3d from, Vec3d to) {
		Boolean blocked = net.minecraft.world.BlockView.raycast(from, to, world, (w, pos) ->
				w.getBlockState(pos).isOpaqueFullCube(w, pos) ? Boolean.TRUE : null, w -> Boolean.FALSE);
		return !blocked;
	}

	private static net.minecraft.client.MinecraftClient mc() {
		return net.minecraft.client.MinecraftClient.getInstance();
	}

	private static final class OcclusionQuery {

		private final UUID uuid;
		private boolean refresh = true;
		private boolean occluded;
		private long executionTime;

		private OcclusionQuery(UUID uuid) {
			this.uuid = uuid;
		}
	}
}
