package me.eldodebug.confu.mixin;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.eldodebug.confu.module.impl.mobends.MoBendsRender;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

/** Mo' Bends cape, attached to the bending body. */
@Mixin(CapeFeatureRenderer.class)
public abstract class MoBendsCapeMixin {

	private static final String RENDER = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/network/AbstractClientPlayerEntity;FFFFFF)V";

	@Unique private static ModelPart[] confu$capeSlabs;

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

	@Redirect(method = RENDER, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/entity/model/PlayerEntityModel;renderCape(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;II)V"))
	private void confu$renderBentCape(PlayerEntityModel<?> model, MatrixStack matrices, VertexConsumer vertices,
			int light, int overlay, MatrixStack featureMatrices, VertexConsumerProvider providers, int featureLight,
			AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta, float animationProgress,
			float headYaw, float headPitch) {
		if (!MoBendsRender.isCurrent(player)) {
			model.renderCape(matrices, vertices, light, overlay);
			return;
		}

		if (confu$capeSlabs == null) {
			confu$capeSlabs = new ModelPart[16];
			for (int row = 0; row < confu$capeSlabs.length; row++) {
				ModelPart.Cuboid slab = new ModelPart.Cuboid(0, row, -5F, 0F, 0F, 10F, 1F, 1F,
						0F, 0F, 0F, false, 64F, 32F, EnumSet.allOf(Direction.class));
				confu$capeSlabs[row] = new ModelPart(List.of(slab), Map.of());
			}
		}

		matrices.push();
		for (int row = 0; row < confu$capeSlabs.length; row++) {
			float angle = (float) Math.cos(animationProgress * 0.2F + row * (7.2F / 16F)) * 3.5F;
			if (row == 0) {
				angle -= 10F;
			}
			float hinge = angle < 0F ? 1F / 16F : 0F;
			matrices.translate(0F, row == 0 ? 0F : 1F / 16F, hinge);
			matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(angle));
			matrices.translate(0F, 0F, -hinge);
			confu$capeSlabs[row].render(matrices, vertices, light, overlay);
		}
		matrices.pop();
	}
}
