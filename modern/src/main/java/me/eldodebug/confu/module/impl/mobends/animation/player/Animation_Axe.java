package me.eldodebug.confu.module.impl.mobends.animation.player;

import me.eldodebug.confu.module.impl.mobends.animation.MoBendsAnimation;
import me.eldodebug.confu.module.impl.mobends.client.model.ModelRendererBends;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import me.eldodebug.confu.module.impl.mobends.data.MoBends_EntityData;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class Animation_Axe extends MoBendsAnimation {
	
	public String getName(){
		return "axe";
	}

	@Override
	public void animate(LivingEntity argEntity, ModelBendsPlayer argModel, MoBends_EntityData argData) {
		ModelBendsPlayer model = (ModelBendsPlayer) argModel;
		PlayerEntity player = (PlayerEntity) argEntity;
		
		((ModelRendererBends)model.bipedRightArm).rotation.setSmoothZero(0.3f);
		((ModelRendererBends)model.bipedLeftArm).rotation.setSmoothZero(0.3f);
		((ModelRendererBends)model.bipedRightForeArm).rotation.setSmoothZero(0.3f);
		((ModelRendererBends)model.bipedLeftForeArm).rotation.setSmoothZero(0.3f);
		
		((ModelRendererBends)model.bipedRightLeg).rotation.setSmoothZ(10,0.3f);
		((ModelRendererBends)model.bipedLeftLeg).rotation.setSmoothZ(-10,0.3f);
		model.renderOffset.setSmoothY(-1.5f,0.3f);
		
		((ModelRendererBends)model.bipedRightArm).rotation.setSmoothY(90,0.3f);
		((ModelRendererBends)model.bipedRightArm).pre_rotation.setSmoothY(0,0.3f);
		((ModelRendererBends)model.bipedRightArm).pre_rotation.setSmoothX(-80,0.3f);
		
		((ModelRendererBends)model.bipedLeftArm).rotation.setSmoothY(90,0.3f);
		((ModelRendererBends)model.bipedLeftArm).pre_rotation.setSmoothY(-40,0.3f);
		((ModelRendererBends)model.bipedLeftArm).pre_rotation.setSmoothX(-70,0.3f);
		
		if(player.handSwinging){
			float speed = 1.8f;
			
			float progress = (player.age*speed/20.0f)%1;
			
			float armSwing = ((MathHelper.cos(progress*(float)Math.PI*2)+1)/2.0f)*2.0f;
			
			if(armSwing > 1.0f) armSwing = 1.0f;
			((ModelRendererBends)model.bipedRightArm).rotation.setSmoothY(90,0.3f);
			((ModelRendererBends)model.bipedRightArm).pre_rotation.setSmoothY(40-90*armSwing,0.7f);
			((ModelRendererBends)model.bipedRightArm).pre_rotation.setSmoothX(-80,0.7f);
			
			((ModelRendererBends)model.bipedLeftArm).rotation.setSmoothY(90,0.3f);
			((ModelRendererBends)model.bipedLeftArm).pre_rotation.setSmoothY(0-70*armSwing,0.7f);
			((ModelRendererBends)model.bipedLeftArm).pre_rotation.setSmoothX(-70,0.7f);
			
			((ModelRendererBends)model.bipedBody).rotation.setSmoothY(armSwing*20);
			((ModelRendererBends)model.bipedHead).rotation.setX(model.headRotationX-armSwing*20);
			((ModelRendererBends)model.bipedHead).rotation.setY(model.headRotationY-armSwing*20);
		}
	}
}
