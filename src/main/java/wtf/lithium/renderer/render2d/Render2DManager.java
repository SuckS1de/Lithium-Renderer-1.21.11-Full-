package wtf.lithium.renderer.render2d;

import wtf.lithium.renderer.render2d.gif.Gif2D;
import wtf.lithium.renderer.render2d.texture.Texture2D;
import wtf.lithium.renderer.render2d.arc.Arc2D;
import wtf.lithium.renderer.render2d.arc.ArcOutline2D;
import wtf.lithium.renderer.render2d.blur.Kawase2D;
import wtf.lithium.renderer.msdf.Msdf2D;
import wtf.lithium.renderer.msdf.MsdfGlow2D;
import wtf.lithium.renderer.msdf.MsdfRegistry;
import wtf.lithium.renderer.render2d.outline.Outline2D;
import wtf.lithium.renderer.render2d.rectangle.Rectangle2D;
import wtf.lithium.renderer.render2d.glow.Glow2D;
import wtf.lithium.renderer.render2d.glass.LiquidGlass2D;
import wtf.lithium.renderer.render2d.line.TaperedLine2D;

import java.util.ArrayList;
import java.util.List;

public class Render2DManager {

    private static final List<Runnable> INITIALIZERS = new ArrayList<>();
    private static boolean initialized = false;

    static {
        INITIALIZERS.add(Rectangle2D::init);
        INITIALIZERS.add(Outline2D::init);
        INITIALIZERS.add(Kawase2D::init);
        INITIALIZERS.add(Arc2D::init);
        INITIALIZERS.add(ArcOutline2D::init);
        INITIALIZERS.add(Texture2D::init);
        INITIALIZERS.add(Gif2D::init);
        INITIALIZERS.add(Glow2D::init);
        INITIALIZERS.add(Msdf2D::init);
        INITIALIZERS.add(MsdfGlow2D::init);
        INITIALIZERS.add(MsdfRegistry::init);
        INITIALIZERS.add(LiquidGlass2D::init);
        INITIALIZERS.add(TaperedLine2D::init);
    }

    public static void init() {
        if (initialized)
            return;
        Texture2D.shutdown();
        Gif2D.shutdown();
        Msdf2D.shutdown();
        Arc2D.shutdown();
        LiquidGlass2D.shutdown();
        INITIALIZERS.forEach(Runnable::run);
        initialized = true;
    }

    public static boolean isInitialized() {
        return initialized;
    }
}