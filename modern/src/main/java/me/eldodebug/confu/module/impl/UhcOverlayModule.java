package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.NumberSetting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** 1.8.9 UHCOverlayMod: dropped gold ingots, nuggets, gold ore, golden apples and heads are drawn bigger. */
public final class UhcOverlayModule extends Module {

	private final NumberSetting goldIngot = number("gold_ingot", "tt:GOLD_INGOT_SCALE", 1.5, 1, 5, 0.1);
	private final NumberSetting goldNugget = number("gold_nugget", "tt:GOLD_NUGGET_SCALE", 1.5, 1, 5, 0.1);
	private final NumberSetting goldOre = number("gold_ore", "tt:GOLD_ORE_SCALE", 1.5, 1, 5, 0.1);
	private final NumberSetting goldApple = number("gold_apple", "tt:GOLD_APPLE_SCALE", 1.5, 1, 5, 0.1);
	private final NumberSetting skull = number("skull", "tt:SKULL_SCALE", 1.5, 1, 5, 0.1);

	public UhcOverlayModule() {
		super("uhc_overlay", Category.RENDER, "tt:UHC_OVERLAY", "tt:UHC_OVERLAY_DESCRIPTION");
	}

	public static UhcOverlayModule get() {
		ConfuClient client = ConfuClient.get();
		return client == null || client.modules() == null ? null : client.modules().get(UhcOverlayModule.class);
	}

	/** Scale for a dropped stack, 1 when the mod is off or the item is not a UHC item. */
	public float scaleFor(ItemStack stack) {
		if (!isEnabled() || stack == null || stack.isEmpty()) {
			return 1F;
		}
		Item item = stack.getItem();
		if (item == Items.GOLD_INGOT) return goldIngot.getFloat();
		if (item == Items.GOLD_NUGGET) return goldNugget.getFloat();
		if (item == Items.GOLD_ORE || item == Items.DEEPSLATE_GOLD_ORE || item == Items.NETHER_GOLD_ORE || item == Items.RAW_GOLD) return goldOre.getFloat();
		if (item == Items.GOLDEN_APPLE || item == Items.ENCHANTED_GOLDEN_APPLE) return goldApple.getFloat();
		if (item == Items.PLAYER_HEAD || item == Items.SKELETON_SKULL || item == Items.WITHER_SKELETON_SKULL
				|| item == Items.ZOMBIE_HEAD || item == Items.CREEPER_HEAD || item == Items.PIGLIN_HEAD || item == Items.DRAGON_HEAD) return skull.getFloat();
		return 1F;
	}
}
