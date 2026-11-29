package me.eldodebug.confu.module.impl.mobends.client.model;

import java.util.ArrayList;
import java.util.List;

import me.eldodebug.confu.module.impl.mobends.util.SmoothVector3f;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

/**
 * 1.8.9 Mo' Bends ModelRendererBends on a MatrixStack. Rotation order is the 1.8.9 one:
 * pivot, pre-rotation (-Y, X, Z), then Z, Y, X, then scale. Unlike 1.8.9 the zero-rotation
 * path is also pushed, so a pre-rotation cannot leak onto the next sibling.
 */
public class ModelRendererBends {

	public SmoothVector3f rotation = new SmoothVector3f();
	public SmoothVector3f pre_rotation = new SmoothVector3f();
	public float scaleX = 1F, scaleY = 1F, scaleZ = 1F;
	public float rotateAngleX, rotateAngleY, rotateAngleZ;
	public float rotationPointX, rotationPointY, rotationPointZ;
	public float offsetX, offsetY, offsetZ;
	public boolean mirror;
	public boolean showModel = true;
	public boolean isHidden;
	public boolean showChildIfHidden;
	public final float textureWidth, textureHeight;
	public final int txOffsetX, txOffsetY;
	public final List<ModelBoxBends> cubeList = new ArrayList<>();
	public List<ModelRendererBends> childModels;

	public ModelRendererBends(float textureWidth, float textureHeight) {
		this(textureWidth, textureHeight, 0, 0);
	}

	public ModelRendererBends(float textureWidth, float textureHeight, int u, int v) {
		this.textureWidth = textureWidth;
		this.textureHeight = textureHeight;
		this.txOffsetX = u;
		this.txOffsetY = v;
	}

	public void updateBends() {
		this.rotateAngleX = (float) (this.rotation.getX() / 180.0F * Math.PI);
		this.rotateAngleY = (float) (this.rotation.getY() / 180.0F * Math.PI);
		this.rotateAngleZ = (float) (this.rotation.getZ() / 180.0F * Math.PI);
	}

	public ModelRendererBends setShowChildIfHidden(boolean value) {
		this.showChildIfHidden = value;
		return this;
	}

	public void addChild(ModelRendererBends child) {
		if (childModels == null) {
			childModels = new ArrayList<>();
		}
		childModels.add(child);
	}

	public void setRotationPoint(float x, float y, float z) {
		this.rotationPointX = x;
		this.rotationPointY = y;
		this.rotationPointZ = z;
	}

	public void addBox(float x, float y, float z, int w, int h, int d, float size) {
		this.cubeList.add(new ModelBoxBends(this, this.txOffsetX, this.txOffsetY, x, y, z, w, h, d, size));
	}

	public ModelBoxBends getBox() {
		return cubeList.get(0);
	}

	/** Applies this part's transform (pivot, pre-rotation, rotation, scale), in 1.8.9 order. */
	protected void applyTransform(MatrixStack m, boolean withScale) {
		m.translate(rotationPointX / 16F, rotationPointY / 16F, rotationPointZ / 16F);
		m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-pre_rotation.getY()));
		m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pre_rotation.getX()));
		m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(pre_rotation.getZ()));
		if (rotateAngleZ != 0F) {
			m.multiply(RotationAxis.POSITIVE_Z.rotation(rotateAngleZ));
		}
		if (rotateAngleY != 0F) {
			m.multiply(RotationAxis.POSITIVE_Y.rotation(rotateAngleY));
		}
		if (rotateAngleX != 0F) {
			m.multiply(RotationAxis.POSITIVE_X.rotation(rotateAngleX));
		}
		if (withScale && (scaleX != 1F || scaleY != 1F || scaleZ != 1F)) {
			m.scale(scaleX, scaleY, scaleZ);
		}
	}

	public void render(MatrixStack m, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
		updateBends();
		m.push();
		m.translate(offsetX, offsetY, offsetZ);
		applyTransform(m, true);
		if (!isHidden && showModel) {
			MatrixStack.Entry entry = m.peek();
			for (ModelBoxBends box : cubeList) {
				box.render(entry, consumer, light, overlay, r, g, b, a);
			}
		}
		if (showChildIfHidden || (!isHidden && showModel)) {
			if (childModels != null) {
				for (ModelRendererBends child : childModels) {
					child.render(m, consumer, light, overlay, r, g, b, a);
				}
			}
		}
		m.pop();
	}

	public void update(float ticksPerFrame) {
		this.rotation.update(ticksPerFrame);
		this.pre_rotation.update(ticksPerFrame);
		updateBends();
	}

	/** 1.8.9 postRender: moves the stack into this part's space (used for held items). */
	public void postRender(MatrixStack m) {
		updateBends();
		applyTransform(m, true);
	}

	public ModelRendererBends setPosition(float x, float y, float z) {
		setRotationPoint(x, y, z);
		return this;
	}

	public ModelRendererBends setOffset(float x, float y, float z) {
		this.offsetX = x;
		this.offsetY = y;
		this.offsetZ = z;
		return this;
	}

	public ModelRendererBends setScale(float x, float y, float z) {
		this.scaleX = x;
		this.scaleY = y;
		this.scaleZ = z;
		return this;
	}

	public ModelRendererBends resetScale() {
		this.scaleX = this.scaleY = this.scaleZ = 1.0F;
		return this;
	}

	public void sync(ModelRendererBends other) {
		if (other == null) {
			return;
		}
		this.rotateAngleX = other.rotateAngleX;
		this.rotateAngleY = other.rotateAngleY;
		this.rotateAngleZ = other.rotateAngleZ;
		copy(this.rotation, other.rotation);
		copy(this.pre_rotation, other.pre_rotation);
		this.scaleX = other.scaleX;
		this.scaleY = other.scaleY;
		this.scaleZ = other.scaleZ;
	}

	private static void copy(SmoothVector3f to, SmoothVector3f from) {
		to.vOld.set(from.vOld);
		to.completion.set(from.completion);
		to.vFinal.set(from.vFinal);
		to.vSmooth.set(from.vSmooth);
		to.smoothness.set(from.smoothness);
	}

	public ModelRendererBends offsetBox(float x, float y, float z) {
		getBox().offset(x, y, z);
		return this;
	}

	public ModelRendererBends offsetBox_Add(float x, float y, float z) {
		getBox().offset_add(x, y, z);
		return this;
	}

	public ModelRendererBends resizeBox(float x, float y, float z) {
		getBox().resize(x, y, z);
		return this;
	}

	public ModelRendererBends updateVertices() {
		getBox().updateVertexPositions(this);
		return this;
	}
}
