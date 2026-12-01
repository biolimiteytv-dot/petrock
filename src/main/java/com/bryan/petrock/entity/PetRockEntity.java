package com.bryan.petrock.entity;

import com.bryan.petrock.PetRockMod;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.recipe.Ingredient;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class PetRockEntity extends TamableEntity {
    private static final TrackedData<Boolean> SITTING = DataTracker.registerData(PetRockEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> MOOD = DataTracker.registerData(PetRockEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> HUNGER = DataTracker.registerData(PetRockEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private int followCooldown = 0;
    private int soundCooldown = 0;
    private int eatCooldown = 0;
    private int particleCooldown = 0;

    public PetRockEntity(EntityType<? extends TamableEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setTameable(true);
    }

    public static DefaultAttributeContainer.Builder createPetRockAttributes() {
        return MobEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25f)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0)
            .add(EntityAttributes.GENERIC_ARMOR, 10.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(2, new SitGoal(this));
        this.goalSelector.add(3, new FollowOwnerGoal(this, 1.0, 10.0f, 2.0f, false));
        this.goalSelector.add(4, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(5, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(6, new LookAroundGoal(this));

        this.targetSelector.add(1, new TrackOwnerAttackerGoal(this));
        this.targetSelector.add(2, new RevengeGoal(this));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(SITTING, false);
        this.dataTracker.startTracking(MOOD, 0); // 0=neutral, 1=happy, 2=sad, 3=hungry
        this.dataTracker.startTracking(HUNGER, 0); // 0-100
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.getWorld().isClient) {
            handleHunger();
            handleMood();
            handleEating();
        } else {
            handleParticles();
            handleSounds();
        }
    }

    private void handleHunger() {
        int hunger = this.dataTracker.get(HUNGER);
        if (hunger < 100 && this.age % 200 == 0) { // Increase hunger every 10 seconds
            this.dataTracker.set(HUNGER, Math.min(100, hunger + 1));
        }

        if (hunger > 80) {
            this.dataTracker.set(MOOD, 3); // hungry
        } else if (hunger > 50) {
            this.dataTracker.set(MOOD, 2); // sad
        } else if (hunger > 20) {
            this.dataTracker.set(MOOD, 0); // neutral
        } else {
            this.dataTracker.set(MOOD, 1); // happy
        }
    }

    private void handleMood() {
        // Mood affects behavior slightly
    }

    private void handleEating() {
        if (eatCooldown > 0) {
            eatCooldown--;
            return;
        }

        // Look for gravel on the ground nearby to "eat"
        BlockPos pos = this.getBlockPos();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                BlockPos checkPos = pos.add(x, -1, z);
                BlockState state = this.getWorld().getBlockState(checkPos);
                if (state.isOf(Blocks.GRAVEL) && this.random.nextFloat() < 0.1f) {
                    // Eat the gravel!
                    this.getWorld().breakBlock(checkPos, false, this);
                    this.heal(2.0f);
                    int hunger = this.dataTracker.get(HUNGER);
                    this.dataTracker.set(HUNGER, Math.max(0, hunger - 15));
                    this.dataTracker.set(MOOD, 1); // happy after eating

                    // Particles and sound
                    this.getWorld().playSound(null, checkPos, SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.5f, 1.5f);
                    for (int i = 0; i < 8; i++) {
                        this.getWorld().addParticle(ParticleTypes.ITEM, checkPos.getX() + 0.5, checkPos.getY() + 0.5, checkPos.getZ() + 0.5, 0, 0.1, 0);
                    }

                    eatCooldown = 200; // 10 second cooldown
                    return;
                }
            }
        }
    }

    private void handleParticles() {
        if (particleCooldown > 0) {
            particleCooldown--;
            return;
        }

        int mood = this.dataTracker.get(MOOD);
        if (mood == 1 && this.random.nextFloat() < 0.02f) { // Happy - heart particles
            this.getWorld().addParticle(ParticleTypes.HEART,
                this.getX() + (this.random.nextDouble() - 0.5) * this.getWidth(),
                this.getY() + this.random.nextDouble() * this.getHeight(),
                this.getZ() + (this.random.nextDouble() - 0.5) * this.getWidth(),
                0, 0.05, 0);
            particleCooldown = 40;
        } else if (mood == 3 && this.random.nextFloat() < 0.05f) { // Hungry - bubble particles
            this.getWorld().addParticle(ParticleTypes.BUBBLE,
                this.getX() + (this.random.nextDouble() - 0.5) * this.getWidth(),
                this.getY() + this.getHeight() + 0.2,
                this.getZ() + (this.random.nextDouble() - 0.5) * this.getWidth(),
                0, 0.02, 0);
            particleCooldown = 20;
        }
    }

    private void handleSounds() {
        if (soundCooldown > 0) {
            soundCooldown--;
            return;
        }

        int mood = this.dataTracker.get(MOOD);
        float pitch = 1.0f + (this.random.nextFloat() - 0.5f) * 0.2f;

        if (mood == 1 && this.random.nextFloat() < 0.005f) { // Happy - cute sound
            this.playSound(SoundEvents.ENTITY_CAT_PURR, 0.4f, pitch);
            soundCooldown = 200;
        } else if (mood == 3 && this.random.nextFloat() < 0.01f) { // Hungry - sad sound
            this.playSound(SoundEvents.ENTITY_CAT_HISS, 0.3f, pitch * 0.8f);
            soundCooldown = 100;
        } else if (this.random.nextFloat() < 0.002f) { // Random idle sound
            this.playSound(SoundEvents.BLOCK_STONE_STEP, 0.2f, pitch * 1.5f);
            soundCooldown = 300;
        }
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return true;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        // Feed with gravel
        if (stack.isOf(Items.GRAVEL)) {
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            this.heal(4.0f);
            int hunger = this.dataTracker.get(HUNGER);
            this.dataTracker.set(HUNGER, Math.max(0, hunger - 25));
            this.dataTracker.set(MOOD, 1);
            this.playSound(SoundEvents.ENTITY_GENERIC_EAT, 0.6f, 1.2f);

            // Heart particles
            for (int i = 0; i < 12; i++) {
                this.getWorld().addParticle(ParticleTypes.HEART,
                    this.getX() + (this.random.nextDouble() - 0.5) * this.getWidth(),
                    this.getY() + this.random.nextDouble() * this.getHeight(),
                    this.getZ() + (this.random.nextDouble() - 0.5) * this.getWidth(),
                    0, 0.1, 0);
            }
            return ActionResult.SUCCESS;
        }

        // Right-click empty hand to toggle sit
        if (stack.isEmpty() && player.isSneaking()) {
            this.setSitting(!this.isSitting());
            this.playSound(this.isSitting() ? SoundEvents.ENTITY_CAT_PURR : SoundEvents.ENTITY_CAT_HISS, 0.5f, 1.0f);
            return ActionResult.SUCCESS;
        }

        // Right-click to rename
        if (stack.isOf(Items.NAME_TAG) && !stack.hasCustomName()) {
            return super.interactMob(player, hand);
        }

        return super.interactMob(player, hand);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // Pet rock is very durable but not invincible
        if (source.getSource() instanceof PlayerEntity player && player.isCreative()) {
            return super.damage(source, amount);
        }
        // Reduce damage significantly
        return super.damage(source, amount * 0.1f);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Hunger", this.dataTracker.get(HUNGER));
        nbt.putInt("Mood", this.dataTracker.get(MOOD));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(HUNGER, nbt.getInt("Hunger"));
        this.dataTracker.set(MOOD, nbt.getInt("Mood"));
    }

    @Override
    public @Nullable EntityData initialize(ServerWorld world, LocalDifficulty difficulty, SpawnReason spawnReason, @Nullable EntityData entityData, @Nullable NbtCompound nbt) {
        this.dataTracker.set(HUNGER, 0);
        this.dataTracker.set(MOOD, 1);
        return super.initialize(world, difficulty, spawnReason, entityData, nbt);
    }

    // Getters for AI goals
    public boolean isSitting() {
        return this.dataTracker.get(SITTING);
    }

    public void setSitting(boolean sitting) {
        this.dataTracker.set(SITTING, sitting);
    }

    public int getMood() {
        return this.dataTracker.get(MOOD);
    }
}