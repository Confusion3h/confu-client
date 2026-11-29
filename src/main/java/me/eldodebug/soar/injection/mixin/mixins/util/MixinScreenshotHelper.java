package me.eldodebug.soar.injection.mixin.mixins.util;

import java.io.File;
import java.io.IOException;
import java.nio.IntBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.management.mods.impl.AsyncScreenshotMod;
import me.eldodebug.soar.management.mods.impl.asyncscreenshot.AsyncScreenshots;
import me.eldodebug.soar.utils.Multithreading;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ScreenShotHelper;

@Mixin(ScreenShotHelper.class)
public class MixinScreenshotHelper {

    @Shadow
    private static IntBuffer pixelBuffer;

    @Shadow
    private static int[] pixelValues;

    @Inject(method = "saveScreenshot(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;", at = @At("HEAD"), cancellable = true)
    private static void screenshotManager(File gameDirectory, String screenshotName, int width, int height,
                                          Framebuffer buffer, CallbackInfoReturnable<IChatComponent> cir) {
        AsyncScreenshotMod mod = AsyncScreenshotMod.getInstance();
        // Explicitly named captures use the caller's directory and the synchronous vanilla API.
        if (screenshotName != null || mod == null || !mod.isToggled()) {
            return;
        }

        boolean useFramebuffer = OpenGlHelper.isFramebufferEnabled();
        int imageWidth = useFramebuffer ? buffer.framebufferWidth : width;
        int imageHeight = useFramebuffer ? buffer.framebufferHeight : height;
        if (useFramebuffer) {
            width = buffer.framebufferTextureWidth;
            height = buffer.framebufferTextureHeight;
        }

        int[] pixels = new int[width * height];
        if (pixelBuffer == null || pixelBuffer.capacity() < pixels.length) {
            pixelBuffer = BufferUtils.createIntBuffer(pixels.length);
            // Vanilla shares the buffer capacity test when it next captures a screenshot.
            pixelValues = new int[pixels.length];
        }

        int previousPackAlignment = GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT);
        int previousTexture = useFramebuffer ? GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D) : 0;
        try {
            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
            pixelBuffer.clear();

            if (useFramebuffer) {
                GlStateManager.bindTexture(buffer.framebufferTexture);
                GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixelBuffer);
            } else {
                GL11.glReadPixels(0, 0, width, height, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixelBuffer);
            }
            pixelBuffer.get(pixels);
        } finally {
            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, previousPackAlignment);
            if (useFramebuffer) {
                GlStateManager.bindTexture(previousTexture);
            }
        }

        File directory = Glide.getInstance().getFileManager().getScreenshotDir();
        Multithreading.runAsync(new AsyncScreenshots(directory, width, height, imageWidth, imageHeight, pixels,
                mod.getMessageSetting().isToggled(), mod.getClipboardSetting().isToggled()));
        cir.setReturnValue(new ChatComponentText("Capturing screenshot..."));
    }

    @Inject(method = "getTimestampedPNGFileForDirectory", at = @At("HEAD"), cancellable = true)
    private static void useGalleryDirectory(File vanillaDirectory, CallbackInfoReturnable<File> cir) throws IOException {
        if (Glide.getInstance().getFileManager() != null) {
            cir.setReturnValue(AsyncScreenshots.reserveFile(Glide.getInstance().getFileManager().getScreenshotDir()));
        }
    }
}
