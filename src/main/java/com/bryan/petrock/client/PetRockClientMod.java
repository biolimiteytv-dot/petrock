package com.bryan.petrock.client;

import com.bryan.petrock.PetRockMod;
import com.bryan.petrock.entity.PetRockEntity;
import com.bryan.petrock.client.render.PetRockEntityRenderer;
import com.bryan.petrock.client.model.PetRockEntityModel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class PetRockClientMod implements ClientModInitializer {
    public static final EntityModelLayer PET_ROCK_LAYER = new EntityModelLayer(
        Identifier.of(PetRockMod.MOD_ID, "pet_rock"), "main"
    );

    @Override
    public void onInitializeClient() {
        // Register entity renderer
        EntityRendererRegistry.register(PetRockMod.PET_ROCK_ENTITY, PetRockEntityRenderer::new);

        // Register model layer
        EntityModelLayerRegistry.registerModelLayer(PET_ROCK_LAYER, PetRockEntityModel::getTexturedModelData);
    }
}