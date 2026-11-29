package me.eldodebug.confu.module.impl.mobends.client.model.entity;

import me.eldodebug.confu.module.impl.mobends.client.model.ModelBoxBends;
import me.eldodebug.confu.module.impl.mobends.client.model.ModelRendererBends;
import me.eldodebug.confu.module.impl.mobends.client.model.ModelRendererBends_SeperatedChild;
import me.eldodebug.confu.module.impl.mobends.data.Data_Player;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;

/** 1.8.9 ModelBendsPlayerArmor: bending armor (64x32 armor texture) synced from the player's animation data. */
public class ModelBendsPlayerArmor {

	public ModelRendererBends bipedHead, bipedHeadwear, bipedBody;
	public ModelRendererBends bipedRightArm, bipedLeftArm, bipedRightLeg, bipedLeftLeg;
	public ModelRendererBends bipedRightForeArm, bipedLeftForeArm, bipedRightForeLeg, bipedLeftForeLeg;
	public ModelRendererBends bipedCloak, bipedEars;

	public ModelBendsPlayerArmor(float size) {
this.bipedEars = new ModelRendererBends(64, 32, 24, 0);
        this.bipedEars.addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1, size);
        this.bipedCloak = new ModelRendererBends(64, 32, 0, 0);
        this.bipedCloak.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, size);
        
        this.bipedHead = new ModelRendererBends(64, 32, 0, 0).setShowChildIfHidden(true);
        this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, size);
        this.bipedHead.setRotationPoint(0.0F, -12.0F, 0.0F);
        this.bipedHeadwear = new ModelRendererBends(64, 32, 32, 0);
        this.bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, size + 0.5F);
        this.bipedHeadwear.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.bipedBody = new ModelRendererBends(64, 32, 16, 16);
        this.bipedBody.addBox(-4.0F, -12.0F, -2.0F, 8, 12, 4, size);
        this.bipedBody.setRotationPoint(0.0F, 12.0F, 0.0F);
        
            this.bipedLeftArm = new ModelRendererBends_SeperatedChild(64, 32, 40, 16).setMother(this.bipedBody).setShowChildIfHidden(true);
            this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 6, 4, size);
            this.bipedLeftArm.setRotationPoint(5.0F, 2.0F-12.0f, 0.0F);
            this.bipedLeftArm.mirror = true;
            this.bipedRightArm = new ModelRendererBends_SeperatedChild(64, 32, 40, 16).setMother(this.bipedBody).setShowChildIfHidden(true);
            this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 6, 4, size);
            this.bipedRightArm.setRotationPoint(-5.0F, 2.0F-12.0f, 0.0F);
            
            (this.bipedRightArm).offsetBox_Add(-0.01f, 0, -0.01f).resizeBox(4.02f, 6.0f, 4.02f).updateVertices();
            (this.bipedLeftArm).offsetBox_Add(-0.01f, 0, -0.01f).resizeBox(4.02f, 6.0f, 4.02f).updateVertices();
        
            this.bipedLeftForeArm = new ModelRendererBends(64, 32, 40, 16+6);
            this.bipedLeftForeArm.addBox(-1.0F, 0.0F, -4.0F, 4, 6, 4, size);
            this.bipedLeftForeArm.setRotationPoint(0.0F, 4.0F, 2.0F);
            this.bipedLeftForeArm.mirror = true;
            (this.bipedLeftForeArm).getBox().offsetTextureQuad(this.bipedLeftForeArm,ModelBoxBends.BOTTOM, 0, -6.0f);
            this.bipedRightForeArm = new ModelRendererBends(64, 32, 40, 16+6);
            this.bipedRightForeArm.addBox(-3.0F, 0.0F, -4.0F, 4, 6, 4, size);
            this.bipedRightForeArm.setRotationPoint(0.0F, 4.0F, 2.0F);
            (this.bipedRightForeArm).getBox().offsetTextureQuad(this.bipedRightForeArm,ModelBoxBends.BOTTOM, 0, -6.0f);
            
        
        this.bipedRightLeg = new ModelRendererBends(64, 32, 0, 16);
        this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, size);
        this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
        this.bipedLeftLeg = new ModelRendererBends(64, 32, 0, 16);
        this.bipedLeftLeg.mirror = true;
        this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, size);
        this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
        
        this.bipedRightForeLeg = new ModelRendererBends(64, 32, 0, 16+6);
        this.bipedRightForeLeg.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, size);
        this.bipedRightForeLeg.setRotationPoint(0, 6.0F, -2.0F);
        (this.bipedRightForeLeg).getBox().offsetTextureQuad(this.bipedRightForeLeg,ModelBoxBends.BOTTOM, 0, -6.0f);
        this.bipedLeftForeLeg = new ModelRendererBends(64, 32, 0, 16+6);
        this.bipedLeftForeLeg.mirror = true;
        this.bipedLeftForeLeg.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, size);
        this.bipedLeftForeLeg.setRotationPoint(0, 6.0F, -2.0F);
        (this.bipedLeftForeLeg).getBox().offsetTextureQuad(this.bipedLeftForeLeg,ModelBoxBends.BOTTOM, 0, -6.0f);
        
        //this.bipedBody.addChild(this.bipedHead);
        this.bipedBody.addChild(this.bipedRightArm);
        this.bipedBody.addChild(this.bipedLeftArm);
        
        this.bipedHead.addChild(this.bipedHeadwear);
        
        this.bipedRightArm.addChild(this.bipedRightForeArm);
        this.bipedLeftArm.addChild(this.bipedLeftForeArm);
        
        this.bipedRightLeg.addChild(this.bipedRightForeLeg);
        this.bipedLeftLeg.addChild(this.bipedLeftForeLeg);
        
        ((ModelRendererBends_SeperatedChild) this.bipedRightArm).setSeperatedPart(this.bipedRightForeArm);
        ((ModelRendererBends_SeperatedChild) this.bipedLeftArm).setSeperatedPart(this.bipedLeftForeArm);
        
        (this.bipedRightLeg).offsetBox_Add(-0.01f, 0, -0.01f).resizeBox(4.02f, 6.0f, 4.02f).updateVertices();
        (this.bipedLeftLeg).offsetBox_Add(-0.01f, 0, -0.01f).resizeBox(4.02f, 6.0f, 4.02f).updateVertices();
    	}

	/** 1.8.9 setRotationAngles: copy the pose computed by the player model this frame. */
	public void sync(int entityId) {
		Data_Player data = Data_Player.get(entityId);
		bipedHead.sync(data.head);
		bipedHeadwear.sync(data.headwear);
		bipedBody.sync(data.body);
		bipedRightArm.sync(data.rightArm);
		bipedLeftArm.sync(data.leftArm);
		bipedRightLeg.sync(data.rightLeg);
		bipedLeftLeg.sync(data.leftLeg);
		bipedRightForeArm.sync(data.rightForeArm);
		bipedLeftForeArm.sync(data.leftForeArm);
		bipedRightForeLeg.sync(data.rightForeLeg);
		bipedLeftForeLeg.sync(data.leftForeLeg);
	}

	/** Piece visibility follows the vanilla armor model (set per slot by ArmorFeatureRenderer). */
	public void copyVisibility(BipedEntityModel<?> v) {
		bipedHead.showModel = v.head.visible;
		bipedHeadwear.showModel = v.hat.visible;
		bipedBody.showModel = v.body.visible;
		bipedRightArm.showModel = v.rightArm.visible;
		bipedRightForeArm.showModel = v.rightArm.visible;
		bipedLeftArm.showModel = v.leftArm.visible;
		bipedLeftForeArm.showModel = v.leftArm.visible;
		bipedRightLeg.showModel = v.rightLeg.visible;
		bipedRightForeLeg.showModel = v.rightLeg.visible;
		bipedLeftLeg.showModel = v.leftLeg.visible;
		bipedLeftForeLeg.showModel = v.leftLeg.visible;
	}

	public void render(MatrixStack m, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
		bipedBody.render(m, consumer, light, overlay, r, g, b, a);
		bipedRightLeg.render(m, consumer, light, overlay, r, g, b, a);
		bipedLeftLeg.render(m, consumer, light, overlay, r, g, b, a);
		m.push();
		bipedBody.postRender(m);
		bipedHead.render(m, consumer, light, overlay, r, g, b, a);
		m.pop();
	}
}
