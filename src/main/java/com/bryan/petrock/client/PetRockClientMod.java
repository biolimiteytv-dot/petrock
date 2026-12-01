package com.bryan.petrock.client;

import com.bryan.petrock.PetRockMod;
import com.bryan.petrock.client.model.PetRockEntityModel;
import com.bryan.petrock.client.render.PetRockEntityRenderer;
import com.bryan.petrock.entity.PetRockEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class PetRockClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(PetRockMod.PET_ROCK_ENTITY, PetRockEntityRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(PetRockEntityModel.LAYER, PetRockEntityModel::getTexturedModelData);
    }
}