package me.eldodebug.soar.management.mods.impl;

import java.awt.Color;

import org.lwjgl.opengl.GL11;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventRender3D;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.utils.ColorUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public class ReachCirclesMod extends Mod {

	private final NumberSetting lineWidthSetting = new NumberSetting(TranslateText.LINE_WIDTH, this, 2, 1, 5, true);

	public ReachCirclesMod() {
		super(TranslateText.REACH_CIRCLES, TranslateText.REACH_CIRCLES_DESCRIPTION, ModCategory.PLAYER);
	}

	@EventTarget
	public void onRender3D(EventRender3D event) {
		if (mc.theWorld == null || mc.thePlayer == null || mc.playerController == null) {
			return;
		}
		Color color = Glide.getInstance().getColorManager().getCurrentColor().getInterpolateColor();
		double radius = mc.playerController.isInCreativeMode() ? 4.7 : 3.4;

		// Keep the state changes in raw GL so they do not change GlStateManager's cached state.
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
				| GL11.GL_CURRENT_BIT | GL11.GL_LINE_BIT);
		try {
			GL11.glDisable(GL11.GL_TEXTURE_2D);
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glDisable(GL11.GL_DEPTH_TEST);
			GL11.glEnable(GL11.GL_LINE_SMOOTH);
			GL11.glDepthMask(false);
			GL11.glLineWidth(lineWidthSetting.getValueFloat());
			ColorUtils.setRawColor(color, 0.4f);

			for (Entity entity : mc.theWorld.loadedEntityList) {
				if (entity instanceof EntityPlayer && entity != mc.thePlayer && !entity.isInvisible()
						&& !entity.isSneaking() && ((EntityPlayer) entity).canEntityBeSeen(mc.thePlayer)) {
					double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * event.getPartialTicks() - mc.getRenderManager().viewerPosX;
					double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * event.getPartialTicks() - mc.getRenderManager().viewerPosY;
					double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * event.getPartialTicks() - mc.getRenderManager().viewerPosZ;
					GL11.glBegin(GL11.GL_LINE_LOOP);
					for (int i = 0; i < 45; i++) {
						double angle = i * 2 * Math.PI / 45;
						GL11.glVertex3d(x + radius * Math.cos(angle), y, z + radius * Math.sin(angle));
					}
					GL11.glEnd();
				}
			}
		} finally {
			GL11.glPopAttrib();
		}
	}
}
