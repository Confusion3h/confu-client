package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.eldodebug.confu.module.impl.mobends.MoBendsRender;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;

/** Mo' Bends (1.8.9 LayerBendsCape): the cape hangs from the bending body; vanilla's sneak tilt is dropped (the body already bends). */
@Mixin(CapeFeatureRenderer.class)
public abstract class MoBendsCapeMixin {

	private static final String RENDER = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/network/AbstractClientPlayerEntity;FFFFFF)V";

	@Inject(method = RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V", ordinal = 0), require = 0)
	private void confu$mobendsCape(MatrixStack matrices, VertexConsumerProvider providers, int light, AbstractClientPlayerEntity player,
			float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
		ModelBendsPlayer mb = MoBendsRender.isCurrent(player) ? MoBendsRender.currentModel() : null;
		if (mb != null) {
			mb.bipedBody.postRender(matrices);
			matrices.translate(0.0F, -12.0F / 16F, 1.0F / 16F);
		}
	}

	@Redirect(method = RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;isInSneakingPose()Z"), require = 0)
	private boolean confu$mobendsCapeSneak(AbstractClientPlayerEntity player) {
		return !MoBendsRender.isCurrent(player) && player.isInSneakingPose();
	}
}
