package com.giantworm.client.render;

import com.giantworm.GiantWormMod;
import com.giantworm.entity.GiantEarthwormEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class GiantEarthwormEntityRenderer extends MobEntityRenderer<GiantEarthwormEntity, GiantEarthwormEntityModel> {

    private static final Identifier TEXTURE = Identifier.of(GiantWormMod.MOD_ID, "textures/entity/giant_earthworm.png");

    public GiantEarthwormEntityRenderer(EntityRendererFactory.Context context) {
        // No shadow - worms crawl on ground, shadow not needed
        // Vanilla MC doesn't support elongated shadows
        super(context, new GiantEarthwormEntityModel(context.getPart(GiantEarthwormEntityModel.LAYER)), 0.0f);
    }

    @Override
    public Identifier getTexture(GiantEarthwormEntity entity) {
        return TEXTURE;
    }
}
