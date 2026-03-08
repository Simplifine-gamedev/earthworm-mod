package com.earthworm.client.render;

import com.earthworm.EarthwormMod;
import com.earthworm.EarthwormModClient;
import com.earthworm.entity.EarthwormEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class EarthwormEntityRenderer extends MobEntityRenderer<EarthwormEntity, EarthwormEntityModel> {

    private static final Identifier TEXTURE = Identifier.of(EarthwormMod.MOD_ID, "textures/entity/earthworm.png");

    public EarthwormEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new EarthwormEntityModel(context.getPart(EarthwormModClient.EARTHWORM_LAYER)), 0.0f);
    }

    @Override
    public Identifier getTexture(EarthwormEntity entity) {
        return TEXTURE;
    }
}
