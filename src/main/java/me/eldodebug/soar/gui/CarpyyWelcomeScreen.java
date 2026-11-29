package me.eldodebug.soar.gui;

import java.awt.Color;

import me.eldodebug.soar.Glide;
import me.eldodebug.soar.gui.mainmenu.GuiGlideMainMenu;
import me.eldodebug.soar.management.color.AccentColor;
import me.eldodebug.soar.management.color.ColorManager;
import me.eldodebug.soar.management.color.palette.ColorPalette;
import me.eldodebug.soar.management.color.palette.ColorType;
import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.nanovg.NanoVGManager;
import me.eldodebug.soar.management.nanovg.font.Fonts;
import me.eldodebug.soar.management.nanovg.font.LegacyIcon;
import me.eldodebug.soar.management.profile.ProfileManager;
import me.eldodebug.soar.special.Carpyy;
import me.eldodebug.soar.utils.animation.normal.other.DecelerateAnimation;
import me.eldodebug.soar.utils.mouse.MouseUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public final class CarpyyWelcomeScreen extends GuiScreen {

    private static final int REPLAY_MARGIN = 6;
    private static final int REPLAY_WIDTH = 126;
    private static final int REPLAY_HEIGHT = 22;
    private static final int PANEL_WIDTH = 304;
    private static final int PANEL_HEIGHT = 146;
    private static final int OK_WIDTH = 82;
    private static final int OK_HEIGHT = 22;
    private static final int OK_OFFSET_Y = 43;

    private final GuiGlideMainMenu parent;
    private final DecelerateAnimation opening = new DecelerateAnimation(230, 1);

    public CarpyyWelcomeScreen(GuiGlideMainMenu parent) {
        this.parent = parent;
        opening.reset();
    }

    public static void showWhenReady() {
        Carpyy.startVerify();
        if (!Carpyy.verifiedLocal()) {
            return;
        }

        Glide glide = Glide.getInstance();
        ProfileManager profile = glide.getProfileManager();
        if (profile.hasSeenCarpyyWelcome()) {
            return;
        }

        Minecraft client = Minecraft.getMinecraft();
        GuiScreen current = client.currentScreen;
        if (current instanceof GuiGlideMainMenu && !glide.isFirstLogin()
                && ((GuiGlideMainMenu) current).isDoneBackgroundAnimation()) {
            client.displayGuiScreen(new CarpyyWelcomeScreen((GuiGlideMainMenu) current));
        } else if (current == null && client.thePlayer != null) {
            client.displayGuiScreen(new CarpyyWelcomeScreen(null));
        }
    }

    @Override
    public void initGui() {
        ProfileManager config = Glide.getInstance().getProfileManager();
        if (Carpyy.verifiedLocal() && !config.hasSeenCarpyyWelcome()) {
            config.markCarpyyWelcomeSeen();
        }
    }

    public static void drawReplayButton(NanoVGManager nvg, int mouseX, int mouseY) {
        if (!Carpyy.verifiedLocal()) {
            return;
        }
        Color background = isReplayClicked(mouseX, mouseY) ? new Color(28, 28, 34, 210) : new Color(22, 22, 29, 160);
        nvg.drawRoundedRect(REPLAY_MARGIN, REPLAY_MARGIN, REPLAY_WIDTH, REPLAY_HEIGHT, 5, background);
        nvg.drawText(LegacyIcon.HEART_FILL, 12, 12, new Color(255, 139, 168), 12, Fonts.LEGACYICON);
        nvg.drawText(TranslateText.CARPYY_REPLAY.getText(), 28, 12, Color.WHITE, 9, Fonts.MEDIUM);
    }

    public static boolean isReplayClicked(int mouseX, int mouseY) {
        return Carpyy.verifiedLocal()
                && MouseUtils.isInside(mouseX, mouseY, REPLAY_MARGIN, REPLAY_MARGIN, REPLAY_WIDTH, REPLAY_HEIGHT);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (!Carpyy.verifiedLocal()) {
            dismiss();
            return;
        }
        if (parent != null) {
            parent.drawScreen(-1, -1, partialTicks);
        }
        NanoVGManager nvg = Glide.getInstance().getNanoVGManager();
        nvg.setupAndDraw(() -> drawPanel(nvg, mouseX, mouseY));
    }

    private void drawPanel(NanoVGManager nvg, int mouseX, int mouseY) {
        float cx = width / 2f;
        float cy = height / 2f;
        float x = cx - PANEL_WIDTH / 2f;
        float y = cy - PANEL_HEIGHT / 2f;
        ColorManager colors = Glide.getInstance().getColorManager();
        ColorPalette palette = colors.getPalette();
        AccentColor accent = colors.getCurrentColor();

        nvg.save();
        nvg.setAlpha(opening.getValueFloat());
        nvg.drawRect(0, 0, width, height, new Color(0, 0, 0, 147));
        nvg.scale(cx, cy, panelScale());
        nvg.drawShadow(x, y, PANEL_WIDTH, PANEL_HEIGHT, 12);
        nvg.drawRoundedRect(x, y, PANEL_WIDTH, PANEL_HEIGHT, 12, palette.getBackgroundColor(ColorType.NORMAL));
        nvg.drawCenteredText(LegacyIcon.HEART_FILL, cx, y + 13, new Color(237, 96, 137), 25, Fonts.LEGACYICON);
        nvg.drawCenteredText(TranslateText.CARPYY_TITLE.getText(), cx, y + 42,
                palette.getFontColor(ColorType.NORMAL), 16, Fonts.SEMIBOLD);
        String message = TranslateText.CARPYY_MESSAGE.getText().replace(" ❤", "");
        nvg.drawTextBox(message, x + 22, y + 67, PANEL_WIDTH - 44,
                palette.getFontColor(ColorType.NORMAL), 12, Fonts.REGULAR);

        float buttonX = cx - OK_WIDTH / 2f;
        float buttonY = cy + OK_OFFSET_Y;
        nvg.drawRoundedRect(buttonX, buttonY, OK_WIDTH, OK_HEIGHT, 6, palette.getBackgroundColor(ColorType.DARK));
        nvg.drawGradientOutlineRoundedRect(buttonX, buttonY, OK_WIDTH, OK_HEIGHT, 6, 1,
                accent.getColor1(), accent.getColor2());
        if (isOverOk(mouseX, mouseY)) {
            nvg.drawRoundedRect(buttonX, buttonY, OK_WIDTH, OK_HEIGHT, 6, new Color(255, 255, 255, 36));
        }
        nvg.drawCenteredText(TranslateText.CARPYY_OK.getText(), cx, buttonY + 5,
                palette.getFontColor(ColorType.NORMAL), 11, Fonts.SEMIBOLD);
        nvg.restore();
    }

    private float panelScale() {
        return Math.min(1f, Math.min(width / (PANEL_WIDTH + 20f), height / (PANEL_HEIGHT + 20f)));
    }

    private boolean isOverOk(int mouseX, int mouseY) {
        float scale = panelScale();
        return MouseUtils.isInside(mouseX, mouseY, (width - OK_WIDTH * scale) / 2f,
                height / 2f + OK_OFFSET_Y * scale, OK_WIDTH * scale, OK_HEIGHT * scale);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button == 0 && isOverOk(mouseX, mouseY)) {
            dismiss();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN) {
            dismiss();
        }
    }

    private void dismiss() {
        mc.displayGuiScreen(parent);
    }
}
