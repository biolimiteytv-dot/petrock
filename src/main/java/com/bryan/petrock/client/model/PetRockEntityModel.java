package com.bryan.petrock.client.model;

import com.bryan.petrock.entity.PetRockEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

public class PetRockEntityModel extends SinglePartEntityModel<PetRockEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart frontLeftLeg;
    private final ModelPart frontRightLeg;
    private final ModelPart backLeftLeg;
    private final ModelPart backRightLeg;

    public PetRockEntityModel(ModelPart root) {
        this.root = root.getChild("root");
        this.body = this.root.getChild("body");
        this.head = this.body.getChild("head");
        this.frontLeftLeg = this.body.getChild("front_left_leg");
        this.frontRightLeg = this.body.getChild("front_right_leg");
        this.backLeftLeg = this.body.getChild("back_left_leg");
        this.backRightLeg = this.body.getChild("back_right_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData root = modelPartData.addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));

        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        body.addChild("head", ModelPartBuilder.create().uv(32, 0).cuboid(-3.0F, -5.0F, -3.0F, 6.0F, 5.0F, 6.0F), ModelTransform.pivot(0.0F, -8.0F, 0.0F));

        // Legs - small nubs
        body.addChild("front_left_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F), ModelTransform.pivot(3.0F, 0.0F, -3.0F));
        body.addChild("front_right_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F), ModelTransform.pivot(-3.0F, 0.0F, -3.0F));
        body.addChild("back_left_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F), ModelTransform.pivot(3.0F, 0.0F, 3.0F));
        body.addChild("back_right_leg", ModelPartBuilder.create().uv(0, 16).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F), ModelTransform.pivot(-3.0F, 0.0F, 3.0F));

        return TexturedModelData.of(modelData, 64, 32);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(PetRockEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * 0.5f * (float) Math.PI / 180.0f;
        this.head.pitch = headPitch * 0.5f * (float) Math.PI / 180.0f;

        // Walking animation
        if (entity.isSitting()) {
            // Sitting pose
            this.body.pitch = 0.3f;
            this.frontLeftLeg.pitch = 0.8f;
            this.frontRightLeg.pitch = 0.8f;
            this.backLeftLeg.pitch = -0.5f;
            this.backRightLeg.pitch = -0.5f;
        } else {
            // Standing/walking
            this.body.pitch = 0;
            float speed = 0.8f;
            this.frontLeftLeg.pitch = MathHelper.cos(limbAngle * speed) * 0.5f * limbDistance;
            this.frontRightLeg.pitch = MathHelper.cos(limbAngle * speed + (float) Math.PI) * 0.5f * limbDistance;
            this.backLeftLeg.pitch = MathHelper.cos(limbAngle * speed + (float) Math.PI) * 0.5f * limbDistance;
            this.backRightLeg.pitch = MathHelper.cos(limbAngle * speed) * 0.5f * limbDistance;

            // Head bob while walking
            this.head.pitch += MathHelper.cos(limbAngle * speed * 0.5f) * 0.1f * limbDistance;
        }

        // Mood-based animations
        int mood = entity.getMood();
        switch (mood) {
            case 1 -> { // Happy - wiggle
                this.body.yaw = MathHelper.sin(animationProgress * 10) * 0.1f;
            }
            case 2 -> { // Sad - droop
                this.head.pitch += 0.3f;
                this.body.pitch += 0.1f;
            }
            case 3 -> { // Hungry - look around eagerly
                this.head.yaw = MathHelper.sin(animationProgress * 5) * 0.3f;
                this.head.pitch = MathHelper.cos(animationProgress * 5) * 0.2f - 0.2f;
            }
        }
    }
}