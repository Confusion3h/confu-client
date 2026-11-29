package me.eldodebug.confu.mixin;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.impl.TabEditorModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.network.ClientConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {

	@Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;fill(IIIII)V"))
	private void confu$background(DrawContext context, int x1, int y1, int x2, int y2, int color) {
		if (ConfuClient.get().modules().get(TabEditorModule.class).background()) {
			context.fill(x1, y1, x2, y2, color);
		}
	}

	@Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;isInSingleplayer()Z"))
	private boolean confu$localHeads(MinecraftClient client) {
		return ConfuClient.get().modules().get(TabEditorModule.class).heads() && client.isInSingleplayer();
	}

	@Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/ClientConnection;isEncrypted()Z"))
	private boolean confu$remoteHeads(ClientConnection connection) {
		return ConfuClient.get().modules().get(TabEditorModule.class).heads() && connection.isEncrypted();
	}
}
