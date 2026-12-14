package com.realspiders;

import net.fabricmc.api.ModInitializer;

public class RealisticSpiders implements ModInitializer {
	public static final String MOD_ID = "realspiders";

	@Override
	public void onInitialize() {
		ModEntities.register();
	}
}
