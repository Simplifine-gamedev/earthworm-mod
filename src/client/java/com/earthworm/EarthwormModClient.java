package com.earthworm;

import com.earthworm.client.render.EarthwormEntityModel;
import com.earthworm.client.render.EarthwormEntityRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class EarthwormModClient implements ClientModInitializer {
    public static final EntityModelLayer EARTHWORM_LAYER = new EntityModelLayer(
            Identifier.of(EarthwormMod.MOD_ID, "earthworm"), "main");

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(EarthwormMod.EARTHWORM, EarthwormEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(EARTHWORM_LAYER, EarthwormEntityModel::getTexturedModelData);
    }
}
