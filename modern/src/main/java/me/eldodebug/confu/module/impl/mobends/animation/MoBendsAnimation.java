package me.eldodebug.confu.module.impl.mobends.animation;

import me.eldodebug.confu.module.impl.mobends.data.MoBends_EntityData;

import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import net.minecraft.entity.LivingEntity;

public abstract class MoBendsAnimation {
	public abstract void animate(LivingEntity argEntity, ModelBendsPlayer argModel, MoBends_EntityData argData);
	public abstract String getName();
}
