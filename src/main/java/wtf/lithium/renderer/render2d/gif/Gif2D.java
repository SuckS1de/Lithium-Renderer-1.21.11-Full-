package wtf.lithium.renderer.render2d.gif;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import wtf.lithium.renderer.render2d.texture.Texture2D;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Gif2D {

    private static final Map<String, GifAnimation> CACHE = new HashMap<>();

    public static void init() {
    }

    public static void draw(Matrix4f matrix, float x, float y, float size, String path, int color, float radius,
            float z) {
        GifAnimation anim = CACHE.computeIfAbsent(path, GifAnimation::new);
        if (anim.views.isEmpty())
            return;

        GpuTextureView frameView = anim.getCurrentFrame();
        if (frameView != null) {
            Texture2D.draw(matrix, x, y, size, frameView, color, radius, z);
        }
    }

    public static void shutdown() {
        CACHE.values().forEach(GifAnimation::dispose);
        CACHE.clear();
    }

    private static class GifAnimation {
        private final List<GpuTexture> textures = new ArrayList<>();
        private final List<GpuTextureView> views = new ArrayList<>();
        private final List<Integer> delays = new ArrayList<>();
        private int totalDuration = 0;

        public GifAnimation(String path) {
            try {
                Identifier id = Identifier.of(path);
                String resourcePath = String.format("/assets/%s/%s", id.getNamespace(), id.getPath());
                InputStream is = Gif2D.class.getResourceAsStream(resourcePath);
                if (is == null)
                    return;

                ImageInputStream iis = ImageIO.createImageInputStream(is);
                ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
                reader.setInput(iis);

                BufferedImage masterImage = null;
                java.awt.Graphics2D g2d = null;

                int count = reader.getNumImages(true);
                for (int i = 0; i < count; i++) {
                    BufferedImage frame = reader.read(i);
                    int delay = 100;

                    try {
                        IIOMetadata metadata = reader.getImageMetadata(i);
                        String metaFormat = metadata.getNativeMetadataFormatName();
                        IIOMetadataNode root = (IIOMetadataNode) metadata.getAsTree(metaFormat);
                        IIOMetadataNode graphicsControlExtension = getNode(root, "GraphicControlExtension");
                        if (graphicsControlExtension != null) {
                            delay = Integer.parseInt(graphicsControlExtension.getAttribute("delayTime")) * 10;
                        }
                    } catch (Exception ignored) {
                    }
                    if (delay <= 0)
                        delay = 100;

                    if (masterImage == null) {
                        masterImage = new BufferedImage(reader.getWidth(i), reader.getHeight(i),
                                BufferedImage.TYPE_INT_ARGB);
                        g2d = masterImage.createGraphics();
                        g2d.setBackground(new java.awt.Color(0, 0, 0, 0));
                    }

                    if (g2d != null) {
                        g2d.drawImage(frame, 0, 0, null);
                    }

                    NativeImage nativeImage = new NativeImage(masterImage.getWidth(), masterImage.getHeight(), false);
                    for (int dy = 0; dy < masterImage.getHeight(); dy++) {
                        for (int dx = 0; dx < masterImage.getWidth(); dx++) {
                            int argb = masterImage.getRGB(dx, dy);
                            int r = (argb >> 16) & 0xFF;
                            int g = (argb >> 8) & 0xFF;
                            int b = argb & 0xFF;
                            int abgr = (0xFF << 24) | (b << 16) | (g << 8) | r;
                            nativeImage.setColor(dx, dy, abgr);
                        }
                    }

                    final int frameIndex = i;
                    GpuTexture texture = RenderSystem.getDevice().createTexture(
                            () -> "gif_frame_" + frameIndex,
                            GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_COPY_DST,
                            TextureFormat.RGBA8,
                            masterImage.getWidth(), masterImage.getHeight(), 1, 1);

                    RenderSystem.getDevice().createCommandEncoder().writeToTexture(texture, nativeImage);
                    GpuTextureView view = RenderSystem.getDevice().createTextureView(texture);

                    textures.add(texture);
                    views.add(view);
                    delays.add(delay);
                    totalDuration += delay;
                    nativeImage.close();
                }
                if (g2d != null)
                    g2d.dispose();
                reader.dispose();
                iis.close();
                is.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private IIOMetadataNode getNode(IIOMetadataNode root, String nodeName) {
            int nNodes = root.getLength();
            for (int i = 0; i < nNodes; i++) {
                if (root.item(i).getNodeName().equalsIgnoreCase(nodeName)) {
                    return (IIOMetadataNode) root.item(i);
                }
            }
            return null;
        }

        public GpuTextureView getCurrentFrame() {
            if (views.isEmpty())
                return null;
            if (totalDuration == 0)
                return views.get(0);

            long time = System.currentTimeMillis() % totalDuration;
            long current = 0;
            for (int i = 0; i < views.size(); i++) {
                current += delays.get(i);
                if (time < current) {
                    return views.get(i);
                }
            }
            return views.get(views.size() - 1);
        }

        public void dispose() {
            views.forEach(GpuTextureView::close);
            textures.forEach(GpuTexture::close);
            views.clear();
            textures.clear();
        }
    }
}
