package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.NumberSetting;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;

/** 1.8.9 FovModifierMod: scales sprint/bow/speed/slowness FOV effects. */
public final class FovModifierModule extends Module {

	private final NumberSetting sprinting = number("sprinting", "tt:SPRINTING", 1, -5, 5, 0.1);
	private final NumberSetting bow = number("bow", "tt:BOW", 1, -5, 5, 0.1);
	private final NumberSetting speed = number("speed", "tt:SPEED", 1, -5, 5, 0.1);
	private final NumberSetting slowness = number("slowness", "tt:SLOWNESS", 1, -5, 5, 0.1);

	public FovModifierModule() {
		super("fov_modifier", Category.PLAYER, "tt:FOV_MODIFIER", "tt:FOV_MODIFIER_DESCRIPTION");
	}

	public float fovScale(AbstractClientPlayerEntity player) {
		float base = player.getAbilities().flying ? 1.1F : 1F;
		if (player.isSprinting()) {
			base += 0.15F * sprinting.getFloat();
		}
		if (player.isUsingItem() && player.getActiveItem().isOf(Items.BOW)) {
			int duration = Math.min(player.getItemUseTime(), 20);
			float draw = duration / 20F;
			base -= 0.15F * draw * draw * bow.getFloat();
		}
		if (player.hasStatusEffect(StatusEffects.SPEED)) {
			int amp = player.getStatusEffect(StatusEffects.SPEED).getAmplifier() + 1;
			base += 0.1F * amp * speed.getFloat();
		}
		if (player.hasStatusEffect(StatusEffects.SLOWNESS)) {
			int amp = player.getStatusEffect(StatusEffects.SLOWNESS).getAmplifier() + 1;
			base += -0.075F * amp * slowness.getFloat();
		}
		return Math.max(0.05F, base);
	}
}
