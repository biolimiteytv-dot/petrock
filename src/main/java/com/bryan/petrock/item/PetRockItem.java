package com.bryan.petrock.item;

import com.bryan.petrock.PetRockMod;
import com.bryan.petrock.entity.PetRockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.ItemUsage;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class PetRockItem extends Item {
    public PetRockItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient) {
            // Spawn the pet rock entity
            PetRockEntity petRock = new PetRockEntity(PetRockMod.PET_ROCK_ENTITY, world);
            petRock.setPosition(user.getX(), user.getY() + 1.0, user.getZ());
            petRock.setOwner(user.getUuid());
            petRock.setCustomName(Text.literal("Pet Rock"));
            petRock.setCustomNameVisible(true);
            world.spawnEntity(petRock);

            // Play spawn sound
            world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.5f, 1.2f);

            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
        }

        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        // Also allow placing by right-clicking a block
        return use(context.getWorld(), context.getPlayer(), context.getHand()).getResult();
    }
}