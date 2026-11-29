package me.eldodebug.confu.module.impl;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Objects;

import javax.imageio.ImageIO;

import me.eldodebug.confu.hud.NvgHudModule;
import me.eldodebug.confu.module.Category;
import me.eldodebug.confu.module.setting.BooleanSetting;
import me.eldodebug.confu.module.setting.FileSetting;
import me.eldodebug.confu.module.setting.NumberSetting;

/** 1.8.9 ImageDisplayMod: shows a picked PNG on the HUD (radius, alpha, shadow); large images are scaled down. */
public final class ImageDisplayModule extends NvgHudModule {

	private final NumberSetting radius = number("radius", "tt:RADIUS", 6, 2, 64, 1);
	private final NumberSetting alpha = number("alpha", "tt:ALPHA", 1.0, 0.0, 1.0, 0.01);
	private final BooleanSetting shadow = bool("shadow", "tt:SHADOW", false);
	private final FileSetting image = file("image", "tt:IMAGE");

	private File loadedFile;
	private int imageWidth, imageHeight;

	public ImageDisplayModule() {
		super("image_display", Category.HUD, "tt:IMAGE_DISPLAY", "tt:IMAGE_DISPLAY_DESCRIPTION", 0.80F, 0.50F);
	}

	private void refresh() {
		File selected = image.file();
		if (Objects.equals(selected, loadedFile)) {
			return;
		}
		loadedFile = selected;
		imageWidth = imageHeight = 0;
		if (selected == null || !selected.isFile()) {
			return;
		}
		try {
			BufferedImage read = ImageIO.read(selected);
			if (read != null) {
				imageWidth = read.getWidth();
				imageHeight = read.getHeight();
			}
		} catch (Exception ignored) {
			// Missing or unreadable images have no HUD contents, like 1.8.9.
		}
	}

	@Override
	protected void drawNanoVG() {
		refresh();
		if (imageWidth <= 0 || imageHeight <= 0) {
			if (isEditing()) {
				drawBackground(100, 60);
				drawCenteredText("Image", 50, 26, 9, getHudFont(1));
				setWidth(100);
				setHeight(60);
			} else {
				setWidth(0);
				setHeight(0);
			}
			return;
		}
		int width = imageWidth;
		int height = imageHeight;
		if (width > 500 || height > 500) {
			if (width < 1000 || height < 1000) {
				width /= 2;
				height /= 2;
			}
			if (width > 1000 || height > 1000) {
				width /= 3;
				height /= 3;
			}
		}
		if (shadow.enabled()) {
			drawShadow(0, 0, width, height, radius.getFloat());
		}
		drawRoundedImage(loadedFile, 0, 0, width, height, radius.getFloat(), alpha.getFloat());
		setWidth(width);
		setHeight(height);
	}
}
