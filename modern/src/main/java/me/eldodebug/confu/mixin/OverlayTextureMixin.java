package me.eldodebug.confu.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.impl.HitColorModule;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.texture.NativeImageBackedTexture;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OverlayTexture.class)
public abstract class OverlayTextureMixin {

	@Shadow @Final private NativeImageBackedTexture texture;
	@Unique private static final int confu$VANILLA_HURT = 0xB20000FF;
	@Unique private int confu$hurtColor = confu$VANILLA_HURT;

	@Inject(method = "setupOverlayColor", at = @At("HEAD"))
	private void confu$hurtColor(CallbackInfo ci) {
		ConfuClient client = ConfuClient.get();
		if (client == null) {
			return;
		}
		int color = client.modules().get(HitColorModule.class).hurtColor(confu$VANILLA_HURT);
		if (color == confu$hurtColor) {
			return;
		}
		var image = texture.getImage();
		if (image == null) {
			return;
		}
		for (int y = 0; y < 8; y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				image.setColor(x, y, color);
			}
		}
		int activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
		RenderSystem.activeTexture(GL13.GL_TEXTURE1);
		int binding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		try {
			texture.upload();
			confu$hurtColor = color;
		} finally {
			RenderSystem.bindTexture(binding);
			RenderSystem.activeTexture(activeTexture);
		}
	}
}
