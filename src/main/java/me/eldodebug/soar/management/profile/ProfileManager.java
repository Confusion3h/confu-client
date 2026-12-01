package me.eldodebug.soar.management.profile;

import java.awt.Color;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.concurrent.CopyOnWriteArrayList;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.logger.GlideLogger;
import me.eldodebug.soar.management.color.ColorManager;
import me.eldodebug.soar.management.color.Theme;
import me.eldodebug.soar.management.file.FileManager;
import me.eldodebug.soar.management.language.Language;
import me.eldodebug.soar.management.mods.HUDMod;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModManager;
import me.eldodebug.soar.management.mods.settings.Setting;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import me.eldodebug.soar.management.mods.settings.impl.ColorSetting;
import me.eldodebug.soar.management.mods.settings.impl.ComboSetting;
import me.eldodebug.soar.management.mods.settings.impl.ImageSetting;
import me.eldodebug.soar.management.mods.settings.impl.KeybindSetting;
import me.eldodebug.soar.management.mods.settings.impl.NumberSetting;
import me.eldodebug.soar.management.mods.settings.impl.SoundSetting;
import me.eldodebug.soar.management.mods.settings.impl.TextSetting;
import me.eldodebug.soar.management.profile.mainmenu.BackgroundManager;
import me.eldodebug.soar.utils.ColorUtils;
import me.eldodebug.soar.utils.JsonUtils;
import me.eldodebug.soar.utils.file.FileUtils;

public class ProfileManager {

	private static final String CARPYY_WELCOME_SEEN = "Carpyy Welcome Seen";
	private boolean carpyyWelcomeSeen;

	private CopyOnWriteArrayList<Profile> profiles = new CopyOnWriteArrayList<Profile>();
	private BackgroundManager backgroundManager;
	
	public ProfileManager() {
		
		backgroundManager = new BackgroundManager();
		
		this.loadProfiles(true);
	}
	
