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
    private final ModelPart body;
    private final ModelPart head;

    public PetRockEntityModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.body.getChild("head");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData root = modelPartData.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));

        // Cuerpo principal - cuboide 10x10x6 (más ancho que profundo para roca)
        // UV layout simple: toda la textura 64x32 envuelta en el cubo
        ModelPartData body = root.addChild("body", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-5.0F, -10.0F, -3.0F, 10.0F, 10.0F, 6.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        // Cabeza = frente del cuerpo (donde está la cara kawaii)
        // Un cubo ligeramente más grande en el frente para la "cara"
        body.addChild("head", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-5.5F, -10.5F, -3.5F, 11.0F, 11.0F, 1.0F), ModelTransform.pivot(0.0F, 0.0F, -3.0F));

        // Patas simples (opcional - 4 cubos pequeños abajo)
        // Si la textura no tiene patas, mejor quitarlas y que flote/deslice
        // Comentado por ahora - descomenta si tu textura tiene patas abajo
        /*
        body.addChild("front_left_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(3.5F, 0.0F, -2.0F));
        body.addChild("front_right_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(-3.5F, 0.0F, -2.0F));
        body.addChild("back_left_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(3.5F, 0.0F, 2.0F));
        body.addChild("back_right_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), ModelTransform.pivot(-3.5F, 0.0F, 2.0F));
        */

        return TexturedModelData.of(modelData, 64, 32);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(PetRockEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        // Reset
        this.head.yaw = 0;
        this.head.pitch = 0;
        this.body.pitch = 0;
        this.body.yaw = 0;
        this.body.roll = 0;

        // Head follows look direction slightly
        this.head.yaw = headYaw * 0.3f * (float) Math.PI / 180.0f;
        this.head.pitch = headPitch * 0.2f * (float) Math.PI / 180.0f;

        if (entity.isSitting()) {
            // Sentado: cuerpo inclinado hacia atrás
            this.body.pitch = 0.4f;
            // Balanceo suave
            this.body.roll = MathHelper.sin(animationProgress * 2) * 0.05f;
        } else if (limbDistance > 0.1f) {
            // Caminando: balanceo lateral suave (roca rodando)
            float speed = 0.6f;
            this.body.roll = MathHelper.sin(limbAngle * speed) * 0.15f * limbDistance;
            this.body.pitch = MathHelper.cos(limbAngle * speed) * 0.08f * limbDistance;
            // Cabeza contrarresta un poco
            this.head.pitch = -this.body.pitch * 0.5f;
        } else {
            // Quieto: respiración suave
            this.body.pitch = MathHelper.sin(animationProgress * 1.5f) * 0.03f;
            this.body.roll = MathHelper.cos(animationProgress * 1.2f) * 0.02f;
        }

        // Mood animations
        int mood = entity.getMood();
        switch (mood) {
            case 1 -> { // Triste
                this.body.pitch += 0.2f;
                this.head.pitch += 0.15f;
            }
            case 2 -> { // Neutral/Contento
                // Salto pequeño ocasional
                this.body.pitch += MathHelper.sin(animationProgress * 3) * 0.05f;
            }
            case 3 -> { // Emocionado
                // Vibración rápida
                this.body.yaw = MathHelper.sin(animationProgress * 20) * 0.1f;
                this.body.pitch += MathHelper.cos(animationProgress * 15) * 0.08f;
                this.head.yaw = MathHelper.sin(animationProgress * 18) * 0.15f;
            }
        }
    }
}