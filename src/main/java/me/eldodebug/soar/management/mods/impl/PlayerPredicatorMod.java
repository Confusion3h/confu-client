package me.eldodebug.soar.management.mods.impl;

import java.awt.Color;

import org.lwjgl.opengl.GL11;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.injection.interfaces.IMixinS14PacketEntity;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventReceivePacket;
import me.eldodebug.soar.management.event.impl.EventRender3D;
import me.eldodebug.soar.management.event.impl.EventUpdate;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.utils.ColorUtils;
import me.eldodebug.soar.utils.Render3DUtils;
import me.eldodebug.soar.utils.ServerUtils;
import me.eldodebug.soar.utils.TargetUtils;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;

public class PlayerPredicatorMod extends Mod {

	private Position realTargetPosition;
	private AbstractClientPlayer target;
	
	public PlayerPredicatorMod() {
		super(TranslateText.PLAYER_PREDICATOR, TranslateText.PLAYER_PREDICATOR_DESCRIPTION, ModCategory.WORLD, "", true);
	}

	@EventTarget
	public void onUpdate(EventUpdate event) {
		AbstractClientPlayer selected = TargetUtils.getTarget();
		if (selected != target) {
			target = selected;
			realTargetPosition = target == null ? null : new Position(target.posX, target.posY, target.posZ);
		}
	}

	@EventTarget
	public void onReceivePacket(EventReceivePacket event) {
		Packet<?> packet = event.getPacket();
		if (!(packet instanceof S14PacketEntity) && !(packet instanceof S18PacketEntityTeleport)) {
			return;
		}
		NetworkManager connection = event.getConnection();
		mc.addScheduledTask(() -> {
			NetHandlerPlayClient handler = mc.getNetHandler();
			if (!isToggled() || target == null || handler == null || handler.getNetworkManager() != connection
					|| target.worldObj != mc.theWorld) {
				return;
			}
			if (packet instanceof S14PacketEntity) {
				IMixinS14PacketEntity move = (IMixinS14PacketEntity) packet;
				if (move.getEntityId() == target.getEntityId()) {
					realTargetPosition.x += move.getPosX() / 32D;
					realTargetPosition.y += move.getPosY() / 32D;
					realTargetPosition.z += move.getPosZ() / 32D;
				}
			} else {
				S18PacketEntityTeleport teleport = (S18PacketEntityTeleport) packet;
				if (teleport.getEntityId() == target.getEntityId()) {
					realTargetPosition = new Position(teleport.getX() / 32D, teleport.getY() / 32D, teleport.getZ() / 32D);
				}
			}
		});
	}

	@EventTarget
	public void onRender3D(EventRender3D event) {
		if (target == null || mc.thePlayer == null || target.worldObj != mc.theWorld || ServerUtils.isHypixel()
				|| realTargetPosition.squareDistanceTo(target.posX, target.posY, target.posZ) <= 0.00001) {
			return;
		}

		Color color = Glide.getInstance().getColorManager().getCurrentColor().getInterpolateColor(0);
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		try {
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glDisable(GL11.GL_TEXTURE_2D);
			GL11.glDisable(GL11.GL_LIGHTING);
			GL11.glDepthMask(false);
			ColorUtils.setRawColor(color, 80 / 255f);
			Render3DUtils.drawBoundingBox(mc.thePlayer.getEntityBoundingBox()
					.offset(-mc.thePlayer.posX, -mc.thePlayer.posY, -mc.thePlayer.posZ)
					.offset(realTargetPosition.x, realTargetPosition.y, realTargetPosition.z).expand(0.14, 0.14, 0.14));
		} finally {
			GL11.glPopAttrib();
		}
	}

	@Override
	public void onDisable() {
		target = null;
		realTargetPosition = null;
		super.onDisable();
	}

	private class Position {
		
		private double x, y, z;
		
		private Position(double x, double y, double z) {
			this.x = x;
			this.y = y;
			this.z = z;
		}
		
		private double squareDistanceTo(double x, double y, double z) {
	    	
	        double d0 = x - this.x;
	        double d1 = y - this.y;
	        double d2 = z - this.z;
	        
	        return d0 * d0 + d1 * d1 + d2 * d2;
	    }
	}
}
