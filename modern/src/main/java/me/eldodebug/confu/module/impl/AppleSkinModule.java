package me.eldodebug.confu.module.impl;

import com.mojang.blaze3d.systems.RenderSystem;
import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

import java.text.DecimalFormat;
import java.util.Arrays;

/** 1.8.9 AppleSkinMod: saturation outlines and a flashing held-food preview. */
public final class AppleSkinModule extends Module {

	private static final Identifier ICONS = new Identifier("textures/gui/icons.png");
	private static final DecimalFormat NUMBER = new DecimalFormat("0.##");
	private final int[] iconY = new int[10];
	private ClientPlayerEntity player;
	private Vec3d lastPosition;
	private boolean onGround;
	private int lastFood;
	private float lastSaturation;
	private float exhaustion;

	public AppleSkinModule() {
		super("apple_skin", Category.PLAYER, "tt:APPLE_SKIN", "tt:APPLE_SKIN_DESCRIPTION");
		ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
			FoodComponent food = stack.getItem().getFoodComponent();
			if (isEnabled() && food != null) {
				lines.add(Text.literal("Hunger: " + food.getHunger()).formatted(Formatting.GOLD));
				lines.add(Text.literal("Saturation: " + NUMBER.format(saturation(food))).formatted(Formatting.YELLOW));
			}
		});
	}

	private static float saturation(FoodComponent food) {
		return food.getHunger() * food.getSaturationModifier() * 2F;
	}

	@Override
	protected void onDisable() {
		player = null;
		lastPosition = null;
		exhaustion = 0;
	}

	@Override
	public void onTick() {
		if (mc.player == null) {
			onDisable();
			return;
		}
		ClientPlayerEntity current = mc.player;
		var hunger = current.getHungerManager();
		int food = hunger.getFoodLevel();
		float saturation = hunger.getSaturationLevel();
		Vec3d position = current.getPos();
		boolean grounded = current.isOnGround();
		if (player != current || food != lastFood || saturation != lastSaturation) {
			exhaustion = 0F;
		} else if (!current.isCreative() && !current.isSpectator()) {
			// Vanilla transmits food and saturation. Estimate exhaustion from visible activities.
			double distance = Math.sqrt(position.squaredDistanceTo(lastPosition));
			if (distance <= 2 && (current.isSwimming() || current.isSprinting() && grounded)) {
				exhaustion += (float) distance * (current.isSwimming() ? 0.01F : 0.1F);
			}
			if (onGround && !grounded && current.getVelocity().y > 0.1 && !current.hasVehicle()) {
				exhaustion += current.isSprinting() ? 0.2F : 0.05F;
			}
			var effect = current.getStatusEffect(StatusEffects.HUNGER);
			if (effect != null) {
				exhaustion += 0.005F * (effect.getAmplifier() + 1);
			}
			exhaustion = Math.min(4F, exhaustion);
		}
		player = current;
		lastPosition = position;
		lastFood = food;
		lastSaturation = saturation;
		onGround = grounded;
	}

	public void beginHungerBar() {
		Arrays.fill(iconY, Integer.MIN_VALUE);
	}

	public void recordHungerIcon(int x, int y, int right) {
		int slot = (right - 9 - x) / 8;
		if (slot >= 0 && slot < iconY.length) {
			iconY[slot] = y;
		}
	}

	public void drawHungerBar(DrawContext context, int right, int ticks) {
		if (mc.player == null || mc.getCameraEntity() != mc.player || iconY[0] == Integer.MIN_VALUE) {
			return;
		}
		var hunger = mc.player.getHungerManager();
		int food = hunger.getFoodLevel();
		float saturation = hunger.getSaturationLevel();
		int top = context.getScaledWindowHeight() - 39;
		if (exhaustion > 0F) {
			context.fill(right - 81, top + 9, right - 81 + Math.round(81 * exhaustion / 4F), top + 10, 0xBFFFFFFF);
		}

		ItemStack held = mc.player.getMainHandStack();
		if (!held.isFood()) {
			held = mc.player.getOffHandStack();
		}
		FoodComponent component = held.getItem().getFoodComponent();
		int restored = component == null ? food : Math.min(20, food + component.getHunger());
		float fedSaturation = component == null ? saturation : Math.min(restored, saturation + saturation(component));
		int phase = Math.floorMod(ticks, 32);
		float flash = Math.max(0F, Math.min(1F, (Math.min(phase, 32 - phase) - 4) / 8F));
		boolean hungerEffect = mc.player.hasStatusEffect(StatusEffects.HUNGER);
		boolean rotten = held.isOf(Items.ROTTEN_FLESH) || held.isOf(Items.PUFFERFISH)
				|| held.isOf(Items.SPIDER_EYE) || held.isOf(Items.POISONOUS_POTATO) || held.isOf(Items.CHICKEN);
		boolean blending = GL11.glIsEnabled(GL11.GL_BLEND);
		float[] color = RenderSystem.getShaderColor().clone();
		RenderSystem.enableBlend();
		try {
			for (int slot = 0; slot < iconY.length; slot++) {
				int x = right - slot * 8 - 9;
				int y = iconY[slot];
				if (y == Integer.MIN_VALUE) {
					continue;
				}
				if (slot * 2 < saturation) {
					drawSaturation(context, x, y, slot, saturation, food, hungerEffect, 1F);
				}
				if (slot * 2 + 1 >= food && slot * 2 < restored && flash > 0F) {
					RenderSystem.setShaderColor(1F, 1F, 1F, flash);
					context.drawTexture(ICONS, x, y, (rotten ? 88 : 52) + (slot * 2 + 1 == restored ? 9 : 0), 27, 9, 9);
				}
				if (slot * 2 < fedSaturation && slot * 2 + 2 > saturation && fedSaturation > saturation && flash > 0F) {
					drawSaturation(context, x, y, slot, fedSaturation, restored, rotten || hungerEffect, flash);
				}
			}
		} finally {
			RenderSystem.setShaderColor(color[0], color[1], color[2], color[3]);
			if (!blending) {
				RenderSystem.disableBlend();
			}
		}
	}

	private static void drawSaturation(DrawContext context, int x, int y, int slot, float saturation, int food,
			boolean hungerEffect, float alpha) {
		int half = saturation < slot * 2 + 2 ? 4 : 0;
		RenderSystem.setShaderColor(0.75F, 0.65F, 0F, alpha);
		context.drawTexture(ICONS, x + half, y, 25 + half, 27, 9 - half, 9);
		if (slot * 2 < food) {
			RenderSystem.setShaderColor(1F, 1F, 1F, alpha);
			context.drawTexture(ICONS, x, y, (hungerEffect ? 88 : 52) + (slot * 2 + 1 == food ? 9 : 0), 27, 9, 9);
		}
	}
}
