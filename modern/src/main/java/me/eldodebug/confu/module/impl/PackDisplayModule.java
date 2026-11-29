package me.eldodebug.confu.module.impl;

import java.io.InputStream;

import me.eldodebug.confu.hud.NvgHudModule;
import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.setting.BooleanSetting;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackProfile;

/** 1.8.9 PackDisplayMod: icon and name of the top enabled resource pack. */
public final class PackDisplayModule extends NvgHudModule {

	private final BooleanSetting compact = bool("compact", "tt:COMPACT", false);

	private String iconFor;
	private NativeImageBackedTexture icon;

	public PackDisplayModule() {
		super("pack_display", Category.HUD, "tt:PACK_DISPLAY", "tt:PACK_DISPLAY_DESCRIPTION", 0.5F, 0.30F);
	}

	@Override
	protected void drawNanoVG() {
		String name = "Default";
		ResourcePackProfile top = null;
		if (mc.getResourcePackManager() != null) {
			for (ResourcePackProfile profile : mc.getResourcePackManager().getEnabledProfiles()) {
				if (!"vanilla".equals(profile.getName()) && !"fabric".equals(profile.getName())) {
					name = profile.getDisplayName().getString();
					top = profile;
				}
			}
		}
		name = name.replaceAll("\u00a7.", "").replace(".zip", "");
		int texture = iconTexture(top);

		boolean compactMode = compact.enabled();
		float stringWidth = this.getTextWidth(name, 9, getHudFont(1));
		int imgSize = compactMode ? 12 : 30;
		float imgX = compactMode ? 5F : 4.5F;
		float imgY = compactMode ? 3F : 4.5F;
		float textX = compactMode ? 20.5F : 38F;
		float textY = compactMode ? 5.5F : 7F;
		int w = (int) ((compactMode ? 24 : 44) + stringWidth);
		int h = compactMode ? 18 : 39;

		this.drawBackground(w, h);
		if (texture != 0) {
			nvg().drawRoundedImage(texture, getX() + imgX * getScale(), getY() + imgY * getScale(), imgSize * getScale(),
					imgSize * getScale(), (compactMode ? 2 : 4) * getScale(), 1F);
		}
		this.drawText(name, textX, textY, 9, getHudFont(1));
		this.setWidth(w);
		this.setHeight(h);
	}

	/** Loads pack.png of the given profile (or the vanilla pack) once per selection change. */
	private int iconTexture(ResourcePackProfile profile) {
		String key = profile == null ? "vanilla" : profile.getName();
		if (!key.equals(iconFor)) {
			iconFor = key;
			if (icon != null) {
				icon.close();
				icon = null;
			}
			try (ResourcePack pack = profile == null ? null : profile.createResourcePack()) {
				ResourcePack source = pack != null ? pack : mc.getDefaultResourcePack();
				InputSupplier<InputStream> supplier = source.openRoot("pack.png");
				if (supplier != null) {
					try (InputStream in = supplier.get()) {
						icon = new NativeImageBackedTexture(NativeImage.read(in));
					}
				}
			} catch (Exception ignored) {
				icon = null;
			}
		}
		return icon == null ? 0 : icon.getGlId();
	}
}
