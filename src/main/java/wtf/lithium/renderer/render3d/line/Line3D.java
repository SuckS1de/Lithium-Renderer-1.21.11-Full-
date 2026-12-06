package wtf.lithium.renderer.render3d.line;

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

public class Line3D {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static RenderPipeline pipeline;
    private static GpuBuffer uniformBuffer;
    private static GpuBuffer vertexBuffer;
    private static final int UNIFORM_SIZE = 256;
    private static final int MAX_VERTICES = 8192;
    private static final int VERTEX_SIZE = 16;

    private static final List<float[]> vertices = new ArrayList<>();
    private static Matrix4f combinedMatrix;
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
                    .build();

            pipeline = RenderPipeline.builder()
                    .withLocation(Identifier.of("lithium", "3d/line3d"))
                    .withVertexShader(Identifier.of("lithium", "3d/line3d_vertex"))
                    .withFragmentShader(Identifier.of("lithium", "3d/line3d_fragment"))
                    .withVertexFormat(format, VertexFormat.DrawMode.DEBUG_LINES)
                    .withUniform("Uniforms", UniformType.UNIFORM_BUFFER)
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
                    .withCull(false)
                    .withDepthWrite(false)
                    .build();

            uniformBuffer = RenderSystem.getDevice().createBuffer(
                    () -> "Line3D Uniforms",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST,
                    UNIFORM_SIZE);

