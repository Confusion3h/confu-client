package me.eldodebug.soar.management.mods.impl;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventLocationSkin;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import net.minecraft.util.ResourceLocation;

public class SkinProtectMod extends Mod {

	public SkinProtectMod() {
		super(TranslateText.SKIN_PROTECT, TranslateText.SKIN_PROTECT_DESCRIPTION, ModCategory.PLAYER, "nickhider");
	}
	
	@EventTarget
	public void onLocationSkin(EventLocationSkin event) {
		
		if (event.getPlayer() == mc.thePlayer) {
			event.setCancelled(true);
			event.setSkin(new ResourceLocation("textures/entity/steve.png"));
		}
	}
}
