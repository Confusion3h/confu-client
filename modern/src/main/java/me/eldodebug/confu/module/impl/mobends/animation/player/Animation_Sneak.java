package me.eldodebug.confu.module.impl.mobends.animation.player;

import me.eldodebug.confu.module.impl.mobends.animation.MoBendsAnimation;
import me.eldodebug.confu.module.impl.mobends.client.model.ModelRendererBends;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import me.eldodebug.confu.module.impl.mobends.data.MoBends_EntityData;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

public class Animation_Sneak extends MoBendsAnimation {
	
	public String getName(){
		return "sneak";
	}

	@Override
	public void animate(LivingEntity argEntity, ModelBendsPlayer argModel, MoBends_EntityData argData) {
		ModelBendsPlayer model = (ModelBendsPlayer) argModel;
		
		float var = (float) ((float) (model.armSwing * 0.6662F)/Math.PI)%2;
		((ModelRendererBends) model.bipedRightLeg).rotation.setSmoothX(-5.0f+1.1f*(float) ((MathHelper.cos(model.armSwing * 0.6662F) * 1.4F * model.armSwingAmount) / Math.PI * 180.0f),1.0f);
		((ModelRendererBends) model.bipedLeftLeg).rotation.setSmoothX(-5.0f+1.1f*(float) ((MathHelper.cos(model.armSwing * 0.6662F + (float)Math.PI) * 1.4F * model.armSwingAmount) / Math.PI * 180.0f),1.0f);
		((ModelRendererBends) model.bipedRightLeg).rotation.setSmoothZ(10);
		((ModelRendererBends) model.bipedLeftLeg).rotation.setSmoothZ(-10);
		
		((ModelRendererBends) model.bipedRightArm).rotation.setSmoothX(-20+20f*(float) (MathHelper.cos(model.armSwing * 0.6662F + (float)Math.PI)));
		((ModelRendererBends) model.bipedLeftArm).rotation.setSmoothX(-20+20f*(float) (MathHelper.cos(model.armSwing * 0.6662F)));
		
		((ModelRendererBends) model.bipedLeftForeLeg).rotation.setSmoothX( (var > 1 ? 45 : 10), 0.3f);
		((ModelRendererBends) model.bipedRightForeLeg).rotation.setSmoothX( (var > 1 ? 10 : 45), 0.3f);
		((ModelRendererBends) model.bipedLeftForeArm).rotation.setSmoothX( (var > 1 ? -10 : -45), 0.01f);
		((ModelRendererBends) model.bipedRightForeArm).rotation.setSmoothX( (var > 1 ? -45 : -10), 0.01f);
		
		float var2 = 25.0f+(float)Math.cos(model.armSwing * 0.6662F * 2.0f)*5;
		((ModelRendererBends) model.bipedBody).rotation.setSmoothX(var2);
		((ModelRendererBends) model.bipedHead).rotation.setX(model.headRotationX - ((ModelRendererBends) model.bipedBody).rotation.getX());
	}
}
