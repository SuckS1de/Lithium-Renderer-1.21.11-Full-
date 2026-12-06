package wtf.lithium;

import net.fabricmc.api.ModInitializer;

import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import wtf.lithium.renderer.RenderLoader;

public class Lithium implements ModInitializer {
	@Override
	public void onInitialize() {
		RenderLoader.register();
	}
}
