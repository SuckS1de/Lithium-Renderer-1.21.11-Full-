package wtf.lithium.renderer.msdf;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix4f;

import wtf.lithium.renderer.render2d.Render2D;

public class Msdf {

    public static MsdfFont BOLD;
    public static MsdfFont MONO;
    public static MsdfFont MONTSERRAT;
    public static MsdfFont ICONS;

    private static boolean useFallback = false;

    public static void setFallback(boolean enabled) {
        useFallback = enabled;
    }

    public static boolean hasFonts() {
        MsdfRegistry.init();
        Msdf2D.init();
        return MsdfRegistry.getDefault() != null && MsdfRegistry.getDefault().isLoaded();
    }

    public static void text(DrawContext context, String text, float x, float y, float size, int color) {
        text(context, text, x, y, size, color, false);
    }

    public static void text(DrawContext context, String text, float x, float y, float size, int color,
            boolean overrideContext) {
        if (useFallback || !hasFonts()) {
            fallbackText(context, text, x, y, size, color);
            return;
        }
        text(context, MsdfRegistry.getDefault(), text, x, y, size, color, overrideContext);
    }

    public static void text(DrawContext context, String fontName, String text, float x, float y, float size,
            int color, boolean overrideContext) {
        MsdfFont font = MsdfRegistry.get(fontName);
        if (useFallback || font == null || !font.isLoaded()) {
            fallbackText(context, text, x, y, size, color);
            return;
        }
        text(context, font, text, x, y, size, color, overrideContext);
    }

    public static void text(DrawContext context, MsdfFont font, String text, float x, float y, float size, int color,
            boolean overrideContext) {
        text(context, font, text, x, y, size, color, 0.0f, overrideContext);
    }

    public static void text(DrawContext context, MsdfFont font, String text, float x, float y, float size, int color,
            float rotation, boolean overrideContext) {
        if (!hasFonts())
            return;

        if (font == null) {
            font = MsdfRegistry.getDefault();
        }

        if (overrideContext) {
            MsdfFont finalFont = font;
            Render2D.addOverrideTask(
                    () -> Msdf2D.drawString(Render2D.createProjection(), finalFont, text, x, y, size, color, rotation,
                            500.0f));
            return;
        }
        if (font == null || !font.isLoaded()) {
            fallbackText(context, text, x, y, size, color);
            return;
        }
        Msdf2D.drawString(Render2D.createProjection(), font, text, x, y, size, color, rotation, 0.0f);
    }

    public static void text(Matrix4f matrix, String text, float x, float y, float size, int color) {
        Msdf2D.drawString(matrix, MsdfRegistry.getDefault(), text, x, y, size, color, 0.0f, 0.0f);
    }

    public static void text(Matrix4f matrix, String fontName, String text, float x, float y, float size, int color) {
        Msdf2D.drawString(matrix, MsdfRegistry.get(fontName), text, x, y, size, color, 0.0f, 0.0f);
    }

    public static void text(Matrix4f matrix, MsdfFont font, String text, float x, float y, float size, int color) {
        Msdf2D.drawString(matrix, font, text, x, y, size, color, 0.0f, 0.0f);
    }

    private static void fallbackText(DrawContext context, String text, float x, float y, float size, int color) {
        var client = MinecraftClient.getInstance();
        context.drawText(client.textRenderer, text, (int) x, (int) y, color, false);
    }

    public static float width(String text, float size) {
        return width(MsdfRegistry.getDefault(), text, size);
    }

    public static float width(String fontName, String text, float size) {
        return width(MsdfRegistry.get(fontName), text, size);
    }

    public static float width(MsdfFont font, String text, float size) {
        if (font == null)
            return 0;
        return font.getStringWidth(text, size);
    }

    public static float height(float size) {
        return height(MsdfRegistry.getDefault(), size);
    }

    public static float height(String fontName, float size) {
        return height(MsdfRegistry.get(fontName), size);
    }

    public static float height(MsdfFont font, float size) {
        if (font == null)
            return size;
        return font.getLineHeight() * size;
    }

    public static void textCentered(DrawContext context, String text, float x, float y, float size, int color) {
        text(context, text, x - width(text, size) / 2, y, size, color, false);
    }

    public static void textCentered(DrawContext context, String fontName, String text, float x, float y, float size,
            int color) {
        text(context, fontName, text, x - width(fontName, text, size) / 2, y, size, color, false);
    }

    public static void textRight(DrawContext context, String text, float x, float y, float size, int color) {
        text(context, text, x - width(text, size), y, size, color, false);
    }

    public static void textRight(DrawContext context, String fontName, String text, float x, float y, float size,
            int color) {
        text(context, fontName, text, x - width(fontName, text, size), y, size, color, false);
    }

    public static void textWithShadow(DrawContext context, String text, float x, float y, float size, int color) {
        text(context, text, x + 1, y + 1, size, 0x44000000, false);
        text(context, text, x, y, size, color, false);
    }

    public static void textWithShadow(DrawContext context, String fontName, String text, float x, float y, float size,
            int color) {
        text(context, fontName, text, x + 1, y + 1, size, 0x44000000, false);
        text(context, fontName, text, x, y, size, color, false);
    }

    public static void glowText(DrawContext context, String text, float x, float y, float size,
            int textColor, int glowColor, float glowIntensity, boolean overrideContext) {
        glowText(context, MsdfRegistry.getDefault(), text, x, y, size, textColor, glowColor, glowIntensity,
                overrideContext);
    }

