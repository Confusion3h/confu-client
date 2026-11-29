package me.eldodebug.confu.module.impl.mobends.client.model.entity;

import org.joml.Vector3f;

import me.eldodebug.confu.module.impl.mobends.animation.MoBendsAnimations;
import me.eldodebug.confu.module.impl.mobends.client.model.ModelBoxBends;
import me.eldodebug.confu.module.impl.mobends.client.model.ModelRendererBends;
import me.eldodebug.confu.module.impl.mobends.client.model.ModelRendererBends_SeperatedChild;
import me.eldodebug.confu.module.impl.mobends.client.renderer.SwordTrail;
import me.eldodebug.confu.module.impl.mobends.data.Data_Player;
import me.eldodebug.confu.module.impl.mobends.util.BendsVar;
import me.eldodebug.confu.module.impl.mobends.util.SmoothVector3f;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.util.math.RotationAxis;

/** 1.8.9 Mo' Bends ModelBendsPlayer: split limbs, body-parented head and arms, smoothed pose. */
public class ModelBendsPlayer {

	public ModelRendererBends bipedHead, bipedHeadwear, bipedBody, bipedBodyWear;
	public ModelRendererBends bipedRightArm, bipedLeftArm, bipedRightLeg, bipedLeftLeg;
	public ModelRendererBends bipedRightArmwear, bipedLeftArmwear, bipedRightLegwear, bipedLeftLegwear;
	public ModelRendererBends bipedRightForeArm, bipedLeftForeArm, bipedRightForeLeg, bipedLeftForeLeg;
	public ModelRendererBends bipedRightForeArmwear, bipedLeftForeArmwear, bipedRightForeLegwear, bipedLeftForeLegwear;
	public ModelRendererBends bipedCloak, bipedEars;
	public boolean smallArms;
	public boolean aimedBow;
	public SmoothVector3f renderOffset = new SmoothVector3f();
	public SmoothVector3f renderRotation = new SmoothVector3f();
	public SmoothVector3f renderItemRotation = new SmoothVector3f();
	public SwordTrail swordTrail = new SwordTrail();
	public float headRotationX, headRotationY;
	public float armSwing, armSwingAmount;

	public ModelBendsPlayer(float size, boolean smallArms) {
		this.smallArms = smallArms;
        this.bipedEars = new ModelRendererBends(64, 64, 24, 0);
        this.bipedEars.addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1, size);
        this.bipedCloak = new ModelRendererBends(64, 64, 0, 0);
        
