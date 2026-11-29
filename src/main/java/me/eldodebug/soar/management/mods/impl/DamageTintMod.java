package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventRenderDamageTint;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.utils.PlayerUtils;
import me.eldodebug.soar.utils.animation.simple.SimpleAnimation;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class DamageTintMod extends Mod {

	private ResourceLocation shape = new ResourceLocation("soar/shape.png");
    private SimpleAnimation animation = new SimpleAnimation(0.0F);
    
    private NumberSetting healthSetting = new NumberSetting(TranslateText.HEALTH, this, 10, 5, 16, true);
    
	public DamageTintMod() {
		super(TranslateText.DAMAGE_TINT, TranslateText.DAMAGE_TINT_DESCRIPTION, ModCategory.RENDER);
	}
	
	@EventTarget
	public void onRenderDamageTint(EventRenderDamageTint event) {
		if (mc.thePlayer == null || mc.playerController == null) {
			return;
		}
		
		float threshold = healthSetting.getValueFloat();

		ScaledResolution sr = new ScaledResolution(mc);
		
		if(PlayerUtils.isCreative() || mc.thePlayer.isSpectator()) {
			return;
		}
		
		animation.setAnimation(mc.thePlayer.getHealth() <= threshold ? 1.0F : 0.0F, 10);
		
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_ENABLE_BIT);
        try {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL14.glBlendFuncSeparate(GL11.GL_ZERO, GL11.GL_ONE_MINUS_SRC_COLOR, GL11.GL_ONE, GL11.GL_ZERO);
            float intensity = animation.getValue();
            GL11.glColor4f(0, intensity, intensity, intensity);
            mc.getTextureManager().bindTexture(shape);
            Tessellator tes = Tessellator.getInstance();
            WorldRenderer wr = tes.getWorldRenderer();

            wr.begin(7, DefaultVertexFormats.POSITION_TEX);
            wr.pos(0.0D, sr.getScaledHeight_double(), -90.0D).tex(0.0D, 1.0D).endVertex();
            wr.pos(sr.getScaledWidth_double(), sr.getScaledHeight_double(), -90.0D).tex(1.0D, 1.0D).endVertex();
            wr.pos(sr.getScaledWidth_double(), 0.0D, -90.0D).tex(1.0D, 0.0D).endVertex();
            wr.pos(0.0D, 0.0D, -90.0D).tex(0.0D, 0.0D).endVertex();
            tes.draw();
        } finally {
            GlStateManager.bindTexture(previousTexture);
            GL11.glPopAttrib();
        }
	}
}