    public static void glowText(DrawContext context, MsdfFont font, String text, float x, float y, float size,
            int textColor, int glowColor, float glowIntensity, boolean overrideContext) {
        if (!hasFonts())
            return;

        if (font == null) {
            font = MsdfRegistry.getDefault();
        }

        if (overrideContext) {
            MsdfFont finalFont = font;
            Render2D.addOverrideTask(
                    () -> MsdfGlow2D.drawString(Render2D.createProjection(), finalFont, text, x, y, size,
                            textColor, glowColor, glowIntensity, 500.0f));
            return;
        }
        if (font == null || !font.isLoaded())
            return;
        MsdfGlow2D.drawString(Render2D.createProjection(), font, text, x, y, size, textColor, glowColor, glowIntensity,
                0.0f);
    }

    public static void glowText(DrawContext context, String fontName, String text, float x, float y, float size,
            int textColor, int glowColor, float glowIntensity, boolean overrideContext) {
        MsdfFont font = MsdfRegistry.get(fontName);
        glowText(context, font, text, x, y, size, textColor, glowColor, glowIntensity, overrideContext);
    }

    public static void textRainbow(DrawContext context, String text, float x, float y, float size, float speed) {
        textRainbow(context, MsdfRegistry.getDefault(), text, x, y, size, speed, false);
    }

    public static void textRainbow(DrawContext context, MsdfFont font, String text, float x, float y, float size,
            float speed, boolean overrideContext) {
        if (overrideContext) {
            Render2D.addOverrideTask(() -> textRainbow(context, font, text, x, y, size, speed, false));
            return;
        }
        if (font == null || text.isEmpty())
            return;
        int[] colors = new int[text.length()];
        long time = System.currentTimeMillis();
        for (int i = 0; i < text.length(); i++) {
            float hue = ((time * speed / 1000f) + i * 0.1f) % 1.0f;
            colors[i] = hsbToRgb(hue, 1.0f, 1.0f);
        }
        Msdf2D.drawStringColored(Render2D.createProjection(), font, text, x, y, size, colors, 500.0f);
    }

    public static void textGradient(DrawContext context, String text, float x, float y, float size, int startColor,
            int endColor) {
        textGradient(context, MsdfRegistry.getDefault(), text, x, y, size, startColor, endColor, false);
    }

    public static void textGradient(DrawContext context, MsdfFont font, String text, float x, float y, float size,
            int startColor, int endColor, boolean overrideContext) {
        if (overrideContext) {
            Render2D.addOverrideTask(() -> textGradient(context, font, text, x, y, size, startColor, endColor, false));
            return;
        }
        if (font == null || text.isEmpty())
            return;
        int[] colors = new int[text.length()];
        for (int i = 0; i < text.length(); i++) {
            float t = text.length() > 1 ? (float) i / (text.length() - 1) : 0;
            colors[i] = lerpColor(startColor, endColor, t);
        }
        Msdf2D.drawStringColored(Render2D.createProjection(), font, text, x, y, size, colors, 500.0f);
    }

    public static void textColored(DrawContext context, String text, float x, float y, float size, int... colors) {
        textColored(context, MsdfRegistry.getDefault(), text, x, y, size, false, colors);
    }

    public static void textColored(DrawContext context, MsdfFont font, String text, float x, float y, float size,
            boolean overrideContext, int... colors) {
        if (overrideContext) {
            Render2D.addOverrideTask(() -> textColored(context, font, text, x, y, size, false, colors));
            return;
        }
        if (font == null || text.isEmpty() || colors.length == 0)
            return;
        float z = Render2D.isOverrideActive() ? 500.0f : 0.0f;
        Msdf2D.drawStringColored(Render2D.createProjection(), font, text, x, y, size, colors, z);
    }

    private static int hsbToRgb(float hue, float saturation, float brightness) {
        int r = 0, g = 0, b = 0;
        if (saturation == 0) {
            r = g = b = (int) (brightness * 255.0f + 0.5f);
        } else {
            float h = (hue - (float) Math.floor(hue)) * 6.0f;
            float f = h - (float) Math.floor(h);
            float p = brightness * (1.0f - saturation);
            float q = brightness * (1.0f - saturation * f);
            float t = brightness * (1.0f - (saturation * (1.0f - f)));
            switch ((int) h) {
                case 0 -> {
                    r = (int) (brightness * 255.0f + 0.5f);
                    g = (int) (t * 255.0f + 0.5f);
                    b = (int) (p * 255.0f + 0.5f);
                }
                case 1 -> {
                    r = (int) (q * 255.0f + 0.5f);
                    g = (int) (brightness * 255.0f + 0.5f);
                    b = (int) (p * 255.0f + 0.5f);
                }
                case 2 -> {
                    r = (int) (p * 255.0f + 0.5f);
                    g = (int) (brightness * 255.0f + 0.5f);
                    b = (int) (t * 255.0f + 0.5f);
                }
                case 3 -> {
                    r = (int) (p * 255.0f + 0.5f);
                    g = (int) (q * 255.0f + 0.5f);
                    b = (int) (brightness * 255.0f + 0.5f);
                }
                case 4 -> {
                    r = (int) (t * 255.0f + 0.5f);
                    g = (int) (p * 255.0f + 0.5f);
                    b = (int) (brightness * 255.0f + 0.5f);
                }
                case 5 -> {
                    r = (int) (brightness * 255.0f + 0.5f);
                    g = (int) (p * 255.0f + 0.5f);
                    b = (int) (q * 255.0f + 0.5f);
                }
            }
        }
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
