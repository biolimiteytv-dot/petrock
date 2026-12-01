package com.bryan.petrock.client.render;

import com.bryan.petrock.PetRockMod;
import com.bryan.petrock.client.model.PetRockEntityModel;
import com.bryan.petrock.entity.PetRockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class PetRockEntityRenderer extends MobEntityRenderer<PetRockEntity, PetRockEntityModel> {
    private static final Identifier TEXTURE = Identifier.of(PetRockMod.MOD_ID, "textures/entity/pet_rock.png");

    public PetRockEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new PetRockEntityModel(context.getPart(PetRockEntityModel.LAYER)), 0.4f);
    }

    @Override
    public Identifier getTexture(PetRockEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(PetRockEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        int mood = entity.getMood();
        float scale = 1.0f;
        if (mood == 1) scale = 1.05f;
        else if (mood == 2) scale = 0.95f;

        matrices.push();
        matrices.scale(scale, scale, scale);
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        matrices.pop();
    }
}