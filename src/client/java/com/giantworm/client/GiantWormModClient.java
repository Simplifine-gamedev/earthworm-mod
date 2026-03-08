package com.giantworm.client;

import com.giantworm.GiantWormMod;
import com.giantworm.client.render.GiantEarthwormEntityModel;
import com.giantworm.client.render.GiantEarthwormEntityRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class GiantWormModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(GiantEarthwormEntityModel.LAYER, GiantEarthwormEntityModel::getTexturedModelData);
        EntityRendererRegistry.register(GiantWormMod.GIANT_EARTHWORM, GiantEarthwormEntityRenderer::new);
    }
}
