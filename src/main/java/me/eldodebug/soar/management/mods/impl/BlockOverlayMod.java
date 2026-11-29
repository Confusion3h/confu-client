package me.eldodebug.soar.management.mods.impl;

import java.awt.Color;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.color.AccentColor;
import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventBlockHighlightRender;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.mods.settings.impl.ColorSetting;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.utils.ColorUtils;
import me.eldodebug.soar.utils.Render3DUtils;
import me.eldodebug.soar.utils.TimerUtils;
import me.eldodebug.soar.utils.animation.simple.SimpleAnimation;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.WorldSettings;

public class BlockOverlayMod extends Mod {

	protected AxisAlignedBB currentBB;
    protected AxisAlignedBB slideBB;
    protected TimerUtils timer = new TimerUtils();
    
    private SimpleAnimation[] simpleAnimation = {new SimpleAnimation(0.0F), new SimpleAnimation(0.0F), new SimpleAnimation(0.0F), new SimpleAnimation(0.0F), new SimpleAnimation(0.0F), new SimpleAnimation(0.0F)};
    
    private BooleanSetting animationSetting = new BooleanSetting(TranslateText.ANIMATION, this, false);
    private BooleanSetting fillSetting = new BooleanSetting(TranslateText.FILL, this, true);
    private BooleanSetting outlineSetting = new BooleanSetting(TranslateText.OUTLINE, this, true);
    
    private NumberSetting fillAlphaSetting = new NumberSetting(TranslateText.FILL_ALPHA, this, 0.15, 0, 1.0, false);
    private NumberSetting outlineAlphaSetting = new NumberSetting(TranslateText.OUTLINE_ALPHA, this, 0.15, 0, 1.0, false);
    
    private NumberSetting outlineWidthSetting = new NumberSetting(TranslateText.OUTLINE_WIDTH, this, 4, 1, 10, false);
    
    private BooleanSetting depthSetting = new BooleanSetting(TranslateText.DEPTH, this, false);
    private BooleanSetting customColorSetting = new BooleanSetting(TranslateText.CUSTOM_COLOR, this, false);
    private ColorSetting fillColorSetting = new ColorSetting(TranslateText.FILL_COLOR, this, Color.RED, false);
    private ColorSetting outlineColorSetting = new ColorSetting(TranslateText.OUTLINE_COLOR, this, Color.RED, false);
    
	public BlockOverlayMod() {
		super(TranslateText.BLOCK_OVERLAY, TranslateText.BLOCK_OVERLAY_DESCRIPTION, ModCategory.RENDER, "blockoutline");
	}
	
