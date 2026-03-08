package com.giantworm.entity;

import com.giantworm.GiantWormMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;

public class GiantEarthwormEntity extends PathAwareEntity {

    private static final TrackedData<Boolean> BURROWED = DataTracker.registerData(GiantEarthwormEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> BURROW_TICKS = DataTracker.registerData(GiantEarthwormEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> SCARED = DataTracker.registerData(GiantEarthwormEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    
    private int burrowCooldown = 0;
    private int scaredTimer = 0;

    public GiantEarthwormEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(BURROWED, false);
        builder.add(BURROW_TICKS, 0);
        builder.add(SCARED, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new ScaredBurrowGoal(this)); // Highest priority when scared
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 1.0D, 0.001F)); // Very high chance to wander
        this.goalSelector.add(3, new BurrowGoal(this));
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(5, new LookAroundGoal(this));
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
    }

    public boolean isBurrowed() {
        return this.dataTracker.get(BURROWED);
    }

    public void setBurrowed(boolean burrowed) {
        this.dataTracker.set(BURROWED, burrowed);
    }

    public int getBurrowTicks() {
        return this.dataTracker.get(BURROW_TICKS);
    }

    public void setBurrowTicks(int ticks) {
        this.dataTracker.set(BURROW_TICKS, ticks);
    }

    public boolean isScared() {
        return this.dataTracker.get(SCARED);
    }

    public void setScared(boolean scared) {
        this.dataTracker.set(SCARED, scared);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean damaged = super.damage(source, amount);
        if (damaged && !this.getWorld().isClient) {
            // Got hurt - become scared and try to burrow!
            this.setScared(true);
            this.scaredTimer = 100; // Stay scared for 5 seconds
            this.burrowCooldown = 0; // Reset cooldown so we can burrow immediately
        }
        return damaged;
    }

    @Override
    protected void dropLoot(DamageSource damageSource, boolean causedByPlayer) {
        super.dropLoot(damageSource, causedByPlayer);
        
        if (!this.getWorld().isClient) {
            // Drop 1-3 worm hide
            int count = 1 + this.random.nextInt(3);
            ItemStack hideStack = new ItemStack(GiantWormMod.WORM_HIDE, count);
            ItemEntity itemEntity = new ItemEntity(this.getWorld(), this.getX(), this.getY(), this.getZ(), hideStack);
            this.getWorld().spawnEntity(itemEntity);
        }
    }

    @Override
    public void tick() {
        super.tick();
        
        if (burrowCooldown > 0) {
            burrowCooldown--;
        }

        // Scared timer countdown
        if (scaredTimer > 0) {
            scaredTimer--;
            if (scaredTimer <= 0) {
                setScared(false);
            }
        }

        // When burrowed, spawn dirt particles occasionally
        if (isBurrowed() && this.getWorld().isClient && this.random.nextInt(5) == 0) {
            this.getWorld().addParticle(ParticleTypes.DUST_PLUME,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.5,
                    this.getY() + 0.1,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.5,
                    0, 0.05, 0);
        }
    }

    @Override
    public boolean isInvisible() {
        return super.isInvisible() || (isBurrowed() && getBurrowTicks() > 20);
    }

    @Override
    public boolean isInvulnerable() {
        return super.isInvulnerable() || isBurrowed();
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Burrowed", isBurrowed());
        nbt.putInt("BurrowTicks", getBurrowTicks());
        nbt.putInt("BurrowCooldown", burrowCooldown);
        nbt.putBoolean("Scared", isScared());
        nbt.putInt("ScaredTimer", scaredTimer);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        setBurrowed(nbt.getBoolean("Burrowed"));
        setBurrowTicks(nbt.getInt("BurrowTicks"));
        burrowCooldown = nbt.getInt("BurrowCooldown");
        setScared(nbt.getBoolean("Scared"));
        scaredTimer = nbt.getInt("ScaredTimer");
    }

    public boolean canBurrow() {
        return burrowCooldown <= 0 && this.isOnGround() && !this.isTouchingWater();
    }

    public void startBurrowCooldown() {
        this.burrowCooldown = 200 + this.random.nextInt(200);
    }

