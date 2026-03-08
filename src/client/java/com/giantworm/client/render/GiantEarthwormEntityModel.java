package com.giantworm.client.render;

import com.giantworm.entity.GiantEarthwormEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class GiantEarthwormEntityModel extends EntityModel<GiantEarthwormEntity> {

    public static final EntityModelLayer LAYER = new EntityModelLayer(
            Identifier.of("giantworm", "giant_earthworm"), "main"
    );

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body1;
    private final ModelPart body2;
    private final ModelPart body3;
    private final ModelPart body4;
    private final ModelPart tail;
    private final ModelPart eyeLeft;
    private final ModelPart eyeRight;

    public GiantEarthwormEntityModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body1 = head.getChild("body1");
        this.body2 = body1.getChild("body2");
        this.body3 = body2.getChild("body3");
        this.body4 = body3.getChild("body4");
        this.tail = body4.getChild("tail");
        this.eyeLeft = head.getChild("eye_l");
        this.eyeRight = head.getChild("eye_r");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();

        ModelPartData headData = modelPartData.addChild("head",
                ModelPartBuilder.create()
                        .uv(10, 10).cuboid(-2.5F, -4.0F, -5.0F, 5.0F, 4.0F, 5.0F),
                ModelTransform.pivot(0.0F, 22.0F, 0.0F));

        headData.addChild("snout",
                ModelPartBuilder.create()
                        .uv(20, 10).cuboid(-2.0F, -3.5F, -8.0F, 4.0F, 3.0F, 3.0F),
                ModelTransform.NONE);

        headData.addChild("eye_l",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-2.0F, -4.5F, -6.0F, 1.0F, 1.0F, 1.0F),
                ModelTransform.NONE);

        headData.addChild("eye_r",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(1.0F, -4.5F, -6.0F, 1.0F, 1.0F, 1.0F),
                ModelTransform.NONE);

        ModelPartData body1Data = headData.addChild("body1",
                ModelPartBuilder.create()
                        .uv(30, 10).cuboid(-2.5F, -4.0F, 0.0F, 5.0F, 4.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData body2Data = body1Data.addChild("body2",
                ModelPartBuilder.create()
                        .uv(30, 20).cuboid(-2.5F, -4.0F, 0.0F, 5.0F, 4.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 6.0F));

        ModelPartData body3Data = body2Data.addChild("body3",
                ModelPartBuilder.create()
                        .uv(30, 30).cuboid(-2.5F, -4.0F, 0.0F, 5.0F, 4.0F, 6.0F),
                ModelTransform.pivot(0.0F, 0.0F, 6.0F));

        ModelPartData body4Data = body3Data.addChild("body4",
                ModelPartBuilder.create()
                        .uv(40, 10).cuboid(-2.0F, -3.5F, 0.0F, 4.0F, 3.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 6.0F));

        body4Data.addChild("tail",
                ModelPartBuilder.create()
                        .uv(50, 10).cuboid(-1.5F, -3.0F, 0.0F, 3.0F, 2.0F, 5.0F),
                ModelTransform.pivot(0.0F, 0.0F, 5.0F));

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public void setAngles(GiantEarthwormEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        // Reset ALL rotations and positions to flat
        head.yaw = 0;
        head.pitch = 0;
        head.pivotY = 22.0F;
        body1.yaw = 0;
        body1.pitch = 0;
        body1.pivotY = 0;
        body2.yaw = 0;
        body2.pitch = 0;
        body2.pivotY = 0;
        body3.yaw = 0;
        body3.pitch = 0;
        body3.pivotY = 0;
        body4.yaw = 0;
        body4.pitch = 0;
        body4.pivotY = 0;
        tail.yaw = 0;
        tail.pitch = 0;
        tail.pivotY = 0;
        
        // Reset eye scale
        eyeLeft.yScale = 1.0F;
        eyeRight.yScale = 1.0F;

        // Check if burrowing
        boolean burrowed = entity.isBurrowed();
        int burrowTicks = entity.getBurrowTicks();

        if (burrowed) {
            // Burrowing animation - sink into ground
            if (burrowTicks < 30) {
                float sinkProgress = burrowTicks / 30.0F;
                head.pivotY = 22.0F + sinkProgress * 8.0F;
                head.pitch = sinkProgress * 0.8F;
                body1.pitch = sinkProgress * 0.6F;
                body2.pitch = sinkProgress * 0.4F;
                body3.pitch = sinkProgress * 0.2F;
            } else {
                head.pivotY = 30.0F;
            }
        } else {
            // Above ground - check if moving
            // limbDistance > 0 means the entity is moving
            boolean isMoving = limbDistance > 0.01F;
            
            // Head follows look direction
            head.yaw = headYaw * 0.017453292F * 0.5F;
            head.pitch = headPitch * 0.017453292F * 0.3F;
            
            if (isMoving) {
                // MOVING - Vertical sine wave animation (up toward sky)
                float waveSpeed = 0.08F;
                float waveAmplitude = 0.5F; // Negative moves UP in model space
                float pitchAmplitude = 0.1F;
                float phaseOffset = 0.7F;
                float time = animationProgress * waveSpeed;
                
                // Body1 - use negative pivotY to move UP
                float wave1 = (float) Math.sin(time - phaseOffset);
                body1.pivotY = -wave1 * waveAmplitude; // Negative = up
                body1.pitch = wave1 * pitchAmplitude; // Pitch to smooth the curve
                
                // Body2
                float wave2 = (float) Math.sin(time - phaseOffset * 2);
                body2.pivotY = -wave2 * waveAmplitude;
                body2.pitch = wave2 * pitchAmplitude;
                
                // Body3
                float wave3 = (float) Math.sin(time - phaseOffset * 3);
                body3.pivotY = -wave3 * waveAmplitude;
                body3.pitch = wave3 * pitchAmplitude;
                
                // Body4
                float wave4 = (float) Math.sin(time - phaseOffset * 4);
                body4.pivotY = -wave4 * waveAmplitude;
                body4.pitch = wave4 * pitchAmplitude;
                
                // Tail
                float wave5 = (float) Math.sin(time - phaseOffset * 5);
                tail.pivotY = -wave5 * waveAmplitude;
                tail.pitch = wave5 * pitchAmplitude;
            }
            // If not moving, body stays flat (already reset above)
            
            // Eye blinking - always happens
            float blinkCycle = animationProgress * 0.05F;
            float blinkPhase = blinkCycle % 5.0F;
            
            if (blinkPhase < 0.15F) {
                eyeLeft.yScale = 0.1F;
                eyeRight.yScale = 0.1F;
            }
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        head.render(matrices, vertices, light, overlay, color);
    }
}
