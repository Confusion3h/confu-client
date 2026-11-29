package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.eldodebug.confu.module.impl.mobends.MoBendsRender;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;

/** Mo' Bends: runs the bending animation for the player being rendered and mirrors it onto the vanilla parts. */
@Mixin(PlayerEntityModel.class)
public abstract class MoBendsPlayerModelMixin {

	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void confu$mobendsAngles(LivingEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch, CallbackInfo ci) {
		if (!MoBendsRender.isCurrent(entity)) {
			return;
		}
		PlayerEntityModel<?> self = (PlayerEntityModel<?>) (Object) this;
		ModelBendsPlayer mb = MoBendsRender.currentModel();
		mb.aimedBow = self.rightArmPose == BipedEntityModel.ArmPose.BOW_AND_ARROW || self.leftArmPose == BipedEntityModel.ArmPose.BOW_AND_ARROW;
		mb.bipedHead.showModel = self.head.visible;
		mb.bipedHeadwear.showModel = self.hat.visible;
		mb.bipedBodyWear.showModel = self.jacket.visible;
		mb.bipedRightArmwear.showModel = self.rightSleeve.visible;
		mb.bipedRightForeArmwear.showModel = self.rightSleeve.visible;
		mb.bipedLeftArmwear.showModel = self.leftSleeve.visible;
		mb.bipedLeftForeArmwear.showModel = self.leftSleeve.visible;
		mb.bipedRightLegwear.showModel = self.rightPants.visible;
		mb.bipedRightForeLegwear.showModel = self.rightPants.visible;
		mb.bipedLeftLegwear.showModel = self.leftPants.visible;
		mb.bipedLeftForeLegwear.showModel = self.leftPants.visible;
		mb.setRotationAngles(limbAngle, limbDistance, headYaw, headPitch, (PlayerEntity) entity);
		MoBendsRender.syncVanilla(self, mb);
	}

	@Inject(method = "setArmAngle", at = @At("HEAD"), cancellable = true)
	private void confu$mobendsArm(Arm arm, MatrixStack matrices, CallbackInfo ci) {
		ModelBendsPlayer mb = MoBendsRender.currentModel();
		if (mb != null) {
			mb.postRenderArm(matrices, arm == Arm.LEFT);
			ci.cancel();
		}
	}
}
