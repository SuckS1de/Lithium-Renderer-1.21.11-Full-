package wtf.lithium.renderer.render2d;

import wtf.lithium.renderer.render2d.texture.Texture2D;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import org.joml.Matrix4f;
import wtf.lithium.renderer.render2d.arc.Arc2D;
import wtf.lithium.renderer.render2d.arc.ArcOutline2D;
import wtf.lithium.renderer.render2d.blur.Kawase2D;
import wtf.lithium.renderer.render2d.outline.Outline2D;
import wtf.lithium.renderer.render2d.rectangle.Rectangle2D;
import wtf.lithium.renderer.render2d.gif.Gif2D;
import wtf.lithium.renderer.render2d.glow.Glow2D;
import wtf.lithium.renderer.render2d.glow.GlowOutline2D;
import wtf.lithium.renderer.render2d.line.TaperedLine2D;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

public class Render2D {
    private static final List<Runnable> OVERRIDE_TASKS = new ArrayList<>();
    private static final float Z_OVERRIDE = 0.0f;
    private static final int FIXED_GUI_SCALE = 2;

    public static int getFixedScaledWidth() {
        var window = MinecraftClient.getInstance().getWindow();
        return (int) Math.ceil((double) window.getWidth() / FIXED_GUI_SCALE);
    }

    public static int getFixedScaledHeight() {
        var window = MinecraftClient.getInstance().getWindow();
        return (int) Math.ceil((double) window.getHeight() / FIXED_GUI_SCALE);
    }

    public static float getScaleFactor() {
        var window = MinecraftClient.getInstance().getWindow();
        int currentScale = window.getScaleFactor();
        return (float) currentScale / FIXED_GUI_SCALE;
    }

    public static float convertX(float x) {
        return x * getScaleFactor();
    }

    public static float convertY(float y) {
        return y * getScaleFactor();
    }

    public static float convertSize(float size) {
        return size * getScaleFactor();
    }

    public static Matrix4f createProjection() {
        return new Matrix4f().ortho(0, (float) getFixedScaledWidth(),
                (float) getFixedScaledHeight(), 0, -1000, 1000);
    }

    public static boolean hasScreenOpen() {
        var client = MinecraftClient.getInstance();
        return client.currentScreen != null && !(client.currentScreen instanceof ChatScreen);
    }

    public static void rect(DrawContext context, float x, float y, float width, float height, float radius, int color,
            boolean overrideContext) {
        rect(createProjection(), x, y, width, height, radius, color, overrideContext);
    }

    public static void rect(DrawContext context, float x, float y, float width, float height, float radius,
            boolean overrideContext, int... colors) {
        rect(createProjection(), x, y, width, height, radius, radius, radius, radius, overrideContext, colors);
    }

    public static void rect(DrawContext context, float x, float y, float width, float height, float tl, float tr,
            float br, float bl,
            boolean overrideContext, int... colors) {
        rect(createProjection(), x, y, width, height, tl, tr, br, bl, overrideContext, colors);
    }

    public static void rect(Matrix4f matrix, float x, float y, float width, float height, float radius, int color,
            boolean overrideContext) {
        rect(matrix, x, y, width, height, radius, radius, radius, radius, overrideContext, color);
    }

    public static void rect(Matrix4f matrix, float x, float y, float width, float height, float tl, float tr, float br,
            float bl,
            boolean overrideContext, int... colors) {
        if (overrideContext) {
            OVERRIDE_TASKS.add(() -> Rectangle2D.draw(matrix, x, y, width, height, tl, tr, br, bl, Z_OVERRIDE, colors));
            return;
        }
        Rectangle2D.draw(matrix, x, y, width, height, tl, tr, br, bl, Z_OVERRIDE, colors);
    }

    public static void rect(Matrix4f matrix, float x, float y, float width, float height, float radius,
            boolean overrideContext, int... colors) {
        rect(matrix, x, y, width, height, radius, radius, radius, radius, overrideContext, colors);
    }

    public static void outline(DrawContext context, float x, float y, float width, float height, float radius,
            float thickness, int color, boolean overrideContext) {
        outline(createProjection(), x, y, width, height, radius, radius, radius, radius, thickness, color,
                overrideContext);
    }