    // Scared burrow - immediately burrow when attacked
    public static class ScaredBurrowGoal extends Goal {
        private final GiantEarthwormEntity worm;
        private int burrowTimer;
        private int undergroundTimer;
        private Vec3d targetPos;
        private Phase phase;

        private enum Phase {
            BURROWING_DOWN,
            UNDERGROUND,
            EMERGING
        }

        public ScaredBurrowGoal(GiantEarthwormEntity worm) {
            this.worm = worm;
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            // Start immediately when scared and can burrow
            return worm.isScared() && worm.canBurrow() && !worm.isBurrowed();
        }

        @Override
        public void start() {
            this.phase = Phase.BURROWING_DOWN;
            this.burrowTimer = 0;
            this.undergroundTimer = 0;
            worm.setBurrowed(true);
            worm.setBurrowTicks(0);
            worm.getNavigation().stop();
            worm.playSound(SoundEvents.BLOCK_GRAVEL_BREAK, 1.0F, 1.2F); // Higher pitch when scared
        }

        @Override
        public boolean shouldContinue() {
            return worm.isBurrowed();
        }

        @Override
        public void tick() {
            burrowTimer++;
            worm.setBurrowTicks(burrowTimer);

            World world = worm.getWorld();

            switch (phase) {
                case BURROWING_DOWN:
                    // Fast burrow when scared - 20 ticks instead of 30
                    if (burrowTimer < 20) {
                        if (world.isClient && burrowTimer % 2 == 0) {
                            for (int i = 0; i < 5; i++) {
                                world.addParticle(ParticleTypes.DUST_PLUME,
                                        worm.getX() + (worm.random.nextDouble() - 0.5),
                                        worm.getY() + 0.2,
                                        worm.getZ() + (worm.random.nextDouble() - 0.5),
                                        0, 0.15, 0);
                            }
                        }
                    } else {
                        phase = Phase.UNDERGROUND;
                        undergroundTimer = 100 + worm.random.nextInt(100); // Stay underground longer when scared
                        
                        // Move further away when scared
                        double angle = worm.random.nextDouble() * Math.PI * 2;
                        double distance = 6 + worm.random.nextDouble() * 6; // 6-12 blocks away
                        targetPos = new Vec3d(
                                worm.getX() + Math.cos(angle) * distance,
                                worm.getY(),
                                worm.getZ() + Math.sin(angle) * distance
                        );
                    }
                    break;

                case UNDERGROUND:
                    undergroundTimer--;
                    
                    if (targetPos != null) {
                        Vec3d current = worm.getPos();
                        Vec3d direction = targetPos.subtract(current).normalize().multiply(0.08); // Faster underground
                        worm.setPosition(current.x + direction.x, current.y, current.z + direction.z);
                        
                        if (world.isClient && worm.random.nextInt(8) == 0) {
                            world.addParticle(ParticleTypes.DUST_PLUME,
                                    worm.getX(), worm.getY() + 0.5, worm.getZ(),
                                    0, 0.05, 0);
                        }
                    }

                    if (undergroundTimer <= 0) {
                        phase = Phase.EMERGING;
                        burrowTimer = 0;
                        worm.playSound(SoundEvents.BLOCK_GRAVEL_BREAK, 1.0F, 1.0F);
                    }
                    break;

                case EMERGING:
                    if (burrowTimer < 30) {
                        if (world.isClient && burrowTimer % 3 == 0) {
                            for (int i = 0; i < 5; i++) {
                                world.addParticle(ParticleTypes.DUST_PLUME,
                                        worm.getX() + (worm.random.nextDouble() - 0.5),
                                        worm.getY() + 0.3,
                                        worm.getZ() + (worm.random.nextDouble() - 0.5),
                                        (worm.random.nextDouble() - 0.5) * 0.1,
                                        0.15,
                                        (worm.random.nextDouble() - 0.5) * 0.1);
                            }
                        }
                    } else {
                        worm.setBurrowed(false);
                        worm.setBurrowTicks(0);
                        worm.setScared(false);
                        worm.startBurrowCooldown();
                    }
                    break;
            }
        }