        this.bipedCloak.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, size);

        this.bipedHeadwear = new ModelRendererBends(64, 64, 32, 0);
        this.bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, size + 0.5F);
        this.bipedHeadwear.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.bipedBody = new ModelRendererBends(64, 64, 16, 16);
        this.bipedBody.addBox(-4.0F, -12.0F, -2.0F, 8, 12, 4, size);
        this.bipedBody.setRotationPoint(0.0F, 12.0F, 0.0F);
        this.bipedHead = new ModelRendererBends(64, 64, 0, 0).setShowChildIfHidden(true);
        this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, size);
        this.bipedHead.setRotationPoint(0.0F, -12.0F, 0.0F);

        if (smallArms)
        {
            this.bipedLeftArm = new ModelRendererBends_SeperatedChild(64, 64, 32, 48).setMother((ModelRendererBends) this.bipedBody).setShowChildIfHidden(true);
            this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 3, 6, 4, size);
            this.bipedLeftArm.setRotationPoint(5.0F, 2.5F-12.0f, 0.0F);
            this.bipedRightArm = new ModelRendererBends_SeperatedChild(64, 64, 40, 16).setMother((ModelRendererBends) this.bipedBody).setShowChildIfHidden(true);
            this.bipedRightArm.addBox(-2.0F, -2.0F, -2.0F, 3, 6, 4, size);
            this.bipedRightArm.setRotationPoint(-5.0F, 2.5F-12.0f, 0.0F);
            this.bipedLeftArmwear = new ModelRendererBends(64, 64, 48, 48);
            this.bipedLeftArmwear.addBox(-1.0F, -2.0F, -2.0F, 3, 6, 4, size + 0.25F);
            ((ModelRendererBends)this.bipedLeftArmwear).getBox().resY-=0.25f;
            ((ModelRendererBends)this.bipedLeftArmwear).getBox().updateVertexPositions(this.bipedLeftArmwear);
            this.bipedLeftArmwear.setRotationPoint(0.0f,0.0f,0.0f);
            this.bipedRightArmwear = new ModelRendererBends(64, 64, 40, 32);
            this.bipedRightArmwear.addBox(-2.0F, -2.0F, -2.0F, 3, 6, 4, size + 0.25F);
            ((ModelRendererBends)this.bipedRightArmwear).getBox().resY-=0.25f;
            ((ModelRendererBends)this.bipedRightArmwear).getBox().updateVertexPositions(this.bipedRightArmwear);
            this.bipedRightArmwear.setRotationPoint(0.0f,0.0f,0.0f);
            ((ModelRendererBends)this.bipedRightArm).offsetBox_Add(-0.01f, 0, -0.01f).resizeBox(3.02f, 6.0f, 4.02f).updateVertices();
            ((ModelRendererBends)this.bipedLeftArm).offsetBox_Add(-0.01f, 0, -0.01f).resizeBox(3.02f, 6.0f, 4.02f).updateVertices();

            this.bipedLeftForeArm = new ModelRendererBends(64, 64, 32, 48+6);
            this.bipedLeftForeArm.addBox(-1.0F, 0.0F, -4.0F, 3, 6, 4, size);
            this.bipedLeftForeArm.setRotationPoint(0.0F, 4.0F, 2.0F);
            ((ModelRendererBends)this.bipedLeftForeArm).getBox().offsetTextureQuad(this.bipedLeftForeArm,ModelBoxBends.BOTTOM, 0, -6.0f);
            this.bipedRightForeArm = new ModelRendererBends(64, 64, 40, 16+6);
            this.bipedRightForeArm.addBox(-2.0F, 0.0F, -4.0F, 3, 6, 4, size);
            this.bipedRightForeArm.setRotationPoint(0.0F, 4.0F, 2.0F);
            ((ModelRendererBends)this.bipedRightForeArm).getBox().offsetTextureQuad(this.bipedRightForeArm,ModelBoxBends.BOTTOM, 0, -6.0f);

            this.bipedLeftForeArmwear = new ModelRendererBends(64, 64, 48, 48+6);
            this.bipedLeftForeArmwear.addBox(-1.0F, 0.0F, -4.0F, 3, 6, 4, size + 0.25F);
            this.bipedLeftForeArmwear.getBox().resY-=0.25f;
            this.bipedLeftForeArmwear.getBox().offsetY+=0.25f;
            this.bipedLeftForeArmwear.getBox().updateVertexPositions(this.bipedLeftForeArmwear);
            this.bipedLeftForeArmwear.setRotationPoint(0.0f,0.0f,0.0f);
            ((ModelRendererBends)this.bipedLeftForeArmwear).getBox().offsetTextureQuad(this.bipedLeftForeArmwear,ModelBoxBends.BOTTOM, 0, -6.0f);
            this.bipedRightForeArmwear = new ModelRendererBends(64, 64, 40, 32+6);
            this.bipedRightForeArmwear.addBox(-2.0F, 0.0F, -4.0F, 3, 6, 4, size + 0.25F);
            this.bipedRightForeArmwear.getBox().resY-=0.25f;
            this.bipedRightForeArmwear.getBox().offsetY+=0.25f;
            this.bipedRightForeArmwear.getBox().updateVertexPositions(this.bipedRightForeArmwear);
            this.bipedRightForeArmwear.setRotationPoint(0.0f,0.0f,0.0f);
            ((ModelRendererBends)this.bipedRightForeArmwear).getBox().offsetTextureQuad(this.bipedRightForeArmwear,ModelBoxBends.BOTTOM, 0, -6.0f);
            //((ModelRendererBends)this.bipedLeftForeArmwear).offsetBox_Add(-0.005f, 0, -0.005f).resizeBox(3.01f+0.5f, 6.0f+0.25f, 4.01f+0.5f).updateVertices();
            //((ModelRendererBends)this.bipedRightForeArmwear).offsetBox_Add(-0.005f, 0, -0.005f).resizeBox(3.01f+0.5f, 6.0f+0.25f, 4.01f+0.5f).updateVertices();
        }
        else
        {
            this.bipedLeftArm = new ModelRendererBends_SeperatedChild(64, 64, 32, 48).setMother((ModelRendererBends) this.bipedBody).setShowChildIfHidden(true);
            this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 6, 4, size);
            this.bipedLeftArm.setRotationPoint(5.0F, 2.0F-12.0f, 0.0F);
            this.bipedRightArm = new ModelRendererBends_SeperatedChild(64, 64, 40, 16).setMother((ModelRendererBends) this.bipedBody).setShowChildIfHidden(true);
            this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 6, 4, size);
            this.bipedRightArm.setRotationPoint(-5.0F, 2.0F-12.0f, 0.0F);
            this.bipedLeftArmwear = new ModelRendererBends(64, 64, 48, 48);
            this.bipedLeftArmwear.addBox(-1.0F, -2.0F, -2.0F, 4, 6, 4, size + 0.25F);
            ((ModelRendererBends)this.bipedLeftArmwear).getBox().resY-=0.25f;
            ((ModelRendererBends)this.bipedLeftArmwear).getBox().updateVertexPositions(this.bipedLeftArmwear);
            this.bipedLeftArmwear.setRotationPoint(0.0f, 0.0f, 0.0f);
            this.bipedRightArmwear = new ModelRendererBends(64, 64, 40, 32);
            this.bipedRightArmwear.addBox(-3.0F, -2.0F, -2.0F, 4, 6, 4, size + 0.25F);
            this.bipedRightArmwear.setRotationPoint(0.0f, 0.0f, 0.0f);

            ((ModelRendererBends)this.bipedRightArm).offsetBox_Add(-0.01f, 0, -0.01f).resizeBox(4.02f, 6.0f, 4.02f).updateVertices();
            ((ModelRendererBends)this.bipedLeftArm).offsetBox_Add(-0.01f, 0, -0.01f).resizeBox(4.02f, 6.0f, 4.02f).updateVertices();

            this.bipedLeftForeArm = new ModelRendererBends(64, 64, 32, 48+6);
            this.bipedLeftForeArm.addBox(-1.0F, 0.0F, -4.0F, 4, 6, 4, size);
            this.bipedLeftForeArm.setRotationPoint(0.0F, 4.0F, 2.0F);
            ((ModelRendererBends)this.bipedLeftForeArm).getBox().offsetTextureQuad(this.bipedLeftForeArm,ModelBoxBends.BOTTOM, 0, -6.0f);
            this.bipedRightForeArm = new ModelRendererBends(64, 64, 40, 16+6);
            this.bipedRightForeArm.addBox(-3.0F, 0.0F, -4.0F, 4, 6, 4, size);
            this.bipedRightForeArm.setRotationPoint(0.0F, 4.0F, 2.0F);
            ((ModelRendererBends)this.bipedRightForeArm).getBox().offsetTextureQuad(this.bipedRightForeArm,ModelBoxBends.BOTTOM, 0, -6.0f);

            this.bipedLeftForeArmwear = new ModelRendererBends(64, 64, 48, 48+6);
            this.bipedLeftForeArmwear.addBox(-1.0F, 0.0F, -4.0F, 4, 6, 4, size + 0.25F);
            this.bipedLeftForeArmwear.getBox().resY-=0.25f;
            this.bipedLeftForeArmwear.getBox().offsetY+=0.25f;
            this.bipedLeftForeArmwear.getBox().updateVertexPositions(this.bipedLeftForeArmwear);
            this.bipedLeftForeArmwear.setRotationPoint(0.0f,0.0f,0.0f);
            ((ModelRendererBends)this.bipedLeftForeArmwear).getBox().offsetTextureQuad(this.bipedLeftForeArmwear,ModelBoxBends.BOTTOM, 0, -6.0f);
            this.bipedRightForeArmwear = new ModelRendererBends(64, 64, 40, 32+6);
            this.bipedRightForeArmwear.addBox(-3.0F, 0.0F, -4.0F, 4, 6, 4, size + 0.25F);
            this.bipedRightForeArmwear.setRotationPoint(0.0f,0.0f,0.0f);
            ((ModelRendererBends)this.bipedRightForeArmwear).getBox().offsetTextureQuad(this.bipedRightForeArmwear,ModelBoxBends.BOTTOM, 0, -6.0f);
        }

        this.bipedRightLeg = new ModelRendererBends(64, 64, 0, 16);
        this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, size);
        this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
        this.bipedLeftLeg = new ModelRendererBends(64, 64, 16, 48);
        this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, size);
        this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
        this.bipedLeftLegwear = new ModelRendererBends(64, 64, 0, 48);
        this.bipedLeftLegwear.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, size + 0.25F);
        ((ModelRendererBends)this.bipedLeftLegwear).getBox().resY-=0.25f;
        ((ModelRendererBends)this.bipedLeftLegwear).getBox().updateVertexPositions(this.bipedLeftLegwear);
        this.bipedLeftLegwear.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.bipedRightLegwear = new ModelRendererBends(64, 64, 0, 32);
        this.bipedRightLegwear.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, size + 0.25F);
        ((ModelRendererBends)this.bipedRightLegwear).getBox().resY-=0.25f;
        ((ModelRendererBends)this.bipedRightLegwear).getBox().updateVertexPositions(this.bipedRightLegwear);
        this.bipedRightLegwear.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.bipedBodyWear = new ModelRendererBends(64, 64, 16, 32);
        this.bipedBodyWear.addBox(-4.0F, -12.0F, -2.0F, 8, 12, 4, size + 0.25F);
        this.bipedBodyWear.setRotationPoint(0.0F, 0.0F, 0.0F);

        this.bipedRightForeLeg = new ModelRendererBends(64, 64, 0, 16+6);
        this.bipedRightForeLeg.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, size);
        this.bipedRightForeLeg.setRotationPoint(0, 6.0F, -2.0F);
        ((ModelRendererBends)this.bipedRightForeLeg).getBox().offsetTextureQuad(this.bipedRightForeLeg,ModelBoxBends.BOTTOM, 0, -6.0f);
        this.bipedLeftForeLeg = new ModelRendererBends(64, 64, 16, 48+6);
        this.bipedLeftForeLeg.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, size);
        this.bipedLeftForeLeg.setRotationPoint(0, 6.0F, -2.0F);
        ((ModelRendererBends)this.bipedLeftForeLeg).getBox().offsetTextureQuad(this.bipedLeftForeLeg,ModelBoxBends.BOTTOM, 0, -6.0f);
        this.bipedRightForeLegwear = new ModelRendererBends(64, 64, 0, 32+6);
        this.bipedRightForeLegwear.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, size + 0.25F);
        this.bipedRightForeLegwear.getBox().resY-=0.25f;
        this.bipedRightForeLegwear.getBox().offsetY+=0.25f;
        this.bipedRightForeLegwear.getBox().updateVertexPositions(this.bipedRightForeLegwear);
        this.bipedRightForeLegwear.setRotationPoint(0.0f, 0.0f, 0.0f);
        ((ModelRendererBends)this.bipedRightForeLegwear).getBox().offsetTextureQuad(this.bipedRightForeLegwear,ModelBoxBends.BOTTOM, 0, -6.0f);
        this.bipedLeftForeLegwear = new ModelRendererBends(64, 64, 0, 48+6);
        this.bipedLeftForeLegwear.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, size + 0.25F);
        this.bipedLeftForeLegwear.getBox().resY-=0.25f;
        this.bipedLeftForeLegwear.getBox().offsetY+=0.25f;
        this.bipedLeftForeLegwear.getBox().updateVertexPositions(this.bipedLeftForeLegwear);
        this.bipedLeftForeLegwear.setRotationPoint(0.0f, 0.0f, 0.0f);
        ((ModelRendererBends)this.bipedLeftForeLegwear).getBox().offsetTextureQuad(this.bipedLeftForeLegwear,ModelBoxBends.BOTTOM, 0, -6.0f);

        /*this.bipedBody = new ModelRendererBends(64, 64, 16, 16).setShowChildIfHidden(true);
        this.bipedBody.addBox(-4.0F, -12.0F, -2.0F, 8, 12, 4, p_i1149_1_);
        this.bipedBody.setRotationPoint(0.0F, 0.0F + p_i1149_2_ + 12, 0.0F);
        this.bipedRightArm = new ModelRendererBends_SeperatedChild(64, 64, 40, 16).setMother((ModelRendererBends) this.bipedBody);
        this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 6, 4, p_i1149_1_);
        this.bipedRightArm.setRotationPoint(-5.0F, 2.0F + p_i1149_2_ - 12.0f, 0.0F);
        this.bipedLeftArm = new ModelRendererBends_SeperatedChild(64, 64, 40, 16).setMother((ModelRendererBends) this.bipedBody);
        this.bipedLeftArm.mirror = true;
        this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 6, 4, p_i1149_1_);
        this.bipedLeftArm.setRotationPoint(5.0F, 2.0F + p_i1149_2_ - 12.0f, 0.0F);
        this.bipedRightLeg = new ModelRendererBends(64, 64, 0, 16);
        this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, p_i1149_1_);
        this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F + p_i1149_2_, 0.0F);
        this.bipedLeftLeg = new ModelRendererBends(64, 64, 0, 16);
        this.bipedLeftLeg.mirror = true;
        this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, p_i1149_1_);
        this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F + p_i1149_2_, 0.0F);

        this.bipedRightForeArm = new ModelRendererBends(64, 64, 40, 16+6);
        this.bipedRightForeArm.addBox(0, 0, -4.0f, 4, 6, 4, p_i1149_1_);
        this.bipedRightForeArm.setRotationPoint(-4.0f+1.0f, 4.0f, 2.0F);
        ((ModelRendererBends)this.bipedRightForeArm).getBox().offsetTextureQuad(this.bipedRightForeArm,ModelBoxBends.BOTTOM, 0, -6.0f);
        this.bipedLeftForeArm = new ModelRendererBends(64, 64, 40, 16+6);
        this.bipedLeftForeArm.mirror = true;
        this.bipedLeftForeArm.addBox(0, 0, -4.0f, 4, 6, 4, p_i1149_1_);
        this.bipedLeftForeArm.setRotationPoint(-1.0f, 4.0f, 2.0F);
        ((ModelRendererBends)this.bipedLeftForeArm).getBox().offsetTextureQuad(this.bipedRightForeArm,ModelBoxBends.BOTTOM, 0, -6.0f);

        this.bipedRightForeLeg = new ModelRendererBends(64, 64, 0, 16+6);
        this.bipedRightForeLeg.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, p_i1149_1_);
        this.bipedRightForeLeg.setRotationPoint(0.0f, 6.0f, -2.0F);
        ((ModelRendererBends)this.bipedRightForeLeg).getBox().offsetTextureQuad(this.bipedRightForeLeg,ModelBoxBends.BOTTOM, 0, -6.0f);

        this.bipedLeftForeLeg = new ModelRendererBends(64, 64, 0, 16+6);
        this.bipedLeftForeLeg.mirror = true;
        this.bipedLeftForeLeg.addBox(-2.0F, 0.0F, 0.0F, 4, 6, 4, p_i1149_1_);
        this.bipedLeftForeLeg.setRotationPoint(0.0f, 6.0f, -2.0F);
        ((ModelRendererBends)this.bipedLeftForeLeg).getBox().offsetTextureQuad(this.bipedLeftForeLeg,ModelBoxBends.BOTTOM, 0, -6.0f);
        */
        this.bipedBody.addChild(this.bipedRightArm);
        this.bipedBody.addChild(this.bipedLeftArm);
        this.bipedBody.addChild(this.bipedHead);
        this.bipedBody.addChild(this.bipedBodyWear);

        this.bipedHead.addChild(this.bipedHeadwear);

        this.bipedRightArm.addChild(this.bipedRightForeArm);
        this.bipedLeftArm.addChild(this.bipedLeftForeArm);
        this.bipedRightArm.addChild(this.bipedRightArmwear);
        this.bipedLeftArm.addChild(this.bipedLeftArmwear);
        this.bipedRightForeArm.addChild(this.bipedRightForeArmwear);
        this.bipedLeftForeArm.addChild(this.bipedLeftForeArmwear);

        this.bipedRightLeg.addChild(this.bipedRightForeLeg);
        this.bipedLeftLeg.addChild(this.bipedLeftForeLeg);
        this.bipedRightLeg.addChild(this.bipedRightLegwear);
        this.bipedLeftLeg.addChild(this.bipedLeftLegwear);
        this.bipedRightForeLeg.addChild(this.bipedRightForeLegwear);
        this.bipedLeftForeLeg.addChild(this.bipedLeftForeLegwear);

        ((ModelRendererBends_SeperatedChild)this.bipedRightArm).setSeperatedPart((ModelRendererBends) this.bipedRightForeArm);
        ((ModelRendererBends_SeperatedChild)this.bipedLeftArm).setSeperatedPart((ModelRendererBends) this.bipedLeftForeArm);

        ((ModelRendererBends)this.bipedRightLeg).offsetBox_Add(-0.01f, 0, -0.01f).resizeBox(4.02f, 6.0f, 4.02f).updateVertices();
        ((ModelRendererBends)this.bipedLeftLeg).offsetBox_Add(-0.01f, 0, -0.01f).resizeBox(4.02f, 6.0f, 4.02f).updateVertices();
	}

	public void render(MatrixStack m, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
		this.bipedBody.render(m, consumer, light, overlay, r, g, b, a);
		this.bipedRightLeg.render(m, consumer, light, overlay, r, g, b, a);
		this.bipedLeftLeg.render(m, consumer, light, overlay, r, g, b, a);
	}

	/** 1.8.9 setRotationAngles: picks the animation set for the state and advances the smoothing. */
	public void setRotationAngles(float swingTime, float swingAmount, float headY, float headX, PlayerEntity entity) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null || mc.isPaused()) {
			return;
		}
		Data_Player data = Data_Player.get(entity.getId());
		this.armSwing = swingTime;
		this.armSwingAmount = swingAmount;
		this.headRotationX = headX;
		this.headRotationY = headY;
		if (mc.currentScreen != null && entity == mc.player) {
			this.headRotationY = 0;
		}
		this.bipedHead.sync(data.head);
		this.bipedHeadwear.sync(data.headwear);
		this.bipedBody.sync(data.body);
		this.bipedRightArm.sync(data.rightArm);
		this.bipedLeftArm.sync(data.leftArm);
		this.bipedRightLeg.sync(data.rightLeg);
		this.bipedLeftLeg.sync(data.leftLeg);
		this.bipedRightForeArm.sync(data.rightForeArm);
		this.bipedLeftForeArm.sync(data.leftForeArm);
		this.bipedRightForeLeg.sync(data.rightForeLeg);
		this.bipedLeftForeLeg.sync(data.leftForeLeg);
		this.renderOffset.set(data.renderOffset);
		this.renderRotation.set(data.renderRotation);
		this.renderItemRotation.set(data.renderItemRotation);
		this.swordTrail = data.swordTrail;

		if (data.canBeUpdated()) {
			this.renderOffset.setSmooth(new Vector3f(0, -1F, 0), 0.5F);
			this.renderRotation.setSmooth(new Vector3f(0, 0, 0), 0.5F);
			this.renderItemRotation.setSmooth(new Vector3f(0, 0, 0), 0.5F);
			for (ModelRendererBends part : animatedParts()) {
				part.resetScale();
			}
			BendsVar.tempData = data;
			if (entity.hasVehicle()) {
				MoBendsAnimations.get("riding").animate(entity, this, data);
			} else if (entity.isTouchingWater()) {
				MoBendsAnimations.get("swimming").animate(entity, this, data);
			} else if (!data.isOnGround() || data.ticksAfterTouchdown < 2) {
				MoBendsAnimations.get("jump").animate(entity, this, data);
			} else {
				if (data.motion.x == 0.0F && data.motion.z == 0.0F) {
					MoBendsAnimations.get("stand").animate(entity, this, data);
				} else if (entity.isSprinting()) {
					MoBendsAnimations.get("sprint").animate(entity, this, data);
				} else {
					MoBendsAnimations.get("walk").animate(entity, this, data);
				}
				if (entity.isSneaking()) {
					MoBendsAnimations.get("sneak").animate(entity, this, data);
				}
			}
			ItemStack held = entity.getMainHandStack();
			if (this.aimedBow) {
				MoBendsAnimations.get("bow").animate(entity, this, data);
			} else if (!held.isEmpty() && (held.getItem() instanceof PickaxeItem || Block.getBlockFromItem(held.getItem()) != Blocks.AIR)) {
				MoBendsAnimations.get("mining").animate(entity, this, data);
			} else if (!held.isEmpty() && held.getItem() instanceof AxeItem) {
				MoBendsAnimations.get("axe").animate(entity, this, data);
			} else {
				MoBendsAnimations.get("attack").animate(entity, this, data);
			}
			for (ModelRendererBends part : animatedParts()) {
				part.update(data.ticksPerFrame);
			}
			this.renderOffset.update(data.ticksPerFrame);
			this.renderRotation.update(data.ticksPerFrame);
			this.renderItemRotation.update(data.ticksPerFrame);
			this.swordTrail.update(data.ticksPerFrame);
			data.updatedThisFrame = true;
		}
		data.syncModelInfo(this);
	}

	private ModelRendererBends[] animatedParts() {
		return new ModelRendererBends[] {bipedHead, bipedHeadwear, bipedBody, bipedRightArm, bipedLeftArm, bipedRightLeg,
				bipedLeftLeg, bipedRightForeArm, bipedLeftForeArm, bipedRightForeLeg, bipedLeftForeLeg};
	}

	/** 1.8.9 preRenderCallback translate (pixels, y flipped). */
	public void postRenderTranslate(MatrixStack m) {
		m.translate(renderOffset.vSmooth.x / 16F, -renderOffset.vSmooth.y / 16F, renderOffset.vSmooth.z / 16F);
	}

	public void postRenderRotate(MatrixStack m) {
		m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(renderRotation.getX()));
		m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(renderRotation.getY()));
		m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(renderRotation.getZ()));
	}

	/** 1.8.9 postRenderArm: body -> upper arm -> forearm -> item rotation (right hand). */
	public void postRenderArm(MatrixStack m, boolean left) {
		(left ? bipedLeftArm : bipedRightArm).postRender(m);
		(left ? bipedLeftForeArm : bipedRightForeArm).postRender(m);
		m.translate(0F, (-4.0F + 8) / 16F, -2.0F / 16F);
		m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(renderItemRotation.vSmooth.x));
		m.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(renderItemRotation.vSmooth.y));
		m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(renderItemRotation.vSmooth.z));
		m.translate(0F, -8.0F / 16F, 0F);
	}

	public void updateWithEntityData(PlayerEntity player) {
		Data_Player data = Data_Player.get(player.getId());
		this.renderOffset.set(data.renderOffset);
		this.renderRotation.set(data.renderRotation);
		this.renderItemRotation.set(data.renderItemRotation);
	}
}