    public static void outline(DrawContext context, float x, float y, float width, float height, float tl, float tr,
            float br, float bl,
            float thickness, int color, boolean overrideContext) {
        outline(createProjection(), x, y, width, height, tl, tr, br, bl, thickness, color, overrideContext);
    }

    public static void outline(DrawContext context, float x, float y, float width, float height, float radius,
            float thickness, boolean overrideContext, int... colors) {
        outline(createProjection(), x, y, width, height, radius, radius, radius, radius, thickness, overrideContext,
                colors);
    }

    public static void outline(DrawContext context, float x, float y, float width, float height, float tl, float tr,
            float br, float bl,
            float thickness, boolean overrideContext, int... colors) {
        outline(createProjection(), x, y, width, height, tl, tr, br, bl, thickness, overrideContext, colors);
    }

    public static void outline(Matrix4f matrix, float x, float y, float width, float height, float radius,
            float thickness, int color, boolean overrideContext) {
        outline(matrix, x, y, width, height, radius, radius, radius, radius, thickness, color, overrideContext);
    }

    public static void outline(Matrix4f matrix, float x, float y, float width, float height, float tl, float tr,
            float br, float bl,
            float thickness, int color, boolean overrideContext) {
        if (overrideContext) {
            OVERRIDE_TASKS.add(
                    () -> Outline2D.draw(matrix, x, y, width, height, tl, tr, br, bl, thickness, Z_OVERRIDE, color));
            return;
        }
        Outline2D.draw(matrix, x, y, width, height, tl, tr, br, bl, thickness, Z_OVERRIDE, color);
    }

    public static void outline(Matrix4f matrix, float x, float y, float width, float height, float radius,
            float thickness, boolean overrideContext, int... colors) {
        outline(matrix, x, y, width, height, radius, radius, radius, radius, thickness, overrideContext, colors);
    }

    public static void outline(Matrix4f matrix, float x, float y, float width, float height, float tl, float tr,
            float br, float bl,
            float thickness, boolean overrideContext, int... colors) {
        if (overrideContext) {
            OVERRIDE_TASKS.add(
                    () -> Outline2D.draw(matrix, x, y, width, height, tl, tr, br, bl, thickness, Z_OVERRIDE, colors));
            return;
        }
        Outline2D.draw(matrix, x, y, width, height, tl, tr, br, bl, thickness, Z_OVERRIDE, colors);
    }

    public static void blur(DrawContext context, float x, float y, float width, float height, float radius,
            float strength, boolean overrideContext) {
        Matrix4f projection = createProjection();
        if (overrideContext) {
            OVERRIDE_TASKS.add(() -> Kawase2D.draw(projection, x, y, width, height, radius, strength, Z_OVERRIDE));
            return;
        }
        Kawase2D.draw(projection, x, y, width, height, radius, strength, Z_OVERRIDE);
    }

    public static void arc(DrawContext context, float x, float y, float size, float thickness, float degree,
            float rotation, int color, boolean overrideContext) {
        arc(createProjection(), x, y, size, thickness, degree, rotation, color, overrideContext);
    }

    public static void arc(DrawContext context, float x, float y, float size, float thickness, float degree,
            float rotation, boolean overrideContext, int... colors) {
        arc(createProjection(), x, y, size, thickness, degree, rotation, overrideContext, colors);
    }

    public static void arc(Matrix4f matrix, float x, float y, float size, float thickness, float degree, float rotation,
            int color, boolean overrideContext) {
        if (overrideContext) {
            OVERRIDE_TASKS.add(() -> Arc2D.draw(matrix, x, y, size, thickness, degree, rotation, Z_OVERRIDE, color));
            return;
        }
        Arc2D.draw(matrix, x, y, size, thickness, degree, rotation, Z_OVERRIDE, color);
    }

