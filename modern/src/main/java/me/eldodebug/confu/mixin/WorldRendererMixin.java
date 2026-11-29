package me.eldodebug.confu.mixin;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.impl.EntityCullingModule;
import me.eldodebug.confu.module.impl.WeatherChangerModule;
import net.minecraft.world.biome.Biome;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

	@Redirect(method = {"renderWeather", "tickRainSplashing"}, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/biome/Biome;getPrecipitation(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/world/biome/Biome$Precipitation;"))
	private Biome.Precipitation confu$visualPrecipitation(Biome biome, BlockPos pos) {
		return ConfuClient.get().modules().get(WeatherChangerModule.class).precipitation(biome.getPrecipitation(pos));
	}

	@Inject(method = "render", at = @At("HEAD"))
	private void confu$checkQueries(MatrixStack matrices, float tickDelta, long limitTime, boolean renderBlockOutline,
			Camera camera, GameRenderer gameRenderer, LightmapTextureManager lightmapTextureManager,
			Matrix4f projectionMatrix, CallbackInfo ci) {
		if (!me.eldodebug.confu.module.impl.rearview.RearviewCamera.isRecording()) {
			EntityCullingModule.checkQueries();
		}
	}

	@Inject(method = "renderEntity", at = @At("HEAD"))
	private void confu$beginCulling(Entity entity, double cameraX, double cameraY, double cameraZ, float tickDelta,
			MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
		EntityCullingModule.shouldPerformCulling = true;
	}

	@Inject(method = "renderEntity", at = @At("RETURN"))
	private void confu$endCulling(Entity entity, double cameraX, double cameraY, double cameraZ, float tickDelta,
			MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
		EntityCullingModule.shouldPerformCulling = false;
	}

	/** The outline buffer is window-sized; the mirror is 800x600, so the rearview pass skips outlines. */
	@Inject(method = "canDrawEntityOutlines", at = @At("HEAD"), cancellable = true)
	private void confu$noOutlinesInMirror(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
		if (me.eldodebug.confu.module.impl.rearview.RearviewCamera.isRecording()) {
			cir.setReturnValue(false);
		}
	}
}
