package me.eldodebug.soar.gui.modmenu;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

import eu.shoroa.contrib.render.ShBlur;
import me.eldodebug.soar.gui.modmenu.category.impl.*;
import me.eldodebug.soar.management.file.FileManager;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.impl.InternalSettingsMod;
import me.eldodebug.soar.management.nanovg.font.FontManager;
import me.eldodebug.soar.management.nanovg.font.Icons;
import me.eldodebug.soar.utils.file.FileUtils;
import org.lwjgl.input.Keyboard;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.gui.GuiEditHUD;
import me.eldodebug.soar.gui.modmenu.category.Category;
import me.eldodebug.soar.management.color.AccentColor;
import me.eldodebug.soar.management.color.ColorManager;
import me.eldodebug.soar.management.color.palette.ColorPalette;
import me.eldodebug.soar.management.color.palette.ColorType;
import me.eldodebug.soar.management.event.impl.EventRenderNotification;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.LegacyIcon;
import me.eldodebug.soar.ui.comp.impl.field.CompSearchBox;
import me.eldodebug.soar.utils.MathUtils;
import me.eldodebug.soar.utils.animation.normal.Animation;
import me.eldodebug.soar.utils.animation.normal.Direction;
import me.eldodebug.soar.utils.animation.normal.easing.EaseBackIn;
import me.eldodebug.soar.utils.animation.simple.SimpleAnimation;
import me.eldodebug.soar.utils.buffer.ScreenAnimation;
import me.eldodebug.soar.utils.mouse.MouseUtils;
import me.eldodebug.soar.utils.mouse.Scroll;
import me.eldodebug.soar.utils.render.BlurUtils;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;

public class GuiModMenu extends GuiScreen {

	private Animation introAnimation;
	private int x, y, width, height;
	// Extra shrink so the 450x280 menu fits small scaled screens (e.g. auto GUI scale at 1280x720 = 426x240).
	private float menuScale = 1.0F;
	
	private ArrayList<Category> categories = new ArrayList<Category>();
	private Category currentCategory;
	
	private SimpleAnimation moveAnimation = new SimpleAnimation();
	
	private ScreenAnimation screenAnimation = new ScreenAnimation();
	
	private Scroll scroll = new Scroll();
	
	private boolean toEditHUD, canClose;
	
	private CompSearchBox searchBox = new CompSearchBox();
	
	public GuiModMenu() {
		
		categories.add(new HomeCategory(this));
		categories.add(new ModuleCategory(this));
		categories.add(new CosmeticsCategory(this));
		categories.add(new MusicCategory(this)); // only listed while Music Player is on
		categories.add(new ProfileCategory(this));
		categories.add(new ScreenshotCategory(this));
		categories.add(new SettingCategory(this));
		
		currentCategory = getCategoryByClass(HomeCategory.class);
	}
	
	@Override
	public void initGui() {
		
		ScaledResolution sr = new ScaledResolution(mc);
		
		int addX = 225;
		int addY = 140;
		
		menuScale = Math.min(1.0F, Math.min((sr.getScaledWidth() - 8) / (float) (addX * 2), (sr.getScaledHeight() - 8) / (float) (addY * 2)));
		menuScale = Math.max(0.3F, menuScale);
		
		x = (int) (sr.getScaledWidth() / menuScale / 2) - addX;
		y = (int) (sr.getScaledHeight() / menuScale / 2) - addY;
		width = addX * 2;
		height = addY * 2;
		
		introAnimation = new EaseBackIn(320, 1.0F, 2.0F);
		introAnimation.setDirection(Direction.FORWARDS);
		
		for(Category c : categories) {
			c.initGui();
		}
		
		scroll.resetAll();
		toEditHUD = false;
		canClose = true;
	}
	
	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		
		Glide instance = Glide.getInstance();
		NanoVGManager nvg = instance.getNanoVGManager();
		
