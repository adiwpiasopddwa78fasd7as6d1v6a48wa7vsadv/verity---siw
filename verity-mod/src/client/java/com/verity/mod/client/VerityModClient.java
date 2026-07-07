package com.verity.mod.client;

import com.verity.mod.entity.ModEntities;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class VerityModClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(
				VerityEntityModel.LAYER, VerityEntityModel::getTexturedModelData);

		EntityRendererRegistry.register(ModEntities.VERITY, VerityEntityRenderer::new);
	}
}
