package me.eldodebug.confu.module.impl.mobends.animation.player;

import me.eldodebug.confu.module.impl.mobends.animation.MoBendsAnimation;
import me.eldodebug.confu.module.impl.mobends.client.model.ModelRendererBends;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import me.eldodebug.confu.module.impl.mobends.data.MoBends_EntityData;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class Animation_Mining extends MoBendsAnimation {
	
	public String getName(){
		return "mining";
	}

	@Override
	public void animate(LivingEntity argEntity, ModelBendsPlayer argModel, MoBends_EntityData argData) {
		ModelBendsPlayer model = (ModelBendsPlayer) argModel;
		PlayerEntity player = (PlayerEntity) argEntity;
		
		((ModelRendererBends)model.bipedRightLeg).rotation.setSmoothZ(10,0.3f);
		((ModelRendererBends)model.bipedLeftLeg).rotation.setSmoothZ(-10,0.3f);
		model.renderOffset.setSmoothY(-1.5f,0.3f);
		
		if(player.handSwinging){
			float speed = 1.8f;
			
			float progress = (player.age*speed/20.0f)%1;
			float progress2 = ((player.age-2)*speed/20.0f)%1;
			
			float armSwing = (MathHelper.cos(progress*(float)Math.PI*2)+1)/2*-60-30+model.headRotationX*0.5f-30.0f;
			
			
			float armYRot = 30.0f+MathHelper.cos((armSwing-90)/180.0f*3.14f)*-5.0f;
			
			((ModelRendererBends)model.bipedRightArm).rotation.setSmoothX(armSwing,0.7f);
			((ModelRendererBends)model.bipedRightArm).rotation.setSmoothY(-armYRot,0.7f);
			model.renderItemRotation.setSmoothZ(-30.0f,0.3f);
			
			((ModelRendererBends)model.bipedBody).rotation.setSmoothY(MathHelper.sin(progress2*(float)Math.PI*2)*-20);
			((ModelRendererBends)model.bipedHead).rotation.setSmoothX(model.headRotationX-model.bipedBody.rotateAngleX);
			((ModelRendererBends)model.bipedHead).rotation.setSmoothY(model.headRotationY-model.bipedBody.rotateAngleY);
		}
	}
}
