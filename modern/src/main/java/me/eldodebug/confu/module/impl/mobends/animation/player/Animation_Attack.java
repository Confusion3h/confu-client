package me.eldodebug.confu.module.impl.mobends.animation.player;

import me.eldodebug.confu.module.impl.mobends.animation.MoBendsAnimation;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import me.eldodebug.confu.module.impl.mobends.data.Data_Player;
import me.eldodebug.confu.module.impl.mobends.data.MoBends_EntityData;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public class Animation_Attack extends MoBendsAnimation{
	public String getName(){
		return "attack";
	}

	@Override
	public void animate(LivingEntity argEntity, ModelBendsPlayer argModel, MoBends_EntityData argData) {
		ModelBendsPlayer model = (ModelBendsPlayer) argModel;
		Data_Player data = (Data_Player) argData;
		PlayerEntity player = (PlayerEntity) argEntity;
		
		if(!player.getMainHandStack().isEmpty()){
				if(data.ticksAfterPunch < 10){
					if(data.currentAttack == 1){
						Animation_Attack_Combo0.animate((PlayerEntity) argEntity,model,data);
					}else if(data.currentAttack == 2){
						Animation_Attack_Combo1.animate((PlayerEntity) argEntity,model,data);
					}else if(data.currentAttack == 3){
						Animation_Attack_Combo2.animate((PlayerEntity) argEntity,model,data);
					}
				}else if(data.ticksAfterPunch < 60){
					Animation_Attack_Stance.animate((PlayerEntity) argEntity,model,data);
				}
		}else{
			if(data.ticksAfterPunch < 10){
				Animation_Attack_Punch.animate((PlayerEntity) argEntity,model,data);
			}else if(data.ticksAfterPunch < 60){
				Animation_Attack_PunchStance.animate((PlayerEntity) argEntity,model,data);
			}
		}
	}
}
