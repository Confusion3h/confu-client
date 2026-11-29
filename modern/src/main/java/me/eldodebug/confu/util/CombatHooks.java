package me.eldodebug.confu.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.BiConsumer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.world.ClientWorld;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.entity.Entity;

/** Client hooks mirroring 1.8.9 EventAttackEntity / EventDamageEntity. */
public final class CombatHooks {

	private static final List<Consumer<Entity>> ATTACK = new ArrayList<>();
	private static final List<BiConsumer<Entity, DamageSource>> DAMAGE = new ArrayList<>();
	private static final List<Consumer<Entity>> KILLS = new ArrayList<>();
	private static final Map<Entity, Long> RECENT_DAMAGE = new IdentityHashMap<>();
	private static ClientWorld world;

	private CombatHooks() {
	}

	public static void onAttack(Consumer<Entity> listener) {
		ATTACK.add(listener);
	}

	public static void onDamage(BiConsumer<Entity, DamageSource> listener) {
		DAMAGE.add(listener);
	}

	public static void fireAttack(Entity entity) {
		for (Consumer<Entity> c : ATTACK) {
			c.accept(entity);
		}
	}

	public static void onKill(Consumer<Entity> listener) {
		KILLS.add(listener);
	}

	public static void tick(ClientWorld currentWorld) {
		if (world != currentWorld) {
			RECENT_DAMAGE.clear();
			world = currentWorld;
		}
		long now = System.nanoTime();
		RECENT_DAMAGE.entrySet().removeIf(entry -> now - entry.getValue() > 2_000_000_000L || entry.getKey().isRemoved());
	}

	public static void fireDamage(Entity entity, DamageSource source) {
		var client = MinecraftClient.getInstance();
		if (entity.getWorld() != client.world) {
			return;
		}
		if (world != client.world) {
			tick(client.world);
		}
		if (entity instanceof LivingEntity && source.getAttacker() == client.player && client.player != null) {
			RECENT_DAMAGE.put(entity, System.nanoTime());
		} else {
			RECENT_DAMAGE.remove(entity);
		}
		for (BiConsumer<Entity, DamageSource> listener : DAMAGE) {
			listener.accept(entity, source);
		}
	}

	public static void fireDeath(Entity entity) {
		Long hit = RECENT_DAMAGE.remove(entity);
		if (entity.getWorld() == world && hit != null && System.nanoTime() - hit <= 2_000_000_000L) {
			for (Consumer<Entity> listener : KILLS) {
				listener.accept(entity);
			}
		}
	}
}