	public void loadProfiles(boolean loadDefaultProfile) {

		try {
			File profileDir = Glide.getInstance().getFileManager().getProfileDir();
			int id = 0;

			profiles.clear();

			for (File f : profileDir.listFiles()) {

				if (FileUtils.getExtension(f).equals("json")) {

					if (f.getName().equals("Default.json")) {
						if (loadDefaultProfile) {
							load(f);
						}
					} else {
						try (FileReader reader = new FileReader(f)) {

							String serverIp = "";
							ProfileIcon icon = ProfileIcon.GRASS;
							ProfileType type = ProfileType.ALL;

							Gson gson = new Gson();
							JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);
							JsonObject profileData = JsonUtils.getObjectProperty(jsonObject, "Profile Data");

							serverIp = JsonUtils.getStringProperty(profileData, "Server", "");
							icon = ProfileIcon.getIconById(JsonUtils.getIntProperty(profileData, "Icon", ProfileIcon.GRASS.getId()));
							type = ProfileType.getTypeById(JsonUtils.getIntProperty(profileData, "Type", ProfileType.ALL.getId()));

							Profile p = new Profile(id, serverIp, f, icon);

							p.setType(type);

							profiles.add(p);

							id++;
						} catch (Exception e) {
							GlideLogger.error("Failed to load profile", e);
							keepBrokenCopy(f);
						}
					}
				}
			}
		} catch (Exception ignored) {}
		profiles.add(new Profile(999, "", null, null));
	}
	
	public void save(File file, String serverIp, ProfileType type, ProfileIcon icon) {
		
		Glide instance = Glide.getInstance();
		ModManager modManager = instance.getModManager();
		ColorManager colorManager = instance.getColorManager();
		
		try(FileWriter writer = new FileWriter(file)) {
			
			Gson gson = new Gson();
			
			JsonObject jsonObject = new JsonObject();
			JsonObject appJsonObject = new JsonObject();
			JsonObject modJsonObject = new JsonObject();
			JsonObject profileData = new JsonObject();
			
			profileData.addProperty("Icon", icon.getId());
			profileData.addProperty("Type", type.getId());
			profileData.addProperty("Server", serverIp);
			
			jsonObject.add("Profile Data", profileData);
			if (carpyyWelcomeSeen && file.getName().equals("Default.json")) {
				jsonObject.addProperty(CARPYY_WELCOME_SEEN, true);
			}
			
			appJsonObject.addProperty("Accent Color", colorManager.getCurrentColor().getName());
			appJsonObject.addProperty("Theme", colorManager.getTheme().getId());
			appJsonObject.addProperty("Background", backgroundManager.getCurrentBackground().getId());
			appJsonObject.addProperty("Language", instance.getLanguageManager().getCurrentLanguage().getId());
			
			jsonObject.add("Appearance", appJsonObject);
			
			for(Mod m : modManager.getMods()) {
				
				JsonObject mJsonObject = new JsonObject();
				
				mJsonObject.addProperty("Toggle", m.isToggled());
				
				if(m instanceof HUDMod) {
					
					HUDMod hMod = (HUDMod)m;
					
					mJsonObject.addProperty("Toggle", hMod.isToggled());
					mJsonObject.addProperty("X", hMod.getX());
					mJsonObject.addProperty("Y", hMod.getY());
					mJsonObject.addProperty("Width", hMod.getWidth());
					mJsonObject.addProperty("Height", hMod.getHeight());
					mJsonObject.addProperty("Scale", hMod.getScale());
				}
				
				modJsonObject.add(m.getNameKey(), mJsonObject);
				
				if(modManager.getSettingsByMod(m) != null) {
					
					JsonObject sJsonObject = new JsonObject();
					
					for(Setting s : modManager.getSettingsByMod(m)) {
						
						if(s instanceof ColorSetting) {
							
							ColorSetting cSetting = (ColorSetting) s;
							
							sJsonObject.addProperty(s.getNameKey(), cSetting.getColor().getRGB());
						}
						
						if(s instanceof BooleanSetting) {
							
							BooleanSetting bSetting = (BooleanSetting) s;
							
							sJsonObject.addProperty(s.getNameKey(), bSetting.isToggled());
						}
						
						if(s instanceof ComboSetting) {
							
							ComboSetting cSetting = (ComboSetting) s;
							
							sJsonObject.addProperty(s.getNameKey(), cSetting.getOption().getNameKey());
						}
						
						if(s instanceof NumberSetting) {
							
							NumberSetting nSetting = (NumberSetting) s;
							
							sJsonObject.addProperty(s.getNameKey(), nSetting.getValue());
						}
						
						if(s instanceof TextSetting) {
							
							TextSetting tSetting = (TextSetting) s;
							
							sJsonObject.addProperty(s.getNameKey(), tSetting.getText());
						}
						
						if(s instanceof KeybindSetting) {
							
							KeybindSetting kSetting = (KeybindSetting) s;
							
							sJsonObject.addProperty(s.getNameKey(), kSetting.getKeyCode());
						}
						
						if(s instanceof ImageSetting) {
							
							ImageSetting iSetting = (ImageSetting) s;
							
							sJsonObject.addProperty(s.getNameKey(), iSetting.getImage() == null ? "null" : iSetting.getImage().getName());
						}
						
						if(s instanceof SoundSetting) {
							
							SoundSetting sSetting = (SoundSetting) s;
							
							sJsonObject.addProperty(s.getNameKey(), sSetting.getSound() == null ? "null" : sSetting.getSound().getName());
						}
					}
					
					mJsonObject.add("Settings", sJsonObject);
				}
			}
			
			jsonObject.add("Mods", modJsonObject);
			
			gson.toJson(jsonObject, writer);
			
		} catch(Exception e) {
			GlideLogger.error("Failed to save profile", e);
		}
	}
	
	public void save() {
		save(new File(Glide.getInstance().getFileManager().getProfileDir(), "Default.json"), "", ProfileType.ALL, ProfileIcon.GRASS);
	}
	
	public boolean hasSeenCarpyyWelcome() {
		return carpyyWelcomeSeen;
	}

	public void markCarpyyWelcomeSeen() {
		carpyyWelcomeSeen = true;
		save();
	}

	public void load(File file) {
		
		Glide instance = Glide.getInstance();
		ModManager modManager = instance.getModManager();
		ColorManager colorManager = instance.getColorManager();
		FileManager fileManager = instance.getFileManager();

		if(file == null) {
			return;
		}
		
		try (FileReader reader = new FileReader(file)) {
			
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);
            if (jsonObject == null) {
                return;
            }
            JsonObject modJsonObject = JsonUtils.getObjectProperty(jsonObject, "Mods");
            if (modJsonObject == null || modJsonObject.entrySet().isEmpty()) {
                return;
            }
            if (file.getName().equals("Default.json")) {
                carpyyWelcomeSeen = JsonUtils.getBooleanProperty(jsonObject, CARPYY_WELCOME_SEEN, false);
            } else {
                modManager.disableAll();
            }
            JsonObject appJsonObject = JsonUtils.getObjectProperty(jsonObject, "Appearance");
            if (appJsonObject == null) {
                appJsonObject = new JsonObject();
            }
			
			colorManager.setCurrentColor(colorManager.getColorByName(JsonUtils.getStringProperty(appJsonObject, "Accent Color", "Teal Love")));
			colorManager.setTheme(Theme.getThemeById(JsonUtils.getIntProperty(appJsonObject, "Theme", Theme.LIGHT.getId())));
			backgroundManager.setCurrentBackground(backgroundManager.getBackgroundById(JsonUtils.getIntProperty(appJsonObject, "Background", 0)));
			instance.getLanguageManager().setCurrentLanguage(Language.getLanguageById(JsonUtils.getStringProperty(appJsonObject, "Language", Language.ENGLISHGB.getId())));
			
			for(Mod m : modManager.getMods()) {
				
				JsonObject mJsonObject = JsonUtils.getObjectProperty(modJsonObject, m.getNameKey());
				
				if(mJsonObject != null) {
					
					m.setToggled(JsonUtils.getBooleanProperty(mJsonObject, "Toggle", false));
					
					if(m instanceof HUDMod) {
						
						HUDMod hMod = (HUDMod) m;
						
						hMod.setX(JsonUtils.getIntProperty(mJsonObject, "X", 100));
						hMod.setY(JsonUtils.getIntProperty(mJsonObject, "Y", 100));
						hMod.setWidth(JsonUtils.getIntProperty(mJsonObject, "Width", 100));
						hMod.setHeight(JsonUtils.getIntProperty(mJsonObject, "Height", 100));
						hMod.setScale(JsonUtils.getFloatProperty(mJsonObject, "Scale", 1));
					}
					
					if(modManager.getSettingsByMod(m) != null) {
						
						JsonObject sJsonObject = JsonUtils.getObjectProperty(mJsonObject, "Settings");
						
						if(sJsonObject != null) {
							for(Setting s : modManager.getSettingsByMod(m)) {
								
								if(s instanceof ColorSetting) {
									
									ColorSetting cSetting = (ColorSetting) s;
									
									cSetting.setColor(ColorUtils.getColorByInt(JsonUtils.getIntProperty(sJsonObject, s.getNameKey(), cSetting.getDefaultColor().getRGB())));
								}
								
								if(s instanceof BooleanSetting) {
									
									BooleanSetting bSetting = (BooleanSetting) s;
									
									bSetting.setToggled(JsonUtils.getBooleanProperty(sJsonObject, s.getNameKey(), bSetting.isDefaultValue()));
								}
								
								if(s instanceof ComboSetting) {
									
									ComboSetting cSetting = (ComboSetting) s;
									
									cSetting.setOption(cSetting.getOptionByNameKey(JsonUtils.getStringProperty(sJsonObject, s.getNameKey(), cSetting.getDefaultOption().getNameKey())));
								}
								
								if(s instanceof NumberSetting) {
									
									NumberSetting nSetting = (NumberSetting) s;
									
									nSetting.setValue(JsonUtils.getDoubleProperty(sJsonObject, s.getNameKey(), nSetting.getDefaultValue()));
								}
								
								if(s instanceof TextSetting) {
									
									TextSetting tSetting = (TextSetting) s;
									
									tSetting.setText(JsonUtils.getStringProperty(sJsonObject, s.getNameKey(), tSetting.getDefaultText()));
								}
								
								if(s instanceof KeybindSetting) {
									
									KeybindSetting kSetting = (KeybindSetting) s;
									
									kSetting.setKeyCode(JsonUtils.getIntProperty(sJsonObject, s.getNameKey(), kSetting.getDefaultKeyCode()));
								}
								
								if(s instanceof ImageSetting) {
									
									ImageSetting iSetting = (ImageSetting) s;
									
									File cacheDir = new File(fileManager.getCacheDir(), "custom-image");
									
									if(cacheDir.exists()) {
										
										String name = JsonUtils.getStringProperty(sJsonObject, s.getNameKey(), null);
										File image = name == null ? null : new File(cacheDir, name);
										
										if(image != null && image.exists()) {
											iSetting.setImage(image);
										}
									}
								}
								
								if(s instanceof SoundSetting) {
									
									SoundSetting sSetting = (SoundSetting) s;
									
									File cacheDir = new File(fileManager.getCacheDir(), "custom-sound");
									
									if(cacheDir.exists()) {
										
										String name = JsonUtils.getStringProperty(sJsonObject, s.getNameKey(), null);
										File image = name == null ? null : new File(cacheDir, name);
										
										if(image != null && image.exists()) {
											sSetting.setSound(image);
										}
									}
								}
							}
						}
					}
				}
			}
		} catch (Exception e) {
			GlideLogger.error("Failed to load profile", e);
			keepBrokenCopy(file);
		}
	}
	
	/** An unreadable profile is overwritten on the next save, so keep a copy the user can recover. */
	private static void keepBrokenCopy(File file) {
		try {
			File broken = new File(file.getParentFile(), file.getName() + ".broken");
			java.nio.file.Files.copy(file.toPath(), broken.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
			GlideLogger.warn("Kept the unreadable profile as " + broken.getName());
		} catch (Exception copyError) {
			GlideLogger.error("Could not back up " + file.getName(), copyError);
		}
	}
	
	public void delete(Profile profile) {
		profiles.remove(profile);
		profile.getJsonFile().delete();
	}
	
	public BackgroundManager getBackgroundManager() {
		return backgroundManager;
	}

	public CopyOnWriteArrayList<Profile> getProfiles() {
		return profiles;
	}
}