		if(InternalSettingsMod.isBlurEnabled()) BlurUtils.drawBlurScreen((float) (Math.min(introAnimation.getValue(), 1) * 20) + 1F);
		int menuMouseX = toMenuX(mouseX);
		int menuMouseY = toMenuY(mouseY);
		
		screenAnimation.wrap(() -> {
			nvg.scale(0, 0, menuScale);
			nvg.drawShadow(x, y, width, height, 12);
		}, 2 - introAnimation.getValueFloat(), Math.min(introAnimation.getValueFloat(), 1));
		
		screenAnimation.wrap(() -> {
			nvg.scale(0, 0, menuScale);
			drawNanoVG(menuMouseX, menuMouseY, partialTicks);
		}, x * menuScale, y * menuScale, width * menuScale, height * menuScale, 2 - introAnimation.getValueFloat(), Math.min(introAnimation.getValueFloat(), 1), true);
		
		new EventRenderNotification().call();
		
		super.drawScreen(mouseX, mouseY, partialTicks);
	}
	
	private void drawNanoVG(int mouseX, int mouseY, float partialTicks) {
		
		Glide instance = Glide.getInstance();
		NanoVGManager nvg = instance.getNanoVGManager();
		ColorManager colorManager = instance.getColorManager();
		ColorPalette palette = colorManager.getPalette();
		AccentColor currentColor = colorManager.getCurrentColor();

		if(introAnimation.isDone(Direction.BACKWARDS)) {
			mc.displayGuiScreen(toEditHUD ? new GuiEditHUD(true) : null);
		}
		nvg.drawRoundedRect(x, y, width, height, 12, palette.getBackgroundColor(ColorType.NORMAL));

		if (InternalSettingsMod.isBlurEnabled()) {
			ShBlur.getInstance().drawBlur(() -> nvg.drawRoundedRectVarying(x, y, 32, height, 12, 0, 12, 0, palette.getBackgroundColor(ColorType.DARK)));
			Color colsidebar = palette.getBackgroundColor(ColorType.DARK);
			nvg.drawRoundedRectVarying(x, y, 32, height, 12, 0, 12, 0, new Color(colsidebar.getRed(), colsidebar.getGreen(), colsidebar.getBlue(), 210));
		} else {
			nvg.drawRoundedRectVarying(x, y, 32, height, 12, 0, 12, 0,  palette.getBackgroundColor(ColorType.DARK));
		}

		nvg.drawGradientRoundedRect(x + 5, y + 7, 22, 22, 11, currentColor.getColor1(), currentColor.getColor2());
		nvg.drawLogo(x + 7, y + 9, 18, Color.WHITE);
		if(currentCategory.isShowTitle()) {
			nvg.save();
			nvg.translate(currentCategory.getTextAnimation().getValue() * 15, 0);
			nvg.drawText(currentCategory.getName(), x + 32, y + 10, palette.getFontColor(ColorType.DARK, (int) (currentCategory.getTextAnimation().getValue() * 255)), 15, Fonts.SEMIBOLD);
			nvg.restore();
		}
		
		int offsetY = 0;
		
		if(!isListed(currentCategory)) {
			currentCategory = getCategoryByClass(HomeCategory.class);
		}
		ArrayList<Category> listed = getListedCategories();
		moveAnimation.setAnimation(listed.indexOf(currentCategory) * 30, 18);
		
		nvg.save();

		nvg.drawGradientRoundedRect(x + 5.5F, y + 38.5F + moveAnimation.getValue(), 21, 21, 5, currentColor.getColor1(), currentColor.getColor2());
		
		for(Category c : listed) {
			
			Color textColor = c.getTextColorAnimation().getColor(MathUtils.isInRange(moveAnimation.getValue(), offsetY - 8, offsetY + 8) ? Color.WHITE : palette.getFontColor(ColorType.NORMAL), 18);
			
			c.getTextAnimation().setAnimation(c.equals(currentCategory) ? 1.0F : 0.0F, 14);
			
			nvg.drawText(c.getIcon(), x + 9F, y + 42 + offsetY, textColor, 14, Fonts.LEGACYICON);
			
			offsetY+=30;
		}
		
		nvg.restore();
		
		nvg.drawGradientRoundedRect(x + 5.5F, y + height - 30, 21, 21, 6, currentColor.getColor1(), currentColor.getColor2());
		nvg.drawText(LegacyIcon.LAYOUT, x + 9, y + height - 26.5F, Color.WHITE, 14, Fonts.LEGACYICON);
		
		for(Category c : categories) {
			
			c.getCategoryAnimation().setAnimation(c.equals(currentCategory) ? 1.0F : 0.0F, 16);
			
			if(c.equals(currentCategory)) {
				
				nvg.save();
				
				if(!c.isInitialized()) {
					c.setInitialized(true);
					c.initCategory();
					searchBox.setText("");
					c.setCanClose(true);
				}
				
				if(c.isShowSearchBox()) {
					searchBox.setPosition(x + width - 175, y + 6.5F, 160, 18);
					searchBox.draw(mouseX, mouseY, partialTicks);
				}
				int yOff = (currentCategory.isShowTitle()) ? 31 : 0;
				if(Objects.equals(currentCategory.getNameKey(), TranslateText.COSMETICS.getKey())){
					float folderButtonX = x + width - 198;
					float folderButtonY = y + 6.5F;
					nvg.drawRoundedRect(folderButtonX, folderButtonY, 18,18, 6, palette.getBackgroundColor(ColorType.DARK));
					nvg.drawCenteredText(LegacyIcon.FOLDER,folderButtonX + 8.5F, folderButtonY + 9 - (nvg.getTextHeight(LegacyIcon.FOLDER, 9, Fonts.LEGACYICON)/2), palette.getFontColor(ColorType.NORMAL), 9, Fonts.LEGACYICON);
					// add (file chooser) and reload (rescan folder)
					String[] icons = { LegacyIcon.PLUS, LegacyIcon.REFRESH };
					for (int i = 0; i < icons.length; i++) {
						float bx = folderButtonX - 24 * (i + 1);
						nvg.drawRoundedRect(bx, folderButtonY, 18, 18, 6, palette.getBackgroundColor(ColorType.DARK));
						nvg.drawCenteredText(icons[i], bx + 8.5F, folderButtonY + 9 - (nvg.getTextHeight(icons[i], 9, Fonts.LEGACYICON)/2), palette.getFontColor(ColorType.NORMAL), 9, Fonts.LEGACYICON);
					}
				}
				nvg.scissor(x + 32, y + yOff, width - 32, height - yOff);
				nvg.translate(0, 50 - (c.getCategoryAnimation().getValue() * 50));
				
				c.drawScreen(mouseX, mouseY, partialTicks);
				
				nvg.restore();
				
			}else if(c.isInitialized()) {
				c.setInitialized(false);
			}
		}
		
		if(MouseUtils.isInside(mouseX, mouseY, x + 32, y + 31, width - 32, height - 31)) {
			scroll.onScroll();
		}
		
		scroll.onAnimation();

		if(currentCategory.isShowSearchBox() && Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) && Keyboard.isKeyDown(Keyboard.KEY_F)) {
			currentCategory.getSearchBox().setFocused(true);
		}
	}
	
	@Override
	public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		mouseX = toMenuX(mouseX);
		mouseY = toMenuY(mouseY);
		int offsetY = 0;

		// exit gui if not clicked in the gui area
		if(!MouseUtils.isInside(mouseX, mouseY, x - 5, y - 5, width + 10, height + 10) && mouseButton == 0 && canClose) {
			introAnimation.setDirection(Direction.BACKWARDS);
		}

		for(Category c : getListedCategories()) {
			
			if(MouseUtils.isInside(mouseX, mouseY, x + 5.5F, y + 38.5F + offsetY, 21, 21) && mouseButton == 0) {
				currentCategory = c;
			}
			
			offsetY+=30;
		}
		
		if(MouseUtils.isInside(mouseX, mouseY, x + 5.5F, y + height - 30, 21, 21) && mouseButton == 0) {
			toEditHUD = true;
			introAnimation.setDirection(Direction.BACKWARDS);
		}
		
		currentCategory.mouseClicked(mouseX, mouseY, mouseButton);
		searchBox.mouseClicked(mouseX, mouseY, mouseButton);

		if(Objects.equals(currentCategory.getNameKey(), TranslateText.COSMETICS.getKey())){
			float folderButtonX = x + width - 198;
			float folderButtonY = y + 6.5F;
			if (MouseUtils.isInside(mouseX, mouseY, folderButtonX, folderButtonY, 18, 18)){
				FileUtils.openFolderAtPath(Glide.getInstance().getFileManager().getCustomCapeDir());
			}
			if (MouseUtils.isInside(mouseX, mouseY, folderButtonX - 24, folderButtonY, 18, 18) && mouseButton == 0) {
				// JFileChooser blocks: keep it off the render thread
				me.eldodebug.soar.utils.Multithreading.runAsync(() -> {
					File picked = FileUtils.selectImageFile();
					if (picked != null) {
						Glide.getInstance().getCapeManager().importCape(picked);
					}
				});
			}
			if (MouseUtils.isInside(mouseX, mouseY, folderButtonX - 48, folderButtonY, 18, 18) && mouseButton == 0) {
				Glide.getInstance().getCapeManager().loadCustomCapes(true);
			}
		}
		
		try {
			super.mouseClicked(mouseX, mouseY, mouseButton);
		} catch (IOException e) {}
	}
	
	@Override
	public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
		mouseX = toMenuX(mouseX);
		mouseY = toMenuY(mouseY);
		currentCategory.mouseReleased(mouseX, mouseY, mouseButton);
	}
	
	@Override
	public void keyTyped(char typedChar, int keyCode) {
		
		currentCategory.keyTyped(typedChar, keyCode);
		searchBox.keyTyped(typedChar, keyCode);
		
		if(currentCategory.isShowSearchBox() && canClose) {
			
			if(Keyboard.isKeyDown(Keyboard.KEY_ESCAPE)) {
				
				if(!searchBox.getText().isEmpty()) {
					searchBox.setText("");
					searchBox.setFocused(false);
					return;
				}
				
				if(searchBox.isFocused()) {
					searchBox.setFocused(false);
					return;
				}
			}
		}
		
		if(keyCode == Keyboard.KEY_ESCAPE && canClose) {
			introAnimation.setDirection(Direction.BACKWARDS);
		}
	}
	
	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}
	
	@Override
	public void onGuiClosed() {
		Glide.getInstance().getProfileManager().save();
	}

	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	private static boolean isListed(Category c) {
		return !(c instanceof MusicCategory) || MusicCategory.available();
	}

	/** Categories shown in the sidebar, in order. */
	public ArrayList<Category> getListedCategories() {
		ArrayList<Category> out = new ArrayList<Category>();
		for(Category c : categories) {
			if(isListed(c)) {
				out.add(c);
			}
		}
		return out;
	}

	public ArrayList<Category> getCategories() {
		return categories;
	}
	
	public Category getCategoryByClass(Class<?> clazz) {
		
		for(Category c : categories) {
			if(c.getClass().equals(clazz)) {
				return c;
			}
		}
		
		return null;
	}

	public Scroll getScroll() {
		return scroll;
	}

	public CompSearchBox getSearchBox() {
		return searchBox;
	}

	public boolean isCanClose() {
		return canClose;
	}

	public void setCanClose(boolean canClose) {
		this.canClose = canClose;
	}
	
	private int toMenuX(int mouseX) {
		return (int) (mouseX / menuScale);
	}
	
	private int toMenuY(int mouseY) {
		return (int) (mouseY / menuScale);
	}
	
	public float getMenuScale() {
		return menuScale;
	}
}