	@EventTarget
	public void onBlockHighlightRender(EventBlockHighlightRender event) {
		
		AccentColor currentColor = Glide.getInstance().getColorManager().getCurrentColor();
		
		event.setCancelled(true);
		
		if (mc.theWorld == null || event.getObjectMouseOver() == null || !canRender(event.getObjectMouseOver())) {
			return;
		}
		
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
				| GL11.GL_CURRENT_BIT | GL11.GL_LINE_BIT);
		try {
			GL11.glEnable(GL11.GL_BLEND);
			GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
			if (depthSetting.isToggled()) {
				GL11.glDisable(GL11.GL_DEPTH_TEST);
			}
			GL11.glDisable(GL11.GL_TEXTURE_2D);
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glDepthMask(false);
			BlockPos blockpos = event.getObjectMouseOver().getBlockPos();
			Block block = mc.theWorld.getBlockState(blockpos).getBlock();

			if(block.getMaterial() != Material.air && mc.theWorld.getWorldBorder().contains(blockpos)) {

				block.setBlockBoundsBasedOnState(mc.theWorld, blockpos);

				double x = mc.getRenderViewEntity().lastTickPosX
						+ (mc.getRenderViewEntity().posX - mc.getRenderViewEntity().lastTickPosX) * (double) event.getPartialTicks();
				double y = mc.getRenderViewEntity().lastTickPosY
						+ (mc.getRenderViewEntity().posY - mc.getRenderViewEntity().lastTickPosY) * (double) event.getPartialTicks();
				double z = mc.getRenderViewEntity().lastTickPosZ
						+ (mc.getRenderViewEntity().posZ - mc.getRenderViewEntity().lastTickPosZ) * (double) event.getPartialTicks();

				AxisAlignedBB selectedBox = block.getSelectedBoundingBox(mc.theWorld, blockpos);
				if (selectedBox == null) {
					return;
				}

				if(animationSetting.isToggled()) {

		            if (!selectedBox.equals(currentBB)) {
		                slideBB = currentBB;
		                currentBB = selectedBox;
		            }

		            AxisAlignedBB slide;

		            if((slide = slideBB) != null) {

					simpleAnimation[0].setAnimation((float) (slide.minX + (selectedBox.minX - slide.minX)), 24);
					simpleAnimation[1].setAnimation((float) (slide.minY + (selectedBox.minY - slide.minY)), 24);
					simpleAnimation[2].setAnimation((float) (slide.minZ + (selectedBox.minZ - slide.minZ)), 24);
					simpleAnimation[3].setAnimation((float) (slide.maxX + (selectedBox.maxX - slide.maxX)), 24);
					simpleAnimation[4].setAnimation((float) (slide.maxY + (selectedBox.maxY - slide.maxY)), 24);
					simpleAnimation[5].setAnimation((float) (slide.maxZ + (selectedBox.maxZ - slide.maxZ)), 24);

		                AxisAlignedBB renderBB = new AxisAlignedBB(
		                    simpleAnimation[0].getValue() - 0.01,
		                    simpleAnimation[1].getValue() - 0.01,
		                    simpleAnimation[2].getValue() - 0.01,
		                    simpleAnimation[3].getValue() + 0.01,
		                    simpleAnimation[4].getValue() + 0.01,
		                    simpleAnimation[5].getValue() + 0.01
		                );

						if(fillSetting.isToggled()) {
							ColorUtils.setRawColor(customColorSetting.isToggled() ? fillColorSetting.getColor() : currentColor.getInterpolateColor(), fillAlphaSetting.getValueFloat());
							Render3DUtils.drawFillBox(interpolateAxis(renderBB));
						}

						if(outlineSetting.isToggled()) {
							ColorUtils.setRawColor(customColorSetting.isToggled() ? outlineColorSetting.getColor() : currentColor.getInterpolateColor(), outlineAlphaSetting.getValueFloat());
							GL11.glLineWidth(outlineWidthSetting.getValueFloat());
							RenderGlobal.drawSelectionBoundingBox(interpolateAxis(renderBB));
						}
		            }
				}else {

					selectedBox = selectedBox.expand(0.0020000000949949026D, 0.0020000000949949026D, 0.0020000000949949026D).offset(-x, -y, -z);

					if(fillSetting.isToggled()) {
						ColorUtils.setRawColor(customColorSetting.isToggled() ? fillColorSetting.getColor() : currentColor.getInterpolateColor(), fillAlphaSetting.getValueFloat());
						Render3DUtils.drawFillBox(selectedBox);
					}

					if(outlineSetting.isToggled()) {
						ColorUtils.setRawColor(customColorSetting.isToggled() ? outlineColorSetting.getColor() : currentColor.getInterpolateColor(), outlineAlphaSetting.getValueFloat());
						GL11.glLineWidth(outlineWidthSetting.getValueFloat());
						RenderGlobal.drawSelectionBoundingBox(selectedBox);
					}
				}
			}
		} finally {
			GL11.glPopAttrib();
		}
	}
	
	private boolean canRender(MovingObjectPosition movingObjectPositionIn) {
		
		Entity entity = mc.getRenderViewEntity();
		boolean result = entity instanceof EntityPlayer && !mc.gameSettings.hideGUI;

		if(result && !((EntityPlayer)entity).capabilities.allowEdit) {
			ItemStack itemstack = ((EntityPlayer)entity).getCurrentEquippedItem();

			if(mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
				BlockPos selectedBlock = mc.objectMouseOver.getBlockPos();
				Block block = mc.theWorld.getBlockState(selectedBlock).getBlock();

				if(mc.playerController.getCurrentGameType() == WorldSettings.GameType.SPECTATOR) {
					result = block.hasTileEntity() && mc.theWorld.getTileEntity(selectedBlock) instanceof IInventory;
				}
				else {
					result = itemstack != null && (itemstack.canDestroy(block) || itemstack.canPlaceOn(block));
				}
			}
		}

		result = result && movingObjectPositionIn.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;

		return result;
	}
	
    public AxisAlignedBB interpolateAxis(AxisAlignedBB bb) {
        return new AxisAlignedBB(
                bb.minX - mc.getRenderManager().viewerPosX,
                bb.minY - mc.getRenderManager().viewerPosY,
                bb.minZ - mc.getRenderManager().viewerPosZ,
                bb.maxX - mc.getRenderManager().viewerPosX,
                bb.maxY - mc.getRenderManager().viewerPosY,
                bb.maxZ - mc.getRenderManager().viewerPosZ);
    }
}
