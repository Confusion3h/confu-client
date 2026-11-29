package me.eldodebug.confu.module.impl.mobends.data;

import java.util.ArrayList;
import java.util.List;

import me.eldodebug.confu.module.impl.mobends.client.model.ModelRendererBends;
import me.eldodebug.confu.module.impl.mobends.client.model.entity.ModelBendsPlayer;
import me.eldodebug.confu.module.impl.mobends.client.renderer.SwordTrail;
import me.eldodebug.confu.module.impl.mobends.util.SmoothVector3f;

/** 1.8.9 Data_Player: the pose state of one player, synced in and out of the shared model. */
public class Data_Player extends MoBends_EntityData {

	public static final List<Data_Player> dataList = new ArrayList<>();

	public ModelRendererBends head, headwear, body, rightArm, leftArm, rightLeg, leftLeg;
	public ModelRendererBends rightForeArm, leftForeArm, rightForeLeg, leftForeLeg;
	public SmoothVector3f renderOffset = new SmoothVector3f();
	public SmoothVector3f renderRotation = new SmoothVector3f();
	public SmoothVector3f renderItemRotation = new SmoothVector3f();
	public SwordTrail swordTrail = new SwordTrail();
	public boolean sprintJumpLeg;
	public boolean fistPunchArm;
	public int currentAttack;

	public Data_Player(int entityID) {
		super(entityID);
	}

	private static ModelRendererBends state(ModelRendererBends current, ModelRendererBends source) {
		ModelRendererBends s = current != null ? current : new ModelRendererBends(64, 64);
		s.sync(source);
		return s;
	}

	public void syncModelInfo(ModelBendsPlayer model) {
		head = state(head, model.bipedHead);
		headwear = state(headwear, model.bipedHeadwear);
		body = state(body, model.bipedBody);
		rightArm = state(rightArm, model.bipedRightArm);
		leftArm = state(leftArm, model.bipedLeftArm);
		rightLeg = state(rightLeg, model.bipedRightLeg);
		leftLeg = state(leftLeg, model.bipedLeftLeg);
		rightForeArm = state(rightForeArm, model.bipedRightForeArm);
		leftForeArm = state(leftForeArm, model.bipedLeftForeArm);
		rightForeLeg = state(rightForeLeg, model.bipedRightForeLeg);
		leftForeLeg = state(leftForeLeg, model.bipedLeftForeLeg);
		this.renderOffset.set(model.renderOffset);
		this.renderRotation.set(model.renderRotation);
		this.renderItemRotation.set(model.renderItemRotation);
		this.swordTrail = model.swordTrail;
	}

	public static Data_Player get(int entityID) {
		for (Data_Player data : dataList) {
			if (data.entityID == entityID) {
				return data;
			}
		}
		Data_Player created = new Data_Player(entityID);
		if (world() != null && world().getEntityById(entityID) != null) {
			dataList.add(created);
		}
		return created;
	}

	@Override
	public void update(float partialTicks) {
		super.update(partialTicks);
		if (this.ticksAfterPunch > 20) {
			this.currentAttack = 0;
		}
		if (this.ticksAfterThrowup - this.ticksPerFrame == 0.0F) {
			this.sprintJumpLeg = !this.sprintJumpLeg;
		}
	}

	@Override
	public void onPunch() {
		boolean thirdSwordAttack = true;
		if (getEntity() != null && !getEntity().getMainHandStack().isEmpty()) {
			if (this.ticksAfterPunch > 6.0F) {
				if (this.currentAttack == 0) {
					this.currentAttack = 1;
					this.ticksAfterPunch = 0;
				} else if (this.ticksAfterPunch < 15.0F) {
					if (this.currentAttack == 1) {
						this.currentAttack = 2;
					} else if (this.currentAttack == 2) {
						this.currentAttack = (!thirdSwordAttack || this.getEntity().hasVehicle()) ? 1 : 3;
					} else if (this.currentAttack == 3) {
						this.currentAttack = 1;
					}
					this.ticksAfterPunch = 0;
				}
			}
		} else {
			this.fistPunchArm = !this.fistPunchArm;
			this.ticksAfterPunch = 0;
		}
	}
}
