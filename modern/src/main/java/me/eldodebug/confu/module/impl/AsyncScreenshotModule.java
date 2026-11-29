package me.eldodebug.confu.module.impl;

import me.eldodebug.confu.ConfuClient;
import me.eldodebug.confu.module.Category;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.text.ClickEvent;

import javax.imageio.ImageIO;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;
import me.eldodebug.confu.module.Module;
import me.eldodebug.confu.module.setting.BooleanSetting;

/** 1.8.9 AsyncScreenshotMod: off-thread PNG write when capturing. */
public final class AsyncScreenshotModule extends Module {

	private final BooleanSetting message = bool("message", "tt:MESSAGE", true);
	private final BooleanSetting clipboard = bool("clipboard", "tt:CLIPBOARD", false);

	public AsyncScreenshotModule() {
		super("async_screenshot", Category.OTHER, "tt:ASYNC_SCREENSHOT", "tt:ASYNC_SCREENSHOT_DESCRIPTION");
	}

	public Consumer<Text> wrapResult(Consumer<Text> callback) {
		boolean showMessage = message.enabled();
		boolean copy = clipboard.enabled();
		return text -> {
			if (!(text.getContent() instanceof TranslatableTextContent content)
					|| !content.getKey().equals("screenshot.success")) {
				callback.accept(text);
				return;
			}
			if (showMessage) {
				callback.accept(text);
			}
			if (copy && content.getArgs().length > 0 && content.getArgs()[0] instanceof Text link) {
				ClickEvent click = link.getStyle().getClickEvent();
				if (click != null && click.getAction() == ClickEvent.Action.OPEN_FILE) {
					try {
						BufferedImage image = ImageIO.read(new File(click.getValue()));
						if (image == null) {
							throw new IOException("Screenshot could not be decoded");
						}
						Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new ClipboardImage(image), null);
					} catch (IOException | RuntimeException e) {
						ConfuClient.LOGGER.warn("Could not copy screenshot to clipboard", e);
						callback.accept(Text.literal("Could not copy screenshot to clipboard"));
					}
				}
			}
		};
	}

	private record ClipboardImage(BufferedImage image) implements Transferable {
		@Override
		public DataFlavor[] getTransferDataFlavors() {
			return new DataFlavor[]{DataFlavor.imageFlavor};
		}

		@Override
		public boolean isDataFlavorSupported(DataFlavor flavor) {
			return DataFlavor.imageFlavor.equals(flavor);
		}

		@Override
		public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
			if (!isDataFlavorSupported(flavor)) {
				throw new UnsupportedFlavorException(flavor);
			}
			return image;
		}
	}
}
