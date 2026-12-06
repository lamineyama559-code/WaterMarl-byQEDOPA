package dev.qedopa.watermark;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;

/**
 * qedopa watermark: плашка по центру сверху экрана
 * [иконка] t.me/qeodpaVisuals / 20 ms / 351 fps
 */
public class QedopaWatermarkClient implements ClientModInitializer {

    private static final String LINK = "t.me/qeodpaVisuals";

    // Цвета (ARGB)
    private static final int BG = 0xFF101015;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int ACCENT = 0xFF634EE6;
    private static final int SEPARATOR = 0xFF37373C;
    private static final int GRAY = 0xFFB1B0B5;

    // Размеры в GUI-пикселях
    private static final int HEIGHT = 17;
    private static final int TOP = 5;
    private static final float TEXT_SCALE = 0.72f;
    private static final int ICON_SIZE = 8;

    // Иконка-шлем (8x8), # = закрашенный пиксель
    private static final String[] ICON = {
            "..####..",
            ".######.",
            "########",
            "#.####.#",
            "#......#",
            "#.#..#.#",
            "#.#..#.#",
            ".##..##."
    };

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("qedopa_watermark", "watermark"),
                this::render
        );
    }

    private void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        Font font = mc.font;

        String ping = getPing(mc) + " ms";
        String fps = mc.getFps() + " fps";

        float padLeft = 6f;
        float padRight = 7f;
        float gapIcon = 5f;
        float gap = 4f;

        float wLink = textWidth(font, LINK);
        float wSlash = textWidth(font, "/");
        float wPing = textWidth(font, ping);
        float wFps = textWidth(font, fps);

        float total = padLeft + ICON_SIZE + gapIcon
                + wLink + gap + wSlash + gap
                + wPing + gap + wSlash + gap
                + wFps + padRight;

        int width = Math.round(total);
        int x = (mc.getWindow().getGuiScaledWidth() - width) / 2;
        int y = TOP;

        drawRoundedRect(graphics, x, y, width, HEIGHT, HEIGHT / 2, BG);

        // Иконка
        int iconX = Math.round(x + padLeft);
        int iconY = y + (HEIGHT - ICON_SIZE) / 2;
        for (int row = 0; row < ICON.length; row++) {
            for (int col = 0; col < ICON[row].length(); col++) {
                if (ICON[row].charAt(col) == '#') {
                    graphics.fill(iconX + col, iconY + row, iconX + col + 1, iconY + row + 1, ACCENT);
                }
            }
        }

        float textY = y + (HEIGHT - font.lineHeight * TEXT_SCALE) / 2f + 0.3f;
        float cx = x + padLeft + ICON_SIZE + gapIcon;

        drawText(graphics, font, LINK, cx, textY, WHITE);
        cx += wLink + gap;
        drawText(graphics, font, "/", cx, textY, SEPARATOR);
        cx += wSlash + gap;
        drawText(graphics, font, ping, cx, textY, GRAY);
        cx += wPing + gap;
        drawText(graphics, font, "/", cx, textY, SEPARATOR);
        cx += wSlash + gap;
        drawText(graphics, font, fps, cx, textY, GRAY);
    }

    private static int getPing(Minecraft mc) {
        if (mc.getConnection() == null || mc.player == null) {
            return 0;
        }
        PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return info != null ? info.getLatency() : 0;
    }

    private static float textWidth(Font font, String text) {
        return font.width(text) * TEXT_SCALE;
    }

    private static void drawText(GuiGraphics graphics, Font font, String text, float x, float y, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(TEXT_SCALE, TEXT_SCALE);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popMatrix();
    }

    /** Скруглённый прямоугольник из горизонтальных полос. */
    private static void drawRoundedRect(GuiGraphics graphics, int x, int y, int w, int h, int radius, int color) {
        float r = Math.min(radius, Math.min(w, h) / 2f);
        for (int i = 0; i < h; i++) {
            float dy = Math.abs(i + 0.5f - h / 2f);
            float inset = 0f;
            if (dy > h / 2f - r) {
                float d = dy - (h / 2f - r);
                inset = r - (float) Math.sqrt(Math.max(0f, r * r - d * d));
            }
            int left = x + Math.round(inset);
            int right = x + w - Math.round(inset);
            graphics.fill(left, y + i, right, y + i + 1, color);
        }
    }
}