            vertexBuffer = RenderSystem.getDevice().createBuffer(
                    () -> "Line3D Vertices",
                    GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST,
                    MAX_VERTICES * VERTEX_SIZE);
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
        vertices.clear();
        combinedMatrix = new Matrix4f(projectionMatrix).mul(viewMatrix);
        ignoreDepth = ignore;
    }

    public static void line(float x1, float y1, float z1, float x2, float y2, float z2, int color, float alpha) {
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;
        vertices.add(new float[] { x1, y1, z1, r, g, b, alpha });
        vertices.add(new float[] { x2, y2, z2, r, g, b, alpha });
    }

    public static void box(double x, double y, double z, float size, int color, float alpha) {
        Vec3d cam = getCameraPos();
        float rx = (float) (x - cam.x);
        float ry = (float) (y - cam.y);
        float rz = (float) (z - cam.z);

        float h = size / 2.0f;
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;

        addLine(rx - h, ry - h, rz - h, rx + h, ry - h, rz - h, r, g, b, alpha);
        addLine(rx + h, ry - h, rz - h, rx + h, ry - h, rz + h, r, g, b, alpha);
        addLine(rx + h, ry - h, rz + h, rx - h, ry - h, rz + h, r, g, b, alpha);
        addLine(rx - h, ry - h, rz + h, rx - h, ry - h, rz - h, r, g, b, alpha);

        addLine(rx - h, ry + h, rz - h, rx + h, ry + h, rz - h, r, g, b, alpha);
        addLine(rx + h, ry + h, rz - h, rx + h, ry + h, rz + h, r, g, b, alpha);
        addLine(rx + h, ry + h, rz + h, rx - h, ry + h, rz + h, r, g, b, alpha);
        addLine(rx - h, ry + h, rz + h, rx - h, ry + h, rz - h, r, g, b, alpha);

        addLine(rx - h, ry - h, rz - h, rx - h, ry + h, rz - h, r, g, b, alpha);
        addLine(rx + h, ry - h, rz - h, rx + h, ry + h, rz - h, r, g, b, alpha);
        addLine(rx + h, ry - h, rz + h, rx + h, ry + h, rz + h, r, g, b, alpha);
        addLine(rx - h, ry - h, rz + h, rx - h, ry + h, rz + h, r, g, b, alpha);
    }

    public static void rotatedBox(double x, double y, double z, float size, float rotY, float rotX, int color,
            float alpha) {
        Vec3d cam = getCameraPos();
        float rx = (float) (x - cam.x);
        float ry = (float) (y - cam.y);
        float rz = (float) (z - cam.z);

        float h = size / 2.0f;
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;

        float[][] corners = {
                { -h, -h, -h }, { h, -h, -h }, { h, -h, h }, { -h, -h, h },
                { -h, h, -h }, { h, h, -h }, { h, h, h }, { -h, h, h }
        };

        float cosY = (float) Math.cos(Math.toRadians(rotY));
        float sinY = (float) Math.sin(Math.toRadians(rotY));
        float cosX = (float) Math.cos(Math.toRadians(rotX));
        float sinX = (float) Math.sin(Math.toRadians(rotX));

        for (float[] corner : corners) {
            float cx = corner[0], cy = corner[1], cz = corner[2];
            float tempX = cx * cosY - cz * sinY;
            float tempZ = cx * sinY + cz * cosY;
            cx = tempX;
            cz = tempZ;
            float tempY = cy * cosX - cz * sinX;
            tempZ = cy * sinX + cz * cosX;
            cy = tempY;
            corner[0] = cx + rx;
            corner[1] = cy + ry;
            corner[2] = tempZ + rz;
        }

        int[][] edges = {
                { 0, 1 }, { 1, 2 }, { 2, 3 }, { 3, 0 },
                { 4, 5 }, { 5, 6 }, { 6, 7 }, { 7, 4 },
                { 0, 4 }, { 1, 5 }, { 2, 6 }, { 3, 7 }
        };

        for (int[] edge : edges) {
            float[] p1 = corners[edge[0]];
            float[] p2 = corners[edge[1]];
            addLine(p1[0], p1[1], p1[2], p2[0], p2[1], p2[2], r, g, b, alpha);
        }
    }

    public static void diamond(double x, double y, double z, float size, int color, float alpha) {
        Vec3d cam = getCameraPos();
        float rx = (float) (x - cam.x);
        float ry = (float) (y - cam.y);
        float rz = (float) (z - cam.z);

        float h = size / 2.0f;
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;

        float[] top = { rx, ry + h, rz };
        float[] bottom = { rx, ry - h, rz };
        float[] front = { rx, ry, rz + h };
        float[] back = { rx, ry, rz - h };
        float[] left = { rx - h, ry, rz };
        float[] right = { rx + h, ry, rz };

        addLine(top[0], top[1], top[2], front[0], front[1], front[2], r, g, b, alpha);
        addLine(top[0], top[1], top[2], back[0], back[1], back[2], r, g, b, alpha);
        addLine(top[0], top[1], top[2], left[0], left[1], left[2], r, g, b, alpha);
        addLine(top[0], top[1], top[2], right[0], right[1], right[2], r, g, b, alpha);
        addLine(bottom[0], bottom[1], bottom[2], front[0], front[1], front[2], r, g, b, alpha);
        addLine(bottom[0], bottom[1], bottom[2], back[0], back[1], back[2], r, g, b, alpha);
        addLine(bottom[0], bottom[1], bottom[2], left[0], left[1], left[2], r, g, b, alpha);
        addLine(bottom[0], bottom[1], bottom[2], right[0], right[1], right[2], r, g, b, alpha);
        addLine(front[0], front[1], front[2], left[0], left[1], left[2], r, g, b, alpha);
        addLine(front[0], front[1], front[2], right[0], right[1], right[2], r, g, b, alpha);
        addLine(back[0], back[1], back[2], left[0], left[1], left[2], r, g, b, alpha);
        addLine(back[0], back[1], back[2], right[0], right[1], right[2], r, g, b, alpha);
    }

    public static void rotatedDiamond(double x, double y, double z, float size, float rotY, float rotX, int color,
            float alpha) {
        Vec3d cam = getCameraPos();
        float rx = (float) (x - cam.x);
        float ry = (float) (y - cam.y);
        float rz = (float) (z - cam.z);

        float h = size / 2.0f;
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;

        float[][] corners = {
                { 0, h, 0 },
                { 0, -h, 0 },
                { 0, 0, h },
                { 0, 0, -h },
                { -h, 0, 0 },
                { h, 0, 0 }
        };

        float cosY = (float) Math.cos(Math.toRadians(rotY));
        float sinY = (float) Math.sin(Math.toRadians(rotY));
        float cosX = (float) Math.cos(Math.toRadians(rotX));
        float sinX = (float) Math.sin(Math.toRadians(rotX));

        for (float[] corner : corners) {
            float cx = corner[0], cy = corner[1], cz = corner[2];
            float tempX = cx * cosY - cz * sinY;
            float tempZ = cx * sinY + cz * cosY;
            cx = tempX;
            cz = tempZ;
            float tempY = cy * cosX - cz * sinX;
            tempZ = cy * sinX + cz * cosX;
            cy = tempY;
            corner[0] = cx + rx;
            corner[1] = cy + ry;
            corner[2] = tempZ + rz;
        }

        int[][] edges = {
                { 0, 2 }, { 0, 3 }, { 0, 4 }, { 0, 5 },
                { 1, 2 }, { 1, 3 }, { 1, 4 }, { 1, 5 },
                { 2, 4 }, { 2, 5 }, { 3, 4 }, { 3, 5 }
        };

        for (int[] edge : edges) {
            float[] p1 = corners[edge[0]];
            float[] p2 = corners[edge[1]];
            addLine(p1[0], p1[1], p1[2], p2[0], p2[1], p2[2], r, g, b, alpha);
        }
    }

    private static void addLine(float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b,
            float a) {
        vertices.add(new float[] { x1, y1, z1, r, g, b, a });
        vertices.add(new float[] { x2, y2, z2, r, g, b, a });
    }

    public static void end() {
        if (pipeline == null || uniformBuffer == null || vertexBuffer == null)
            return;
        if (vertices.isEmpty())
            return;

        ByteBuffer uniformData = MemoryUtil.memAlloc(UNIFORM_SIZE);
        putMatrix(uniformData, combinedMatrix);
        Matrix4f identity = new Matrix4f().identity();
        putMatrix(uniformData, identity);
        uniformData.flip();

        int vertexCount = Math.min(vertices.size(), MAX_VERTICES);
        ByteBuffer vertexData = MemoryUtil.memAlloc(vertexCount * VERTEX_SIZE);

        for (int i = 0; i < vertexCount; i++) {
            float[] v = vertices.get(i);
            vertexData.putFloat(v[0]).putFloat(v[1]).putFloat(v[2]);
            vertexData.put((byte) (v[3] * 255)).put((byte) (v[4] * 255)).put((byte) (v[5] * 255))
                    .put((byte) (v[6] * 255));
        }
        vertexData.flip();

        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        encoder.writeToBuffer(uniformBuffer.slice(), uniformData);
        encoder.writeToBuffer(vertexBuffer.slice(), vertexData);

        MemoryUtil.memFree(uniformData);
        MemoryUtil.memFree(vertexData);

        Framebuffer framebuffer = mc.getFramebuffer();

        try (RenderPass pass = encoder.createRenderPass(
                () -> "Line3D",
                framebuffer.getColorAttachmentView(),
                OptionalInt.empty(),
                framebuffer.getDepthAttachmentView(),
                ignoreDepth ? OptionalDouble.of(1.0) : OptionalDouble.empty())) {
            pass.setPipeline(pipeline);
            pass.setUniform("Uniforms", uniformBuffer);
            pass.setVertexBuffer(0, vertexBuffer);
            pass.draw(0, vertexCount);
        }

        vertices.clear();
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
