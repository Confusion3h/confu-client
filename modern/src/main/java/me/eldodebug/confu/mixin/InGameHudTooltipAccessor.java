package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.hud.InGameHud;

/** Item Info follows the held-item name fade, as 1.8.9's EventRenderSelectedItem color did. */
@Mixin(InGameHud.class)
public interface InGameHudTooltipAccessor {

	@Accessor("heldItemTooltipFade")
	int confu$heldItemTooltipFade();
}