    public static void arc(Matrix4f matrix, float x, float y, float size, float thickness, float degree, float rotation,
            boolean overrideContext, int... colors) {
        if (overrideContext) {
            OVERRIDE_TASKS.add(() -> Arc2D.draw(matrix, x, y, size, thickness, degree, rotation, Z_OVERRIDE, colors));
            return;
        }
        Arc2D.draw(matrix, x, y, size, thickness, degree, rotation, Z_OVERRIDE, colors);
    }

    public static void arcOutline(DrawContext context, float x, float y, float size, float arcThickness,
            float degree, float rotation, float outlineThickness, int fillColor, int outlineColor,
            boolean overrideContext) {
        arcOutline(createProjection(), x, y, size, arcThickness, degree, rotation, outlineThickness, fillColor,
                outlineColor, overrideContext);
    }

    public static void arcOutline(Matrix4f matrix, float x, float y, float size, float arcThickness,
            float degree, float rotation, float outlineThickness, int fillColor, int outlineColor,
            boolean overrideContext) {
        if (overrideContext) {
            OVERRIDE_TASKS.add(() -> ArcOutline2D.draw(matrix, x, y, size, arcThickness, degree, rotation,
                    outlineThickness, fillColor, outlineColor, Z_OVERRIDE));
            return;
        }
        ArcOutline2D.draw(matrix, x, y, size, arcThickness, degree, rotation, outlineThickness, fillColor, outlineColor,
                Z_OVERRIDE);
    }

    public static void image(DrawContext context, float x, float y, float size, Identifier texture, int color,
            float radius, boolean overrideContext) {
        image(createProjection(), x, y, size, texture, color, radius, overrideContext);
    }

    public static void image(Matrix4f matrix, float x, float y, float size, Identifier texture, int color, float radius,
            boolean overrideContext) {
        var client = MinecraftClient.getInstance();
        var tex = client.getTextureManager().getTexture(texture);
        if (tex != null) {
            if (overrideContext) {
                OVERRIDE_TASKS.add(
                        () -> Texture2D.draw(matrix, x, y, size, tex.getGlTextureView(), color, radius, Z_OVERRIDE));
                return;
            }
            Texture2D.draw(matrix, x, y, size, tex.getGlTextureView(), color, radius, Z_OVERRIDE);
        }
    }

    public static void gif(DrawContext context, float x, float y, float size, String path, int color, float radius,
            boolean overrideContext) {
        gif(createProjection(), x, y, size, path, color, radius, overrideContext);
    }

    public static void gif(Matrix4f matrix, float x, float y, float size, String path, int color, float radius,
            boolean overrideContext) {
        if (overrideContext) {
            OVERRIDE_TASKS.add(() -> Gif2D.draw(matrix, x, y, size, path, color, radius, Z_OVERRIDE));
            return;
        }
        Gif2D.draw(matrix, x, y, size, path, color, radius, Z_OVERRIDE);
    }

    public static void glow(DrawContext context, float x, float y, float size, int color, boolean overrideContext) {
        glow(createProjection(), x, y, size, color, overrideContext);
    }

    public static void glow(Matrix4f matrix, float x, float y, float size, int color, boolean overrideContext) {
        if (overrideContext) {
            OVERRIDE_TASKS.add(() -> Glow2D.draw(matrix, x, y, size, color, Z_OVERRIDE));
            return;
        }
        Glow2D.draw(matrix, x, y, size, color, Z_OVERRIDE);
    }

    public static void glowOutline(float x, float y, float width, float height,
            float thickness, int color, float radius, float progress, float baseAlpha) {
        GlowOutline2D.draw(createProjection(), x, y, width, height, thickness, color, radius, progress, baseAlpha,
                Z_OVERRIDE);
    }

    public static void glowOutline(DrawContext context, float x, float y, float width, float height,
            float thickness, int color, float radius, float progress, float baseAlpha,
            boolean overrideContext) {
        glowOutline(createProjection(), x, y, width, height, thickness, color, radius, progress, baseAlpha,
                overrideContext);
    }

    public static void glowOutline(Matrix4f matrix, float x, float y, float width, float height,
            float thickness, int color, float radius, float progress, float baseAlpha,
            boolean overrideContext) {
        if (overrideContext) {
            OVERRIDE_TASKS.add(() -> GlowOutline2D.draw(matrix, x, y, width, height, thickness, color, radius, progress,
                    baseAlpha, Z_OVERRIDE));
            return;
        }
        GlowOutline2D.draw(matrix, x, y, width, height, thickness, color, radius, progress, baseAlpha, Z_OVERRIDE);
    }

