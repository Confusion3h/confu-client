package me.eldodebug.soar.management.mods.impl;

import java.util.ArrayList;
import java.util.Arrays;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventAttackEntity;
import me.eldodebug.soar.management.event.impl.EventEntityDeath;
import me.eldodebug.soar.management.event.impl.EventLeaveServer;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.mods.settings.impl.ComboSetting;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.management.mods.settings.impl.combo.Option;
import net.minecraft.block.Block;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;

public class KillEffectsMod extends Mod {

	private EntityLivingBase target;

    private BooleanSetting soundSetting = new BooleanSetting(TranslateText.SOUND, this, true);
    private ComboSetting effectSetting = new ComboSetting(TranslateText.EFFECT, this, TranslateText.BLOOD, new ArrayList<Option>(Arrays.asList(
    		new Option(TranslateText.LIGHTING), new Option(TranslateText.FLAMES), new Option(TranslateText.CLOUD), new Option(TranslateText.BLOOD))));

    private NumberSetting multiplierSetting = new NumberSetting(TranslateText.MULTIPLIER, this, 1, 1, 10, true);

	public KillEffectsMod() {
		super(TranslateText.KILL_EFFECTS, TranslateText.KILL_EFFECTS_DESCRIPTION, ModCategory.RENDER);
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

		TranslateText effect = effectSetting.getOption().getTranslate();
		switch (effect) {
			case LIGHTING:
				// A client-only visual bolt. Its vanilla update would play thunder regardless of Sound.
				mc.theWorld.addWeatherEffect(new EntityLightningBolt(mc.theWorld, dead.posX, dead.posY, dead.posZ) {
					@Override
					public void onUpdate() {
						if (ticksExisted >= 3) {
							setDead();
						}
					}
				});
				playSound(dead, "ambient.weather.thunder", 1.0F, 1.0F);
				break;
			case FLAMES:
				emitParticles(dead, EnumParticleTypes.FLAME);
				playSound(dead, "item.fireCharge.use", 1.0F, 1.0F);
				break;
			case CLOUD:
				emitParticles(dead, EnumParticleTypes.CLOUD);
				playSound(dead, "fireworks.twinkle", 1.0F, 1.0F);
				break;
			case BLOOD:
				for (int i = 0; i < 50; i++) {
					mc.theWorld.spawnParticle(EnumParticleTypes.BLOCK_CRACK, dead.posX, dead.posY + dead.height - 0.75,
							dead.posZ, 0, 0, 0, Block.getStateId(Blocks.redstone_block.getDefaultState()));
				}
				playSound(dead, "dig.stone", 4.0F, 1.2F);
				break;
		}
	}

	private void emitParticles(EntityLivingBase entity, EnumParticleTypes type) {
		for (int i = 0; i < multiplierSetting.getValueInt(); i++) {
			mc.effectRenderer.emitParticleAtEntity(entity, type);
		}
	}

	private void playSound(EntityLivingBase entity, String name, float volume, float pitch) {
		if (soundSetting.isToggled()) {
			mc.getSoundHandler().playSound(new PositionedSoundRecord(new ResourceLocation(name), volume, pitch,
					(float) entity.posX, (float) entity.posY, (float) entity.posZ));
		}
	}
}
