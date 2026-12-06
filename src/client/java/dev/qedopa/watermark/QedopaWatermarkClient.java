package dev.qedopa.watermark;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

/**
 * qedopa watermark (Minecraft 1.21.4).
 * Размеры, шрифты (5.8 / 5.5 / 6.2) и формулы позиций повторяют PulseWatermark.
 */
public class QedopaWatermarkClient implements ClientModInitializer {

    private static final String LINK = "t.me/qeodpaVisuals";

    // Цвета (ARGB)
    private static final int BG = 0xFF101015;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int ACCENT = 0xFF634EE6;
    private static final int SEPARATOR = 0xFF37373C;
    private static final int GRAY = 0xFFB1B0B5;

    // Шрифты (assets/qedopa_watermark/font/*.json), размеры 5.8 и 5.5 как в оригинале
    private static final Style FONT_58 = Style.EMPTY.withFont(
            ResourceLocation.fromNamespaceAndPath("qedopa_watermark", "inter_58"));
    private static final Style FONT_55 = Style.EMPTY.withFont(
            ResourceLocation.fromNamespaceAndPath("qedopa_watermark", "inter_55"));

    // Размеры плашки (как в оригинале)
    private static final float HEIGHT = 17.3f;
    private static final float TOP = 4.6f;
    private static final float RADIUS = 7.7f;
    private static final float ICON_W = 6.2f;

    // Подгонка текста по вертикали (если текст выше/ниже, меняй это число: + вниз, - вверх)
    private static final float TEXT_Y_TWEAK = 0f;
    // Высота заглавной буквы шрифта относительно его размера
    private static final float CAP_HEIGHT = 0.727f;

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
        HudRenderCallback.EVENT.register(this::render);
    }

    private void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        Font font = mc.font;

        Component link = Component.literal(LINK).withStyle(FONT_58);
        Component slash = Component.literal("/").withStyle(FONT_58);
        Component slashes = Component.literal("//").withStyle(FONT_58);
        Component ping = Component.literal(getPing(mc) + " ms").withStyle(FONT_55);
        Component fps = Component.literal(mc.getFps() + " fps").withStyle(FONT_55);

        float wLink = width(font, link);
        float wSlash = width(font, slash);
        float wSlashes = width(font, slashes);
        float wPing = width(font, ping);
        float wFps = width(font, fps);
        float wI = ICON_W;

        float width = 3.65f + 3.5f + 2.8f + wSlashes + (wPing + wFps) + wLink + 3f + wI + 7.3f + 1f + 7f;
        float x = (mc.getWindow().getGuiScaledWidth() - width) / 2f;
        float y = TOP;

        drawRoundedRect(graphics, x, y, width, HEIGHT, RADIUS, BG);

        // Иконка
        drawIcon(graphics, x + 5.3f + 1f, y + (HEIGHT - wI) / 2f, wI, ACCENT);

        float y58 = textY(y, 5.8f);
        float y55 = textY(y, 5.5f);

        drawText(graphics, font, link,
                x + 0.7f + wI + 7.3f + 1f, y58, WHITE);
        drawText(graphics, font, slash,
                x + 2f + wLink + 3f + wI + 7.3f + 1f, y58, SEPARATOR);
        drawText(graphics, font, ping,
                x + 3.65f + 0.7f + wSlash + wLink + 3f + wI + 7.3f + 1f, y55, GRAY);
        drawText(graphics, font, slash,
                x + 3.65f + 3.5f + wSlash + wPing + wLink + 3f + wI + 7.3f + 1f, y58, SEPARATOR);
        drawText(graphics, font, fps,
                x + 3.65f + 3.5f + 2.8f + wSlashes + wPing + wLink + 3f + wI + 7.3f + 1f, y55, GRAY);
    }

    private static int getPing(Minecraft mc) {
        if (mc.getConnection() == null || mc.player == null) {
            return 0;
        }
        PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return info != null ? info.getLatency() : 0;
    }

    /** Ширина текста дробная (Font.width округляет до целых). */
    private static float width(Font font, Component text) {
        return font.getSplitter().stringWidth(text);
    }

    /**
     * Верх строки так, чтобы заглавные буквы стояли по центру плашки.
     * Базовая линия ванильного шрифта лежит на 7 пикселей ниже верха строки.
     */
    private static float textY(float pillY, float fontSize) {
        return pillY + HEIGHT / 2f + CAP_HEIGHT * fontSize / 2f - 7f + TEXT_Y_TWEAK;
    }

    private static void drawText(GuiGraphics graphics, Font font, Component text, float x, float y, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0f);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    private static void drawIcon(GuiGraphics graphics, float x, float y, float size, int color) {
        float cell = size / ICON.length;
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0f);
        graphics.pose().scale(cell, cell, 1f);
        for (int row = 0; row < ICON.length; row++) {
            for (int col = 0; col < ICON[row].length(); col++) {
                if (ICON[row].charAt(col) == '#') {
                    graphics.fill(col, row, col + 1, row + 1, color);
                }
            }
        }
        graphics.pose().popPose();
    }

    /** Скруглённый прямоугольник с дробными размерами, полосы по четверти пикселя. */
    private static void drawRoundedRect(GuiGraphics graphics, float x, float y, float w, float h, float radius, int color) {
        final int s = 4;
        float r = Math.min(radius, Math.min(w, h) / 2f) * s;
        float fullW = w * s;
        float fullH = h * s;
        int rows = Math.round(fullH);

        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0f);
        graphics.pose().scale(1f / s, 1f / s, 1f);
        for (int i = 0; i < rows; i++) {
            float t = i + 0.5f;
            float dy = 0f;
            if (t < r) {
                dy = r - t;
            } else if (t > fullH - r) {
                dy = t - (fullH - r);
            }
            float inset = dy > 0f ? r - (float) Math.sqrt(Math.max(0f, r * r - dy * dy)) : 0f;
            graphics.fill(Math.round(inset), i, Math.round(fullW - inset), i + 1, color);
        }
        graphics.pose().popPose();
    }
}
