package me.eldodebug.soar.management.mods.impl;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import me.eldodebug.soar.management.event.EventTarget;
import me.eldodebug.soar.management.event.impl.EventRender2D;
import me.eldodebug.soar.management.event.impl.EventTick;
import me.eldodebug.soar.management.event.impl.EventUpdate;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.SimpleHUDMod;
import me.eldodebug.soar.management.mods.settings.impl.BooleanSetting;
import net.minecraft.client.settings.KeyBinding;

public class ToggleSprintMod extends SimpleHUDMod {

	private BooleanSetting hudSetting = new BooleanSetting(TranslateText.HUD, this, true);
	private BooleanSetting alwaysSetting = new BooleanSetting(TranslateText.ALWAYS, this, false);

	private long startTime;
	private boolean wasDown;
	private int forcedKeyCode;
	
	private State state;
	
	public ToggleSprintMod() {
		super(TranslateText.TOGGLE_SPRINT, TranslateText.TOGGLE_SPRINT_DESCRIPTION);
	}
	
	@Override
	public void setup() {
		state = State.WALK;
	}

	@EventTarget
	public void onRender2D(EventRender2D event) {
		
		if(hudSetting.isToggled()) {
			this.draw();
		}
		
		this.setDraggable(hudSetting.isToggled());
	}
	
	@EventTarget
	public void onUpdate(EventUpdate event) {
		int keyCode = mc.gameSettings.keyBindSprint.getKeyCode();
		if (forcedKeyCode != keyCode) {
			restoreSprintKey();
		}
		if (mc.thePlayer != null && mc.theWorld != null && mc.currentScreen == null && keyCode != 0) {
			forcedKeyCode = keyCode;
			KeyBinding.setKeyBindState(keyCode, state == State.HELD || state == State.TOGGLED
					|| alwaysSetting.isToggled() || isPhysicalKeyDown(keyCode));
		} else {
			restoreSprintKey();
		}
	}

	@Override
	public void onDisable() {
		restoreSprintKey();
		state = State.WALK;
		wasDown = false;
		super.onDisable();
	}

	private void restoreSprintKey() {
		if (forcedKeyCode != 0) {
			KeyBinding.setKeyBindState(forcedKeyCode, mc.inGameHasFocus && isPhysicalKeyDown(forcedKeyCode));
			forcedKeyCode = 0;
		}
	}

	private boolean isPhysicalKeyDown(int keyCode) {
		if (keyCode < 0) {
			return Mouse.isCreated() && Mouse.isButtonDown(keyCode + 100);
		}
		return keyCode > 0 && keyCode < Keyboard.KEYBOARD_SIZE && Keyboard.isCreated() && Keyboard.isKeyDown(keyCode);
	}

	@EventTarget
	public void onTick(EventTick event) {
		if (mc.thePlayer == null || mc.theWorld == null) {
			restoreSprintKey();
			state = State.WALK;
			wasDown = false;
			return;
		}
		if (alwaysSetting.isToggled() || mc.currentScreen != null) {
			return;
		}

		boolean down = isPhysicalKeyDown(mc.gameSettings.keyBindSprint.getKeyCode());

		if(down) {
			if(!wasDown) {
				
				startTime = System.currentTimeMillis();
				
				if(state.equals(State.TOGGLED)) {
					state = State.HELD;
				}else {
					state = State.TOGGLED;
				}
			}else if((System.currentTimeMillis() - startTime) > 250) {
				state = State.HELD;
			}
		}else if(state.equals(State.HELD) && mc.thePlayer.isSprinting()) {
			state = State.VANILLA;
		}else if((state.equals(State.VANILLA) || state.equals(State.HELD)) && !mc.thePlayer.isSprinting()) {
			state = State.WALK;
		}
		
		wasDown = down;
	}
	
	@Override
	public String getText() {
		
		String prefix = "Sprinting";
		
		if(alwaysSetting.isToggled()) {
			return prefix + " (Always)";
		}
		
		if(state.equals(State.WALK)) {
			return "Walking";
		}
		
		return prefix + " (" + state.name + ")";
	}
	
	private  enum State {
		WALK("Walking"), VANILLA("Vanilla"), HELD("Key Held"), TOGGLED("Toggled");
		
		private String name;
		
		private State(String name) {
			this.name = name;
		}
	}
}
