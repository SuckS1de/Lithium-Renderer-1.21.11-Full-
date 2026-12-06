
package wtf.lithium.renderer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import wtf.lithium.renderer.msdf.MsdfManager;
import wtf.lithium.renderer.render2d.Render2DManager;
import wtf.lithium.renderer.render3d.Render3DManager;

public final class RenderLoader {

    private static boolean initialized = false;

    private RenderLoader() {
    }

    public static void register() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> init());
    }

    public static void init() {
        if (initialized) {
            return;
        }

        Render2DManager.init();
        Render3DManager.init();
        MsdfManager.init();

        initialized = true;
        System.out.print("Lithium Renderer >>> Renderer successful loaded!");
    }

    public static boolean isInitialized() {
        return initialized;
    }
}
