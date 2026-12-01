package com.bryan.petrock.client.render;

import com.bryan.petrock.PetRockMod;
import com.bryan.petrock.client.model.PetRockEntityModel;
import com.bryan.petrock.entity.PetRockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class PetRockEntityRenderer extends MobEntityRenderer<PetRockEntity, PetRockEntityModel> {
    private static final Identifier TEXTURE = Identifier.of(PetRockMod.MOD_ID, "textures/entity/pet_rock.png");

    public PetRockEntityRenderer(EntityRendererFactory.Context context) {
        super(context, new PetRockEntityModel(context.getPart(PetRockEntityModel.LAYER)), 0.5f);
    }

    @Override
    public Identifier getTexture(PetRockEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(PetRockEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        int mood = entity.getMood();
        float scale = 1.0f;
        if (mood == 1) scale = 1.1f;
        else if (mood == 2) scale = 0.95f;
        else if (mood == 3) scale = 1.15f;

        matrices.push();
        matrices.scale(scale, scale, scale);

        // BILLBOARD: Make sprite always face the camera
        // Get camera rotation from MinecraftClient
        float cameraYaw = MinecraftClient.getInstance().gameRenderer.getCamera().getYaw();
        float cameraPitch = MinecraftClient.getInstance().gameRenderer.getCamera().getPitch();

        // Rotate so sprite (-Z face) faces camera
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-cameraYaw + 180.0f));
        // Slight pitch for 3D feel
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-cameraPitch * 0.3f));

        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);

        matrices.pop();
    }

    @Override
    protected boolean isShaking(PetRockEntity entity) {
        return false;
    }
}