package me.eldodebug.confu.module.impl.mobends.client.model;

import net.minecraft.client.util.math.MatrixStack;

/** 1.8.9 SeperatedChild: an upper limb whose postRender walks mother -> self -> lower limb. */
public class ModelRendererBends_SeperatedChild extends ModelRendererBends {

	ModelRendererBends momModel;
	ModelRendererBends seperatedModel;

	public ModelRendererBends_SeperatedChild(float textureWidth, float textureHeight, int u, int v) {
		super(textureWidth, textureHeight, u, v);
	}

	public ModelRendererBends_SeperatedChild setMother(ModelRendererBends mom) {
		this.momModel = mom;
		return this;
	}

	public ModelRendererBends_SeperatedChild setSeperatedPart(ModelRendererBends part) {
		this.seperatedModel = part;
		return this;
	}

	@Override
	public ModelRendererBends_SeperatedChild setShowChildIfHidden(boolean value) {
		super.setShowChildIfHidden(value);
		return this;
	}

	@Override
	public void postRender(MatrixStack m) {
		updateBends();
		momModel.postRender(m);
		if (!isHidden && showModel) {
			applyTransform(m, false);
		}
		seperatedModel.postRender(m);
		m.translate(-seperatedModel.rotationPointX / 16F, -seperatedModel.rotationPointY / 16F, -seperatedModel.rotationPointZ / 16F);
	}
}
