package me.eldodebug.confu.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.WorldRenderer;

/** Lets Rearview run its pass without the Fabulous transparency chain (which always composites into the main framebuffer). */
@Mixin(WorldRenderer.class)
public interface WorldRendererFabulousAccessor {

	@Accessor("transparencyPostProcessor") PostEffectProcessor confu$getTransparency();
	@Accessor("transparencyPostProcessor") void confu$setTransparency(PostEffectProcessor value);
	@Accessor("translucentFramebuffer") Framebuffer confu$getTranslucent();
	@Accessor("translucentFramebuffer") void confu$setTranslucent(Framebuffer value);
	@Accessor("entityFramebuffer") Framebuffer confu$getEntity();
	@Accessor("entityFramebuffer") void confu$setEntity(Framebuffer value);
	@Accessor("particlesFramebuffer") Framebuffer confu$getParticles();
	@Accessor("particlesFramebuffer") void confu$setParticles(Framebuffer value);
	@Accessor("weatherFramebuffer") Framebuffer confu$getWeather();
	@Accessor("weatherFramebuffer") void confu$setWeather(Framebuffer value);
	@Accessor("cloudsFramebuffer") Framebuffer confu$getClouds();
	@Accessor("cloudsFramebuffer") void confu$setClouds(Framebuffer value);
}
