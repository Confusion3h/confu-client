package me.eldodebug.confu.module.impl.mobends.client.renderer;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import me.eldodebug.confu.module.impl.mobends.client.model.ModelRendererBends;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import me.eldodebug.confu.module.impl.mobends.util.MoBendsGUtil;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

/** 1.8.9 Mo' Bends SwordTrail: fading ribbon following the sword tip through the combo swings. */
public class SwordTrail {

	public List<TrailPart> trailPartList = new ArrayList<>();

	public void reset() {
		this.trailPartList.clear();
	}

	public static class TrailPart {
		public ModelRendererBends body = new ModelRendererBends(64, 64);
		public ModelRendererBends arm = new ModelRendererBends(64, 64);
		public ModelRendererBends foreArm = new ModelRendererBends(64, 64);
		public Vector3f renderRotation = new Vector3f();
		public Vector3f renderOffset = new Vector3f();
		public Vector3f itemRotation = new Vector3f();
		float ticksExisted;
	}

	private static float deg(float rad) {
		return rad / (float) Math.PI * 180.0F;
	}

	/** Draws in the 1.8.9 trail space; the caller has applied the (-1/16, -1/16, 1/16) scale. */
	public void render(MatrixStack matrices, VertexConsumerProvider providers, int rgb) {
		if (trailPartList.isEmpty()) {
			return;
		}
		VertexConsumer consumer = providers.getBuffer(RenderLayer.getDebugQuads());
		Matrix4f m = matrices.peek().getPositionMatrix();
		int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
		Vector3f[] prev = null;
		float prevAlpha = 0;
		for (TrailPart part : trailPartList) {
			float alpha = 1.0F - MoBendsGUtil.max(part.ticksExisted / 5.0F, 1.0F);
			Vector3f[] point = {new Vector3f(0, 0, -8 + 8 * alpha), new Vector3f(0, 0, -8 - 8 * alpha)};
			MoBendsGUtil.rotateX(point, part.itemRotation.x);
			MoBendsGUtil.rotateY(point, part.itemRotation.y);
			MoBendsGUtil.rotateZ(point, part.itemRotation.z);
			MoBendsGUtil.translate(point, new Vector3f(-1, -6, 0));
			MoBendsGUtil.rotateX(point, deg(part.foreArm.rotateAngleX));
			MoBendsGUtil.rotateY(point, deg(part.foreArm.rotateAngleY));
			MoBendsGUtil.rotateZ(point, deg(part.foreArm.rotateAngleZ));
			MoBendsGUtil.rotateX(point, part.foreArm.pre_rotation.getX());
			MoBendsGUtil.rotateY(point, part.foreArm.pre_rotation.getY());
			MoBendsGUtil.rotateZ(point, -part.foreArm.pre_rotation.getZ());
			MoBendsGUtil.translate(point, new Vector3f(0, -6 + 2, 0));
			MoBendsGUtil.rotateX(point, deg(part.arm.rotateAngleX));
			MoBendsGUtil.rotateY(point, deg(part.arm.rotateAngleY));
			MoBendsGUtil.rotateZ(point, deg(part.arm.rotateAngleZ));
			MoBendsGUtil.rotateX(point, part.arm.pre_rotation.getX());
			MoBendsGUtil.rotateY(point, part.arm.pre_rotation.getY());
			MoBendsGUtil.rotateZ(point, -part.arm.pre_rotation.getZ());
			MoBendsGUtil.translate(point, new Vector3f(-5, 10, 0));
			MoBendsGUtil.rotateX(point, deg(part.body.rotateAngleX));
			MoBendsGUtil.rotateY(point, deg(part.body.rotateAngleY));
			MoBendsGUtil.rotateZ(point, deg(part.body.rotateAngleZ));
			MoBendsGUtil.rotateX(point, part.body.pre_rotation.getX());
			MoBendsGUtil.rotateY(point, part.body.pre_rotation.getY());
			MoBendsGUtil.rotateZ(point, part.body.pre_rotation.getZ());
			MoBendsGUtil.translate(point, new Vector3f(0, 12, 0));
			MoBendsGUtil.rotateX(point, part.renderRotation.x);
			MoBendsGUtil.rotateY(point, part.renderRotation.y);
			MoBendsGUtil.translate(point, part.renderOffset);
			if (prev != null) {
				// One quad per segment between consecutive samples (1.8.9 emitted the same strip as GL_QUADS).
				int a0 = (int) (prevAlpha * 255), a1 = (int) (alpha * 255);
				consumer.vertex(m, prev[1].x, prev[1].y, prev[1].z).color(r, g, b, a0).next();
				consumer.vertex(m, prev[0].x, prev[0].y, prev[0].z).color(r, g, b, a0).next();
				consumer.vertex(m, point[0].x, point[0].y, point[0].z).color(r, g, b, a1).next();
				consumer.vertex(m, point[1].x, point[1].y, point[1].z).color(r, g, b, a1).next();
			}
			prev = point;
			prevAlpha = alpha;
		}
	}

	public void add(ModelBendsPlayer model) {
		TrailPart part = new TrailPart();
		part.body.sync(model.bipedBody);
		part.body.setPosition(model.bipedBody.rotationPointX, model.bipedBody.rotationPointY, model.bipedBody.rotationPointZ);
		part.arm.sync(model.bipedRightArm);
		part.arm.setPosition(model.bipedRightArm.rotationPointX, model.bipedRightArm.rotationPointY, model.bipedRightArm.rotationPointZ);
		part.foreArm.sync(model.bipedRightForeArm);
		part.foreArm.setPosition(model.bipedRightForeArm.rotationPointX, model.bipedRightForeArm.rotationPointY, model.bipedRightForeArm.rotationPointZ);
		part.renderOffset.set(model.renderOffset.vSmooth);
		part.renderRotation.set(model.renderRotation.vSmooth);
		part.itemRotation.set(model.renderItemRotation.vSmooth);
		this.trailPartList.add(part);
	}

	public void update(float ticksPerFrame) {
		for (TrailPart part : trailPartList) {
			part.ticksExisted += ticksPerFrame;
		}
		trailPartList.removeIf(part -> part.ticksExisted > 20);
	}
}
