package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.eldodebug.confu.module.impl.MoBendsModule;
import me.eldodebug.confu.module.impl.mobends.MoBendsRender;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import me.eldodebug.confu.module.impl.skin3d.PlayerModelAccess;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

/** Mo' Bends (1.8.9 RenderBendsPlayer): pre-render offset/rotation + sword trail, and the bending model in place of the vanilla body. */
@Mixin(LivingEntityRenderer.class)
public abstract class MoBendsLivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> {

	@Shadow
	protected M model;

	@Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
			at = @At("HEAD"))
	private void confu$mobendsBegin(T entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider providers, int light, CallbackInfo ci) {
		MoBendsRender.begin(entity, model instanceof PlayerModelAccess access && access.confu$isThinArms());
	}

	@Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
			at = @At("RETURN"))
	private void confu$mobendsEnd(T entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider providers, int light, CallbackInfo ci) {
		MoBendsRender.end();
	}

	@Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;scale(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/util/math/MatrixStack;F)V", shift = At.Shift.AFTER))
	private void confu$mobendsPreRender(T entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider providers, int light, CallbackInfo ci) {
		if (!MoBendsRender.isCurrent(entity)) {
			return;
		}
		ModelBendsPlayer mb = MoBendsRender.currentModel();
		mb.updateWithEntityData((PlayerEntity) entity);
		mb.postRenderTranslate(matrices);
		matrices.push();
		matrices.scale(-0.0625F, -0.0625F, 0.0625F);
		mb.swordTrail.render(matrices, providers, MoBendsModule.trailRgb());
		matrices.pop();
		mb.postRenderRotate(matrices);
	}

	@Redirect(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;IIFFFF)V"))
	private void confu$mobendsModel(EntityModel<T> m, MatrixStack matrices, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
		ModelBendsPlayer mb = MoBendsRender.currentModel();
		if (mb != null) {
			mb.render(matrices, consumer, light, overlay, r, g, b, a);
		} else {
			m.render(matrices, consumer, light, overlay, r, g, b, a);
		}
	}
}
