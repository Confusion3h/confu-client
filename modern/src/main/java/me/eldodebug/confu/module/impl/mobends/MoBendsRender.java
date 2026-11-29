package me.eldodebug.confu.module.impl.mobends;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import me.eldodebug.confu.module.impl.MoBendsModule;
import me.eldodebug.confu.module.impl.mobends.client.model.ModelRendererBends;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayerArmor;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;

/**
 * Glue between the vanilla player renderer and the ported Mo' Bends model (1.8.9 RenderBendsPlayer).
 * The bending model is drawn instead of the vanilla body; vanilla parts get the upper-segment transforms so
 * armor, held items and other features follow the animation.
 */
public final class MoBendsRender {

	private static ModelBendsPlayer wide;
	private static ModelBendsPlayer slim;

	/** Player whose body is currently being drawn by LivingEntityRenderer.render (null otherwise, e.g. first-person arm). */
	private static AbstractClientPlayerEntity current;
	private static ModelBendsPlayer currentModel;

	private MoBendsRender() {
	}

	public static ModelBendsPlayer model(boolean thinArms) {
		if (thinArms) {
			if (slim == null) {
				slim = new ModelBendsPlayer(0.0F, true);
			}
			return slim;
		}
		if (wide == null) {
			wide = new ModelBendsPlayer(0.0F, false);
		}
		return wide;
	}

	public static boolean begin(LivingEntity entity, boolean thinArms) {
		if (!MoBendsModule.active() || !(entity instanceof AbstractClientPlayerEntity player)) {
			current = null;
			currentModel = null;
			return false;
		}
		current = player;
		currentModel = model(thinArms);
		return true;
	}

	public static void end() {
		current = null;
		currentModel = null;
	}

	public static boolean isCurrent(LivingEntity entity) {
		return current != null && current == entity;
	}

	private static ModelBendsPlayerArmor armorInner;
	private static ModelBendsPlayerArmor armorOuter;

	/** 1.8.9 LayerBendsPlayerArmor: leggings model 0.5, armor model 1.5. */
	public static ModelBendsPlayerArmor armorModel(boolean inner) {
		if (inner) {
			if (armorInner == null) {
				armorInner = new ModelBendsPlayerArmor(0.5F);
			}
			return armorInner;
		}
		if (armorOuter == null) {
			armorOuter = new ModelBendsPlayerArmor(1.5F);
		}
		return armorOuter;
	}

	public static int currentEntityId() {
		return current == null ? -1 : current.getId();
	}

	public static ModelBendsPlayer currentModel() {
		return currentModel;
	}

	/** Copies the bending pose onto the vanilla parts used by features (armor, items, elytra, parrots, cape). */
	public static void syncVanilla(PlayerEntityModel<?> v, ModelBendsPlayer mb) {
		ModelRendererBends body = mb.bipedBody;
		apply(v.body, new ModelRendererBends[] {body}, 0, -12, 0);
		apply(v.head, new ModelRendererBends[] {body, mb.bipedHead}, 0, 0, 0);
		apply(v.rightArm, new ModelRendererBends[] {body, mb.bipedRightArm}, 0, 0, 0);
		apply(v.leftArm, new ModelRendererBends[] {body, mb.bipedLeftArm}, 0, 0, 0);
		apply(v.rightLeg, new ModelRendererBends[] {mb.bipedRightLeg}, 0, 0, 0);
		apply(v.leftLeg, new ModelRendererBends[] {mb.bipedLeftLeg}, 0, 0, 0);
		v.hat.copyTransform(v.head);
		v.jacket.copyTransform(v.body);
		v.rightSleeve.copyTransform(v.rightArm);
		v.leftSleeve.copyTransform(v.leftArm);
		v.rightPants.copyTransform(v.rightLeg);
		v.leftPants.copyTransform(v.leftLeg);
	}

	/** pivot' = M * k, rotation = rotation(M), where k is the vanilla box origin relative to the bending part's pivot. */
	private static void apply(ModelPart part, ModelRendererBends[] chain, float kx, float ky, float kz) {
		Matrix4f m = new Matrix4f();
		for (ModelRendererBends p : chain) {
			p.updateBends();
			m.translate(p.rotationPointX, p.rotationPointY, p.rotationPointZ);
			m.rotateY((float) Math.toRadians(-p.pre_rotation.getY()));
			m.rotateX((float) Math.toRadians(p.pre_rotation.getX()));
			m.rotateZ((float) Math.toRadians(p.pre_rotation.getZ()));
			m.rotateZ(p.rotateAngleZ);
			m.rotateY(p.rotateAngleY);
			m.rotateX(p.rotateAngleX);
		}
		Vector3f pivot = m.transformPosition(new Vector3f(kx, ky, kz));
		Vector3f euler = new Matrix4f(m).setTranslation(0, 0, 0).getEulerAnglesZYX(new Vector3f());
		part.pivotX = pivot.x;
		part.pivotY = pivot.y;
		part.pivotZ = pivot.z;
		part.pitch = euler.x;
		part.yaw = euler.y;
		part.roll = euler.z;
	}
}
