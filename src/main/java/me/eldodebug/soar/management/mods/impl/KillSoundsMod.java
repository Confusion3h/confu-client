package me.eldodebug.soar.management.mods.impl;

import java.io.File;
import java.util.Objects;

import me.eldodebug.soar.logger.GlideLogger;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventAttackEntity;
import me.eldodebug.soar.management.event.impl.EventEntityDeath;
import me.eldodebug.soar.management.event.impl.EventLeaveServer;
import me.eldodebug.soar.management.event.impl.EventTick;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.management.mods.settings.impl.SoundSetting;
import me.eldodebug.soar.utils.Sound;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class KillSoundsMod extends Mod {

	private EntityLivingBase target;
	
	private File prevCustomSound;
	
	private Sound oofSound = new Sound();
	private Sound customSound = new Sound();
	
	private NumberSetting volumeSetting = new NumberSetting(TranslateText.VOLUME, this, 0.5, 0.0, 1.0, false);
	private BooleanSetting customSoundSetting = new BooleanSetting(TranslateText.CUSTOM_SOUND, this, false);
	private SoundSetting soundSetting = new SoundSetting(TranslateText.SOUND, this);
	
	public KillSoundsMod() {
		super(TranslateText.KILL_SOUNDS, TranslateText.KILL_SOUNDS_DESCRIPTION, ModCategory.OTHER);
	}

	@EventTarget
	public void onTick(EventTick event) {
		
		File selected = customSoundSetting.isToggled() ? soundSetting.getSound() : null;
		if (!Objects.equals(prevCustomSound, selected)) {
			prevCustomSound = selected;
			customSound.close();
			if (selected != null) {
				try {
					customSound.loadClip(selected);
				} catch (Exception e) {
					GlideLogger.warn("Could not load custom kill sound: " + e);
				}
			}
		}
		float volume = volumeSetting.getValueFloat();
		customSound.setVolume(volume);
		oofSound.setVolume(volume);
	}
	
	@EventTarget
	public void onAttackEntity(EventAttackEntity event) {
		if (event.getEntity() instanceof EntityLivingBase && event.getEntity().isEntityAlive()) {
			target = (EntityLivingBase) event.getEntity();
		}
	}

	@EventTarget
	public void onLeaveServer(EventLeaveServer event) {
		target = null;
	}

	@Override
	public void onDisable() {
		target = null;
		prevCustomSound = null;
		customSound.close();
		oofSound.close();
		super.onDisable();
	}

	@EventTarget
	public void onEntityDeath(EventEntityDeath event) {
		EntityLivingBase dead = event.getEntity();
		if (dead != target) {
			return;
		}
		target = null;
		if (mc.thePlayer == null || mc.theWorld == null || mc.thePlayer.getDistanceSqToEntity(dead) >= 100) {
			return;
		}

		if (customSoundSetting.isToggled()) {
			customSound.play();
		} else {
			oofSound.play();
		}
	}

	@Override
	public void onEnable() {
		super.onEnable();
		try {
			oofSound.loadClip(new ResourceLocation("soar/audio/oof.wav"));
		} catch (Exception e) {}
	}
}
