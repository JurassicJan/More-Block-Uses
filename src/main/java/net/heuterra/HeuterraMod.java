package net.heuterra;

import net.fabricmc.api.ModInitializer;

public class HeuterraMod implements ModInitializer {
	public static final String MOD_ID = "heuterra";

	@Override
	public void onInitialize() {
		ModBlocks.register();
		ModItems.register();
		ModEntities.register();
		RibbonHandler.register();
	}
}
