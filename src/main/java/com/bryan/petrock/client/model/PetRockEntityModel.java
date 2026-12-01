package com.bryan.petrock.client.model;

import com.bryan.petrock.entity.PetRockEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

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

        // Root pivot at feet level (y=24 = ground level in model space)
        ModelPartData root = modelPartData.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));

        // Sprite quad: 1 unit thick, centered, using full 64x32 texture
        // Size: 1.2 wide x 1.5 tall (aspect ratio ~4:5 for 64x32)
        // UV: entire texture (0,0 to 64,32)
        root.addChild("sprite", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-0.6F, -1.5F, -0.05F, 1.2F, 1.5F, 0.1F),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        return TexturedModelData.of(modelData, 64, 32);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(PetRockEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        // Reset
        this.root.pitch = 0;
        this.root.yaw = 0;
        this.root.roll = 0;
        this.sprite.pitch = 0;
        this.sprite.yaw = 0;
        this.sprite.roll = 0;

        if (entity.isSitting()) {
            // Sentado: baja un poco y se inclina hacia atrás
            this.root.pivotY = 23.5f; // ligeramente más bajo
            this.root.pitch = 0.3f;
            // Balanceo suave
            this.root.roll = MathHelper.sin(animationProgress * 1.5f) * 0.08f;
        } else {
            this.root.pivotY = 24.0f; // altura normal

            if (limbDistance > 0.1f) {
                // Caminando: balanceo lateral y "rebote"
                float speed = 0.7f;
                this.root.roll = MathHelper.sin(limbAngle * speed) * 0.2f * limbDistance;
                this.root.pitch = MathHelper.cos(limbAngle * speed) * 0.1f * limbDistance;
                // Pequeño salto vertical
                this.root.pivotY = 24.0f + MathHelper.sin(limbAngle * speed * 2) * 0.15f * limbDistance;
            } else {
                // Quieto: "respiración" sutil
                this.root.pivotY = 24.0f + MathHelper.sin(animationProgress * 1.2f) * 0.05f;
                this.root.roll = MathHelper.cos(animationProgress * 1.0f) * 0.03f;
            }
        }

        // Mood animations (aplicados al sprite para que roten con el root)
        int mood = entity.getMood();
        switch (mood) {
            case 1 -> { // Triste: cabeza gacha
                this.sprite.pitch = 0.3f;
                this.root.pitch += 0.15f;
            }
            case 2 -> { // Contento: micro-saltos felices
                this.sprite.pitch = MathHelper.sin(animationProgress * 4) * 0.1f;
            }
            case 3 -> { // Emocionado: vibración rápida + giro
                this.sprite.yaw = MathHelper.sin(animationProgress * 25) * 0.15f;
                this.sprite.pitch = MathHelper.cos(animationProgress * 20) * 0.1f;
                this.root.roll += MathHelper.sin(animationProgress * 30) * 0.1f;
            }
        }

        // IMPORTANTE: Billboard - el sprite SIEMPRE mira al jugador
        // Esto se hace en el renderer, no aquí, pero guardamos la rotación base
    }
}