package me.eldodebug.soar.management.mods.impl.asyncscreenshot;

import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.imageio.ImageIO;

import me.eldodebug.soar.logger.GlideLogger;
import me.eldodebug.soar.utils.transferable.FileTransferable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.event.ClickEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;

public class AsyncScreenshots implements Runnable {

    private final File directory;
    private final int width, height, imageWidth, imageHeight;
    private final int[] pixels;
    private final boolean showMessage, copyToClipboard;

    public AsyncScreenshots(File directory, int width, int height, int imageWidth, int imageHeight, int[] pixels,
                            boolean showMessage, boolean copyToClipboard) {
        this.directory = directory;
        this.width = width;
        this.height = height;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.pixels = pixels;
        this.showMessage = showMessage;
        this.copyToClipboard = copyToClipboard;
    }

    @Override
    public void run() {
        Minecraft mc = Minecraft.getMinecraft();
        try {
            TextureUtil.processPixelValues(pixels, width, height);
            BufferedImage image = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB);
            image.setRGB(0, 0, imageWidth, imageHeight, pixels, (height - imageHeight) * width, width);
            File screenshot = writeImage(image);
            mc.addScheduledTask(() -> reportSuccess(mc, screenshot));
        } catch (Exception e) {
            GlideLogger.warn("Couldn't save screenshot: " + e);
            mc.addScheduledTask(() -> mc.ingameGUI.getChatGUI().printChatMessage(
                    new ChatComponentTranslation("screenshot.failure", e.getMessage())));
        }
    }

    private File writeImage(BufferedImage image) throws IOException {
        Path temporary = Files.createTempFile(directory.toPath(), "capture-", ".tmp");
        try {
            if (!ImageIO.write(image, "png", temporary.toFile())) {
                throw new IOException("No PNG image writer");
            }
            File screenshot = reserveFile(directory);
            try {
                try {
                    Files.move(temporary, screenshot.toPath(), StandardCopyOption.ATOMIC_MOVE,
                            StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    // Keep the reserved filename occupied even on filesystems without atomic moves.
                    synchronized (AsyncScreenshots.class) {
                        try (OutputStream output = Files.newOutputStream(screenshot.toPath(), StandardOpenOption.WRITE)) {
                            Files.copy(temporary, output);
                        }
                    }
                }
            } catch (IOException e) {
                Files.deleteIfExists(screenshot.toPath());
                throw e;
            }
            return screenshot;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void reportSuccess(Minecraft mc, File screenshot) {
        if (showMessage) {
            mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(EnumChatFormatting.UNDERLINE
                    + "Saved screenshot" + EnumChatFormatting.RESET + " ")
                    .appendSibling(action("[Open] ", EnumChatFormatting.GOLD, "open", screenshot))
                    .appendSibling(action("[Copy] ", EnumChatFormatting.BLUE, "copy", screenshot))
                    .appendSibling(action("[Delete]", EnumChatFormatting.RED, "del", screenshot)));
        }
        if (copyToClipboard) {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new FileTransferable(screenshot), null);
            } catch (RuntimeException e) {
                GlideLogger.warn("Couldn't copy screenshot: " + e);
            }
        }
    }

    private ChatComponentText action(String label, EnumChatFormatting color, String command, File screenshot) {
        ChatComponentText text = new ChatComponentText(label);
        text.setChatStyle(new ChatStyle().setColor(color).setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                ".soarcmd screenshot " + command + " " + screenshot.getName())));
        return text;
    }

    public static File reserveFile(File directory) throws IOException {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date());
        for (int count = 1; ; count++) {
            String suffix = count == 1 ? "" : "_" + count;
            File candidate = new File(directory, timestamp + suffix + ".png");
            if (candidate.createNewFile()) {
                return candidate;
            }
        }
    }
}
