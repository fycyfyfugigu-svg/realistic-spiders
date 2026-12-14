package com.realspiders.client;

import com.realspiders.ModEntities;
import com.realspiders.SpiderSpecies;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class RealisticSpidersClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(RealisticSpiderModel.LAYER, RealisticSpiderModel::getTexturedModelData);

		for (SpiderSpecies species : SpiderSpecies.values()) {
			EntityRendererRegistry.register(ModEntities.TYPES.get(species),
				context -> new RealisticSpiderRenderer(context, species));
		}
	}
}