    public static void liquidGlass(DrawContext context, float x, float y, float width, float height,
            float squirt, float power, float radius, int color, boolean overrideContext) {

        Matrix4f projection = createProjection();
        float[] radii = new float[] { radius * squirt / 2.0f, radius * squirt / 2.0f, radius * squirt / 2.0f,
                radius * squirt / 2.0f };
        float globalAlpha = ((color >> 24) & 0xFF) / 255.0f;
        float fresnelPower = height == 240.0f ? 100.0f : 50.0f;
        int fresnelColor = color | 0xFF000000;
        float baseAlpha = 1.0f;
        boolean fresnelInvert = true;
        float fresnelMix = 0.0f;
        float distortStrength = power;

        if (overrideContext) {
            OVERRIDE_TASKS.add(() -> wtf.lithium.renderer.render2d.glass.LiquidGlass2D.draw(
                    projection, x, y, width, height, radii, color, globalAlpha, fresnelPower,
                    fresnelColor, baseAlpha, fresnelInvert, fresnelMix, distortStrength, squirt, Z_OVERRIDE));
            return;
        }
        wtf.lithium.renderer.render2d.glass.LiquidGlass2D.draw(
                projection, x, y, width, height, radii, color, globalAlpha, fresnelPower,
                fresnelColor, baseAlpha, fresnelInvert, fresnelMix, distortStrength, squirt, Z_OVERRIDE);
    }

    public static void taperedLine(DrawContext context, float x, float y, float width, float height,
            float leftTaper, float rightTaper, float leftRadius, float rightRadius, int color,
            boolean overrideContext) {
        taperedLine(context, x, y, width, height, leftTaper, rightTaper, leftRadius, rightRadius, color,
                overrideContext, 1.0f);
    }

    public static void taperedLine(DrawContext context, float x, float y, float width, float height,
            float leftTaper, float rightTaper, float leftRadius, float rightRadius, int color,
            boolean overrideContext, float alpha) {
        taperedLine(createProjection(), x, y, width, height, leftTaper, rightTaper, leftRadius, rightRadius, color,
                overrideContext, alpha);
    }

    public static void taperedLine(Matrix4f matrix, float x, float y, float width, float height,
            float leftTaper, float rightTaper, float leftRadius, float rightRadius, int color,
            boolean overrideContext) {
        taperedLine(matrix, x, y, width, height, leftTaper, rightTaper, leftRadius, rightRadius, color, overrideContext,
                1.0f);
    }

    public static void taperedLine(Matrix4f matrix, float x, float y, float width, float height,
            float leftTaper, float rightTaper, float leftRadius, float rightRadius, int color,
            boolean overrideContext, float alpha) {
        if (overrideContext) {
            OVERRIDE_TASKS.add(() -> TaperedLine2D.draw(matrix, x, y, width, height, height, Z_OVERRIDE,
                    leftTaper, rightTaper, leftRadius, rightRadius, color, alpha));
            return;
        }
        TaperedLine2D.draw(matrix, x, y, width, height, height, Z_OVERRIDE,
                leftTaper, rightTaper, leftRadius, rightRadius, color, alpha);
    }

    public static void addOverrideTask(Runnable task) {
        OVERRIDE_TASKS.add(task);
    }

    public static void renderOverrides(DrawContext context) {
        if (OVERRIDE_TASKS.isEmpty())
            return;

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        OVERRIDE_TASKS.forEach(Runnable::run);
        OVERRIDE_TASKS.clear();
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    public static void clearOverrideTasks() {
        OVERRIDE_TASKS.clear();
    }

    public static boolean hasOverrideTasks() {
        return !OVERRIDE_TASKS.isEmpty();
    }

    public static boolean isOverrideActive() {
        var client = MinecraftClient.getInstance();
        return client.currentScreen == null || client.currentScreen instanceof ChatScreen;
    }
}
