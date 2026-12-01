package com.bryan.petrock.client.model;

import com.bryan.petrock.entity.PetRockEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class PetRockEntityModel extends SinglePartEntityModel<PetRockEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of("petrock", "pet_rock"), "main");

    private final ModelPart root;
    private final ModelPart sprite;

    public PetRockEntityModel(ModelPart root) {
        this.root = root.getChild("root");
        this.sprite = this.root.getChild("sprite");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();

        // Root at ground level (y=24 in model space = feet on ground)
        ModelPartData root = modelPartData.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));

        // Sprite quad: thicker (0.5) so it's visible from all angles even with billboard
        // Centered at origin, 1.2 wide x 1.5 tall (aspect ~4:5 for 64x32 texture)
        // UV: entire texture (0,0 to 64,32)
        root.addChild("sprite", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-0.6F, -1.5F, -0.25F, 1.2F, 1.5F, 0.5F),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        return TexturedModelData.of(modelData, 64, 32);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(PetRockEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        // Reset all rotations
        this.root.pitch = 0;
        this.root.yaw = 0;
        this.root.roll = 0;
        this.sprite.pitch = 0;
        this.sprite.yaw = 0;
        this.sprite.roll = 0;

        if (entity.isSitting()) {
            // Sentado: baja ligeramente y se inclina
            this.root.pivotY = 23.5f;
            this.root.pitch = 0.3f;
            this.root.roll = MathHelper.sin(animationProgress * 1.5f) * 0.08f;
        } else {
            this.root.pivotY = 24.0f;

            if (limbDistance > 0.1f) {
                // Caminando: balanceo lateral + rebote vertical
                float speed = 0.7f;
                this.root.roll = MathHelper.sin(limbAngle * speed) * 0.2f * limbDistance;
                this.root.pitch = MathHelper.cos(limbAngle * speed) * 0.1f * limbDistance;
                this.root.pivotY = 24.0f + MathHelper.sin(limbAngle * speed * 2) * 0.15f * limbDistance;
            } else {
                // Quieto: respiración
                this.root.pivotY = 24.0f + MathHelper.sin(animationProgress * 1.2f) * 0.05f;
                this.root.roll = MathHelper.cos(animationProgress * 1.0f) * 0.03f;
            }
        }

        // Mood animations
        int mood = entity.getMood();
        switch (mood) {
            case 1 -> { // Triste
                this.sprite.pitch = 0.3f;
                this.root.pitch += 0.15f;
            }
            case 2 -> { // Contento
                this.sprite.pitch = MathHelper.sin(animationProgress * 4) * 0.1f;
            }
            case 3 -> { // Emocionado
                this.sprite.yaw = MathHelper.sin(animationProgress * 25) * 0.15f;
                this.sprite.pitch = MathHelper.cos(animationProgress * 20) * 0.1f;
                this.root.roll += MathHelper.sin(animationProgress * 30) * 0.1f;
            }
        }
    }
}