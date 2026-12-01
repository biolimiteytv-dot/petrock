package com.bryan.petrock;

import com.bryan.petrock.item.PetRockItem;
import com.bryan.petrock.entity.PetRockEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PetRockMod implements ModInitializer {
    public static final String MOD_ID = "petrock";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // Entity type for the pet rock
    public static final EntityType<PetRockEntity> PET_ROCK_ENTITY = Registry.register(
        Registries.ENTITY_TYPE,
        Identifier.of(MOD_ID, "pet_rock"),
        FabricEntityTypeBuilder.create(SpawnGroup.MISC, PetRockEntity::new)
            .dimensions(EntityDimensions.fixed(0.6f, 0.6f))
            .trackRangeBlocks(10)
            .trackedUpdateRate(20)
            .build()
    );

    // The pet rock item
    public static final Item PET_ROCK_ITEM = Registry.register(
        Registries.ITEM,
        Identifier.of(MOD_ID, "pet_rock"),
        new PetRockItem(new Item.Settings().maxCount(1).fireproof())
    );

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Pet Rock Mod!");

        // Register entity attributes (required for Fabric 1.21)
        FabricDefaultAttributeRegistry.register(PET_ROCK_ENTITY, PetRockEntity.createPetRockAttributes());

        // Add to creative tab (Fabric 1.21 API)
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(PET_ROCK_ITEM);
        });

        LOGGER.info("Pet Rock Mod initialized successfully!");
    }
}