        @Override
        public void stop() {
            worm.setBurrowed(false);
            worm.setBurrowTicks(0);
        }
    }

    // Regular random burrow behavior
    public static class BurrowGoal extends Goal {
        private final GiantEarthwormEntity worm;
        private int burrowTimer;
        private int undergroundTimer;
        private Vec3d targetPos;
        private Phase phase;

        private enum Phase {
            BURROWING_DOWN,
            UNDERGROUND,
            EMERGING
        }

        public BurrowGoal(GiantEarthwormEntity worm) {
            this.worm = worm;
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            if (!worm.canBurrow() || worm.isScared()) return false;
            return worm.random.nextInt(1200) == 0;
        }

        @Override
        public void start() {
            this.phase = Phase.BURROWING_DOWN;
            this.burrowTimer = 0;
            this.undergroundTimer = 0;
            worm.setBurrowed(true);
            worm.setBurrowTicks(0);
            worm.getNavigation().stop();
            worm.playSound(SoundEvents.BLOCK_GRAVEL_BREAK, 1.0F, 0.8F);
        }

        @Override
        public boolean shouldContinue() {
            return worm.isBurrowed();
        }

        @Override
        public void tick() {
            burrowTimer++;
            worm.setBurrowTicks(burrowTimer);

            World world = worm.getWorld();

            switch (phase) {
                case BURROWING_DOWN:
                    if (burrowTimer < 30) {
                        if (world.isClient && burrowTimer % 3 == 0) {
                            for (int i = 0; i < 3; i++) {
                                world.addParticle(ParticleTypes.DUST_PLUME,
                                        worm.getX() + (worm.random.nextDouble() - 0.5),
                                        worm.getY() + 0.2,
                                        worm.getZ() + (worm.random.nextDouble() - 0.5),
                                        0, 0.1, 0);
                            }
                        }
                    } else {
                        phase = Phase.UNDERGROUND;
                        undergroundTimer = 60 + worm.random.nextInt(100);
                        
                        double angle = worm.random.nextDouble() * Math.PI * 2;
                        double distance = 3 + worm.random.nextDouble() * 5;
                        targetPos = new Vec3d(
                                worm.getX() + Math.cos(angle) * distance,
                                worm.getY(),
                                worm.getZ() + Math.sin(angle) * distance
                        );
                    }
                    break;

                case UNDERGROUND:
                    undergroundTimer--;
                    
                    if (targetPos != null) {
                        Vec3d current = worm.getPos();
                        Vec3d direction = targetPos.subtract(current).normalize().multiply(0.05);
                        worm.setPosition(current.x + direction.x, current.y, current.z + direction.z);
                        
                        if (world.isClient && worm.random.nextInt(10) == 0) {
                            world.addParticle(ParticleTypes.DUST_PLUME,
                                    worm.getX(), worm.getY() + 0.5, worm.getZ(),
                                    0, 0.05, 0);
                        }
                    }

                    if (undergroundTimer <= 0) {
                        phase = Phase.EMERGING;
                        burrowTimer = 0;
                        worm.playSound(SoundEvents.BLOCK_GRAVEL_BREAK, 1.0F, 1.0F);
                    }
                    break;

                case EMERGING:
                    if (burrowTimer < 30) {
                        if (world.isClient && burrowTimer % 3 == 0) {
                            for (int i = 0; i < 5; i++) {
                                world.addParticle(ParticleTypes.DUST_PLUME,
                                        worm.getX() + (worm.random.nextDouble() - 0.5),
                                        worm.getY() + 0.3,
                                        worm.getZ() + (worm.random.nextDouble() - 0.5),
                                        (worm.random.nextDouble() - 0.5) * 0.1,
                                        0.15,
                                        (worm.random.nextDouble() - 0.5) * 0.1);
                            }
                        }
                    } else {
                        worm.setBurrowed(false);
                        worm.setBurrowTicks(0);
                        worm.startBurrowCooldown();
                    }
                    break;
            }
        }

        @Override
        public void stop() {
            worm.setBurrowed(false);
            worm.setBurrowTicks(0);
        }
    }
}
