package wtf.lithium.renderer.render3d;

import wtf.lithium.renderer.render3d.fill.Fill3D;
import wtf.lithium.renderer.render3d.glow.Glow3D;
import wtf.lithium.renderer.render3d.line.Line3D;

import java.util.ArrayList;
import java.util.List;

public class Render3DManager {

    private static final List<Runnable> INITIALIZERS = new ArrayList<>();
    private static boolean initialized = false;

    static {
        INITIALIZERS.add(Fill3D::init);
        INITIALIZERS.add(Glow3D::init);
        INITIALIZERS.add(Line3D::init);
    }

    public static void init() {
        if (initialized)
            return;
        Fill3D.shutdown();
        Glow3D.shutdown();
        Line3D.shutdown();
        INITIALIZERS.forEach(Runnable::run);
        initialized = true;
    }

    public static boolean isInitialized() {
        return initialized;
    }
}