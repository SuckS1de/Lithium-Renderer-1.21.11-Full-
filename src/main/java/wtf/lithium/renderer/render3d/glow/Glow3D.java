package wtf.lithium.renderer.render3d.glow;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.Camera;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

public class Glow3D {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static RenderPipeline pipeline;
    private static GpuBuffer uniformBuffer;
    private static GpuBuffer vertexBuffer;
    private static final int UNIFORM_SIZE = 128;
    private static final int MAX_GLOWS = 512;
    private static final int VERTEX_SIZE = 24;

    private static final List<float[]> glows = new ArrayList<>();
    private static Matrix4f projectionMatrix = new Matrix4f();
    private static Matrix4f viewMatrix = new Matrix4f();
    private static boolean ignoreDepth = false;

    public static void init() {
        if (pipeline != null)
            return;

        try {
            VertexFormat format = VertexFormat.builder()
                    .add("inPosition", VertexFormatElement.POSITION)
                    .add("inColor", VertexFormatElement.COLOR)
                    .add("inUV", VertexFormatElement.UV)
                    .build();

            pipeline = RenderPipeline.builder()
                    .withLocation(Identifier.of("lithium", "3d/glow3d"))
                    .withVertexShader(Identifier.of("lithium", "3d/glow3d_vertex"))
                    .withFragmentShader(Identifier.of("lithium", "3d/glow3d_fragment"))
                    .withVertexFormat(format, VertexFormat.DrawMode.TRIANGLES)
                    .withUniform("Uniforms", UniformType.UNIFORM_BUFFER)
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                    .withCull(false)
                    .withDepthWrite(false)
                    .build();

            uniformBuffer = RenderSystem.getDevice().createBuffer(
                    () -> "Glow3D Uniforms",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST,
                    UNIFORM_SIZE);

            vertexBuffer = RenderSystem.getDevice().createBuffer(
                    () -> "Glow3D Vertices",
                    GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST,
                    MAX_GLOWS * 6 * VERTEX_SIZE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void setMatrices(Matrix4f projection, Matrix4f view) {
        projectionMatrix = new Matrix4f(projection);
        viewMatrix = new Matrix4f(view);
    }

    public static Vec3d getCameraPos() {
        Camera camera = mc.gameRenderer.getCamera();
        return camera.getCameraPos();
    }

    public static void begin() {
        begin(false);
    }

    public static void begin(boolean ignore) {
        if (pipeline == null)
            init();
        glows.clear();
        ignoreDepth = ignore;
    }

    public static void glow(double x, double y, double z, float size, int color, float alpha) {
        glow(x, y, z, size, color, alpha, 1.0f);
    }

    public static void glow(double x, double y, double z, float size, int color, float alpha, float intensity) {
        Vec3d cam = getCameraPos();
        float rx = (float) (x - cam.x);
        float ry = (float) (y - cam.y);
        float rz = (float) (z - cam.z);

        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;

        glows.add(new float[] { rx, ry, rz, size, r, g, b, alpha * intensity, 0 });
    }

    public static void core(double x, double y, double z, float size, int color, float alpha) {
        Vec3d cam = getCameraPos();
        float rx = (float) (x - cam.x);
        float ry = (float) (y - cam.y);
        float rz = (float) (z - cam.z);

        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;

        glows.add(new float[] { rx, ry, rz, size * 1.8f, r, g, b, alpha, 1 });
    }

    public static void end() {
        if (pipeline == null || uniformBuffer == null || vertexBuffer == null)
            return;
        if (glows.isEmpty())
            return;

        Matrix4f combined = new Matrix4f(projectionMatrix).mul(viewMatrix);
        Matrix4f viewInv = new Matrix4f(viewMatrix).invert();

        float rightX = viewInv.m00();
        float rightY = viewInv.m01();
        float rightZ = viewInv.m02();
        float upX = viewInv.m10();
        float upY = viewInv.m11();
        float upZ = viewInv.m12();

        ByteBuffer uniformData = MemoryUtil.memAlloc(UNIFORM_SIZE);
        putMatrix(uniformData, combined);
        uniformData.flip();

        int glowCount = Math.min(glows.size(), MAX_GLOWS);
        ByteBuffer vertexData = MemoryUtil.memAlloc(glowCount * 6 * VERTEX_SIZE);

        float[][] uvs = { { -1, -1 }, { 1, -1 }, { 1, 1 }, { -1, -1 }, { 1, 1 }, { -1, 1 } };

        for (int i = 0; i < glowCount; i++) {
            float[] glow = glows.get(i);
            float cx = glow[0], cy = glow[1], cz = glow[2];
            float size = glow[3];
            float r = glow[4], g = glow[5], b = glow[6], a = glow[7];
            float isCore = glow[8];

            float alphaWithCore = isCore > 0.5f ? Math.min(1.0f, a * 1.5f) : a;

            for (int v = 0; v < 6; v++) {
                float u = uvs[v][0];
                float vv = uvs[v][1];

                float px = cx + (rightX * u + upX * vv) * size;
                float py = cy + (rightY * u + upY * vv) * size;
                float pz = cz + (rightZ * u + upZ * vv) * size;

                vertexData.putFloat(px).putFloat(py).putFloat(pz);
                vertexData.put((byte) (r * 255)).put((byte) (g * 255)).put((byte) (b * 255))
                        .put((byte) (alphaWithCore * 255));
                vertexData.putFloat(u).putFloat(vv);
            }
        }
        vertexData.flip();

        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        encoder.writeToBuffer(uniformBuffer.slice(), uniformData);
        encoder.writeToBuffer(vertexBuffer.slice(), vertexData);

        MemoryUtil.memFree(uniformData);
        MemoryUtil.memFree(vertexData);

        Framebuffer framebuffer = mc.getFramebuffer();

        try (RenderPass pass = encoder.createRenderPass(
                () -> "Glow3D",
                framebuffer.getColorAttachmentView(),
                OptionalInt.empty(),
                framebuffer.getDepthAttachmentView(),
                ignoreDepth ? OptionalDouble.of(1.0) : OptionalDouble.empty())) {
            pass.setPipeline(pipeline);
            pass.setUniform("Uniforms", uniformBuffer);
            pass.setVertexBuffer(0, vertexBuffer);
            pass.draw(0, glowCount * 6);
        }

        glows.clear();
    }

    private static void putMatrix(ByteBuffer buffer, Matrix4f matrix) {
        buffer.putFloat(matrix.m00()).putFloat(matrix.m01()).putFloat(matrix.m02()).putFloat(matrix.m03());
        buffer.putFloat(matrix.m10()).putFloat(matrix.m11()).putFloat(matrix.m12()).putFloat(matrix.m13());
        buffer.putFloat(matrix.m20()).putFloat(matrix.m21()).putFloat(matrix.m22()).putFloat(matrix.m23());
        buffer.putFloat(matrix.m30()).putFloat(matrix.m31()).putFloat(matrix.m32()).putFloat(matrix.m33());
    }

    public static void shutdown() {
        if (uniformBuffer != null) {
            uniformBuffer.close();
            uniformBuffer = null;
        }
        if (vertexBuffer != null) {
            vertexBuffer.close();
            vertexBuffer = null;
        }
    }
}
