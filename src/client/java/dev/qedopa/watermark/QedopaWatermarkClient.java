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
 * Остров и иконка рисуются со сглаживанием по реальным пикселям экрана (без ступенек).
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
        float guiScale = (float) mc.getWindow().getGuiScale();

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

        // Фон на 1 пиксель больше со всех сторон, как в новом коде
        drawRoundedRect(graphics, guiScale, x - 1f, y - 1f, width + 2f, HEIGHT + 2f, RADIUS, BG);

        // Иконка (центр по вертикали совпадает с центром плашки)
        drawHelmet(graphics, guiScale, x + 5.3f + 1f, y + HEIGHT / 2f, wI, ACCENT);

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

    // ------------------------------------------------------------------
    // Сглаженная графика. Рисуем в координатах реальных пикселей экрана:
    // GUI-координаты умножаются на guiScale, а края получают частичную прозрачность.
    // ------------------------------------------------------------------

    private static void beginPixels(GuiGraphics graphics, float guiScale) {
        graphics.pose().pushPose();
        graphics.pose().scale(1f / guiScale, 1f / guiScale, 1f);
    }

    private static void endPixels(GuiGraphics graphics) {
        graphics.pose().popPose();
    }

    private static int withCoverage(int color, float coverage) {
        int alpha = Math.round((color >>> 24) * Math.max(0f, Math.min(1f, coverage)));
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    /** Скруглённый прямоугольник со сглаженными краями (знаковое расстояние до границы). */
    private static void drawRoundedRect(GuiGraphics graphics, float guiScale,
                                        float x, float y, float w, float h, float radius, int color) {
        float px = x * guiScale;
        float py = y * guiScale;
        float pw = w * guiScale;
        float ph = h * guiScale;
        float r = Math.min(radius * guiScale, Math.min(pw, ph) / 2f);

        float cx = px + pw / 2f;
        float cy = py + ph / 2f;
        float hx = pw / 2f - r;
        float hy = ph / 2f - r;

        int x0 = (int) Math.floor(px);
        int x1 = (int) Math.ceil(px + pw);
        int y0 = (int) Math.floor(py);
        int y1 = (int) Math.ceil(py + ph);

        beginPixels(graphics, guiScale);
        for (int j = y0; j < y1; j++) {
            float dy = Math.abs(j + 0.5f - cy) - hy;
            int runStart = -1;
            for (int i = x0; i < x1; i++) {
                float dx = Math.abs(i + 0.5f - cx) - hx;
                float ox = Math.max(dx, 0f);
                float oy = Math.max(dy, 0f);
                float dist = (float) Math.sqrt(ox * ox + oy * oy) + Math.min(Math.max(dx, dy), 0f) - r;
                float coverage = Math.max(0f, Math.min(1f, 0.5f - dist));

                if (coverage >= 0.999f) {
                    if (runStart < 0) {
                        runStart = i;
                    }
                    continue;
                }
                if (runStart >= 0) {
                    graphics.fill(runStart, j, i, j + 1, color);
                    runStart = -1;
                }
                if (coverage > 0.003f) {
                    graphics.fill(i, j, i + 1, j + 1, withCoverage(color, coverage));
                }
            }
            if (runStart >= 0) {
                graphics.fill(runStart, j, x1, j + 1, color);
            }
        }
        endPixels(graphics);
    }

    /** Иконка-шлем: векторная форма, сглаживание суперсэмплингом 4x4 на каждый пиксель экрана. */
    private static void drawHelmet(GuiGraphics graphics, float guiScale,
                                   float x, float centerY, float widthUnits, int color) {
        float heightUnits = widthUnits * 12f / 10f; // форма задана в сетке 10 x 12
        float px = x * guiScale;
        float py = (centerY - heightUnits / 2f) * guiScale;
        float pw = widthUnits * guiScale;
        float ph = heightUnits * guiScale;

        int x0 = (int) Math.floor(px);
        int x1 = (int) Math.ceil(px + pw);
        int y0 = (int) Math.floor(py);
        int y1 = (int) Math.ceil(py + ph);
        final int n = 4;

        beginPixels(graphics, guiScale);
        for (int j = y0; j < y1; j++) {
            for (int i = x0; i < x1; i++) {
                int hit = 0;
                for (int sy = 0; sy < n; sy++) {
                    for (int sx = 0; sx < n; sx++) {
                        float u = ((i + (sx + 0.5f) / n) - px) / pw * 10f;
                        float v = ((j + (sy + 0.5f) / n) - py) / ph * 12f;
                        if (insideHelmet(u, v)) {
                            hit++;
                        }
                    }
                }
                if (hit > 0) {
                    graphics.fill(i, j, i + 1, j + 1, withCoverage(color, hit / (float) (n * n)));
                }
            }
        }
        endPixels(graphics);
    }

    /** Форма шлема в сетке 10 x 12: купол сверху, сужение к подбородку, прорези забрала. */
    private static boolean insideHelmet(float u, float v) {
        float a = u - 5f;
        boolean body;
        if (v < 5f) {
            float du = a / 5f;
            float dv = (v - 5f) / 5f;
            body = du * du + dv * dv <= 1f;
        } else {
            float halfWidth = v <= 8f ? 5f : 5f - (v - 8f) * 0.6f;
            body = v <= 12f && Math.abs(a) <= halfWidth;
        }
        if (!body) {
            return false;
        }
        // Горизонтальная прорезь забрала
        if (v >= 5.4f && v <= 6.9f && Math.abs(a) <= 3.1f) {
            return false;
        }
        // Вертикальная прорезь по центру
        if (v >= 5.4f && v <= 10.9f && Math.abs(a) <= 0.65f) {
            return false;
        }
        return true;
    }
}
