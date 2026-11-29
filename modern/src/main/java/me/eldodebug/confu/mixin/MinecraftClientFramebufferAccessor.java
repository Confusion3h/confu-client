package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;

/** Rearview swaps the main framebuffer so every pass of the re-entrant world render lands in the mirror. */
@Mixin(MinecraftClient.class)
public interface MinecraftClientFramebufferAccessor {

	@Mutable
	@Accessor("framebuffer")
	void confu$setFramebuffer(Framebuffer framebuffer);
}
