package me.eldodebug.soar.ui.comp.impl;

import java.awt.Color;
import java.io.File;
import java.io.IOException;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.color.AccentColor;
import me.eldodebug.soar.management.color.ColorManager;
import me.eldodebug.soar.management.color.palette.ColorPalette;
import me.eldodebug.soar.management.color.palette.ColorType;
import me.eldodebug.soar.management.file.FileManager;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.settings.impl.ImageSetting;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.LegacyIcon;
import me.eldodebug.soar.ui.comp.Comp;
import me.eldodebug.soar.utils.file.FileUtils;
import me.eldodebug.soar.utils.mouse.MouseUtils;
import net.minecraft.client.MinecraftClient;

/** 1.8.9 CompImageSelect: folder button opening a native PNG picker; the image is copied to glide/cache/custom-image. */
public class CompImageSelect extends Comp {

	private final ImageSetting imageSetting;
	private volatile boolean picking;

	public CompImageSelect(ImageSetting imageSetting) {
		super(0, 0);
		this.imageSetting = imageSetting;
	}

	@Override
	public void draw(int mouseX, int mouseY, float partialTicks) {
		Glide instance = Glide.getInstance();
		NanoVGManager nvg = instance.getNanoVGManager();
		ColorManager colorManager = instance.getColorManager();
		AccentColor accentColor = colorManager.getCurrentColor();
		ColorPalette palette = colorManager.getPalette();

		File image = imageSetting.getImage();
		String name = image == null ? TranslateText.NONE.getText() : image.getName();
		if (name.length() > 14) {
			name = name.substring(0, 12) + "...";
		}
		float nameWidth = nvg.getTextWidth(name, 9, Fonts.REGULAR);

		nvg.drawGradientRoundedRect(this.getX(), this.getY(), 16, 16, 4, accentColor.getColor1(), accentColor.getColor2());
		nvg.drawText(name, this.getX() - nameWidth - 5, this.getY() + 4, palette.getFontColor(ColorType.DARK), 9, Fonts.REGULAR);
		nvg.drawCenteredText(LegacyIcon.FOLDER, this.getX() + 8, this.getY() + 2.5F, Color.WHITE, 10, Fonts.LEGACYICON);
	}

	@Override
	public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		if (picking || mouseButton != 0 || !MouseUtils.isInside(mouseX, mouseY, this.getX(), this.getY(), 16, 16)) {
			return;
		}
		picking = true;
		Thread thread = new Thread(() -> {
			try {
				File image = FileUtils.selectImageFile("Select image");
				if (image == null) {
					return;
				}
				FileManager fileManager = Glide.getInstance().getFileManager();
				File cacheDir = new File(fileManager.getCacheDir(), "custom-image");
				fileManager.createDir(cacheDir);
				File copy = new File(cacheDir, image.getName());
				try {
					FileUtils.copyFile(image, copy);
				} catch (IOException e) {
					return;
				}
				MinecraftClient.getInstance().execute(() -> imageSetting.setImage(copy));
			} finally {
				picking = false;
			}
		}, "Confu image picker");
		thread.setDaemon(true);
		thread.start();
	}
}
