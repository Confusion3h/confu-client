package me.eldodebug.soar.management.mods.impl;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.opengl.GL11;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.injection.interfaces.IMixinMinecraft;
import me.eldodebug.soar.injection.interfaces.IMixinRenderManager;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventJump;
import me.eldodebug.soar.management.event.impl.EventRender3D;
import me.eldodebug.soar.management.event.impl.EventUpdate;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Vec3;

public class JumpCircleMod extends Mod {

	private List<JumpCircle> circles = new ArrayList<JumpCircle>();
	private boolean jumping;
	
	public JumpCircleMod() {
		super(TranslateText.JUMP_CIRCLE, TranslateText.JUMP_CIRCLE_DESCRIPTION, ModCategory.RENDER);
	}
	
	@EventTarget
	public void onUpdate(EventUpdate event) {
		
		if(jumping && mc.thePlayer.onGround) {
			jumping = false;
			circles.add(new JumpCircle(mc.thePlayer.getPositionVector()));
		}
		
		circles.removeIf(JumpCircle::update);
	}
	
	@EventTarget
	public void onJump(EventJump event) {
		jumping = true;
	}
	
	@EventTarget
	public void onRender3D(EventRender3D event) {
		
		if (circles.isEmpty()) {
			return;
		}
        int color = Glide.getInstance().getColorManager().getCurrentColor().getInterpolateColor().getRGB();
        float red = (color >> 16 & 255) / 255f;
        float green = (color >> 8 & 255) / 255f;
        float blue = (color & 255) / 255f;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_COLOR_BUFFER_BIT);
        try {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glShadeModel(GL11.GL_SMOOTH);

            for (JumpCircle circle : circles) {
                GL11.glBegin(GL11.GL_QUAD_STRIP);
                for (int i = 0; i <= 360; i += 5) {


                    Vec3 pos = circle.pos();
                    double x = Math.cos(Math.toRadians(i)) * createAnimation(1.0 - circle.getAnimation(((IMixinMinecraft)mc).getTimer().renderPartialTicks)) * 0.7;
                    double z = Math.sin(Math.toRadians(i)) * createAnimation(1.0 - circle.getAnimation(((IMixinMinecraft)mc).getTimer().renderPartialTicks)) * 0.7;
                    GL11.glColor4d(red, green, blue, 0.6 * circle.getAnimation(((IMixinMinecraft)mc).getTimer().renderPartialTicks));
                    GL11.glVertex3d(pos.xCoord + x, pos.yCoord + (double)0.2f, pos.zCoord + z);
                    GL11.glColor4d(red, green, blue, 0.2 * circle.getAnimation(((IMixinMinecraft)mc).getTimer().renderPartialTicks));
                    GL11.glVertex3d(pos.xCoord + x * 1.4, pos.yCoord + (double)0.2f, pos.zCoord + z * 1.4);
                }
                GL11.glEnd();
            }
        } finally {
            GL11.glPopAttrib();
        }
	}
	
    private static double createAnimation(double value) {
        return Math.sqrt(1.0 - Math.pow(value - 1.0, 2.0));
    }
    
    private class JumpCircle {

    	private Minecraft mc = Minecraft.getMinecraft();
    	
    	private Vec3 vector;
    	private int tick;
    	private int prevTick;
    	
    	public JumpCircle(Vec3 vector) {
    		this.vector = vector;
    		this.prevTick = 20;
            this.prevTick = this.tick = 20;
    	}
    	
        public double getAnimation(float pt) {
            return ((float)this.prevTick + (float)(this.tick - this.prevTick) * pt) / 20.0f;
        }

        public boolean update() {
            this.prevTick = this.tick;
            return this.tick-- <= 0;
        }

        public Vec3 pos() {
            return new Vec3(this.vector.xCoord - ((IMixinRenderManager)mc.getRenderManager()).getRenderPosX(), this.vector.yCoord - ((IMixinRenderManager)mc.getRenderManager()).getRenderPosY(), this.vector.zCoord - ((IMixinRenderManager)mc.getRenderManager()).getRenderPosZ());
        }
    }
}