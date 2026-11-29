package me.eldodebug.confu.mixin;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.impl.FreelookModule;
import me.eldodebug.confu.module.impl.DamageTiltModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {

	@Inject(method = "setVelocityClient", at = @At("HEAD"))
	private void confu$directionalHurt(double x, double y, double z, CallbackInfo ci) {
		ClientPlayerEntity player = MinecraftClient.getInstance().player;
		if ((Object) this != player || player == null || player.hurtTime <= 0
				|| !ConfuClient.get().modules().get(DamageTiltModule.class).isEnabled()) {
			return;
		}
		Vec3d before = player.getVelocity();
		double dx = before.x - x;
		double dz = before.z - z;
		if (dx * dx + dz * dz > 1.0E-6) {
			float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - player.getYaw();
			if (Float.isFinite(yaw)) {
				player.animateDamage(yaw);
			}
		}
	}

	@Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
	private void confu$freelookMouse(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
		FreelookModule freelook = ConfuClient.get().modules().get(FreelookModule.class);
		if (freelook.captureLook((Entity) (Object) this, cursorDeltaX, cursorDeltaY)) {
			ci.cancel();
		}
	}
}
