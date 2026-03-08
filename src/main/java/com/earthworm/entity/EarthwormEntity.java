package com.earthworm.entity;

import com.earthworm.EarthwormMod;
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

public class EarthwormEntity extends PathAwareEntity {

    private static final TrackedData<Boolean> BURROWED = DataTracker.registerData(EarthwormEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> BURROW_TICKS = DataTracker.registerData(EarthwormEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> SCARED = DataTracker.registerData(EarthwormEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    
    private int burrowCooldown = 0;
    private int scaredTimer = 0;

    public EarthwormEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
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
        this.goalSelector.add(1, new ScaredBurrowGoal(this));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 1.0D, 0.001F));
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
            this.setScared(true);
            this.scaredTimer = 100;
            this.burrowCooldown = 0;
        }
        return damaged;
    }

    @Override
    protected void dropLoot(DamageSource damageSource, boolean causedByPlayer) {
        super.dropLoot(damageSource, causedByPlayer);
        
        if (!this.getWorld().isClient) {
            int count = 1 + this.random.nextInt(3);
            ItemStack hideStack = new ItemStack(EarthwormMod.WORM_HIDE, count);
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

        if (scaredTimer > 0) {
            scaredTimer--;
            if (scaredTimer <= 0) {
                setScared(false);
            }
        }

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
        if (isBurrowed() && getBurrowTicks() > 30) {
            return true;
        }
        return super.isInvisible();
    }

    @Override
    public boolean isInvulnerable() {
        if (isBurrowed() && getBurrowTicks() > 30) {
            return true;
        }
        return super.isInvulnerable();
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Burrowed", isBurrowed());
        nbt.putInt("BurrowTicks", getBurrowTicks());
        nbt.putBoolean("Scared", isScared());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        setBurrowed(nbt.getBoolean("Burrowed"));
        setBurrowTicks(nbt.getInt("BurrowTicks"));
        setScared(nbt.getBoolean("Scared"));
    }

    private class BurrowGoal extends Goal {
        private final EarthwormEntity worm;
        private int burrowingTicks = 0;
        private BurrowPhase phase = BurrowPhase.IDLE;

        private enum BurrowPhase {
            IDLE, BURROWING_DOWN, UNDERGROUND, EMERGING
        }

        public BurrowGoal(EarthwormEntity worm) {
            this.worm = worm;
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            if (worm.burrowCooldown > 0 || worm.isBurrowed() || worm.isScared()) {
                return false;
            }
            return worm.random.nextInt(1200) == 0;
        }

        @Override
        public void start() {
            phase = BurrowPhase.BURROWING_DOWN;
            burrowingTicks = 0;
            worm.setBurrowed(true);
            worm.getNavigation().stop();
        }

        @Override
        public boolean shouldContinue() {
            return phase != BurrowPhase.IDLE;
        }

        @Override
        public void tick() {
            burrowingTicks++;
            worm.setBurrowTicks(burrowingTicks);

            switch (phase) {
                case BURROWING_DOWN:
                    if (burrowingTicks >= 30) {
                        phase = BurrowPhase.UNDERGROUND;
                        burrowingTicks = 0;
                    }
                    if (!worm.getWorld().isClient && burrowingTicks % 5 == 0) {
                        worm.playSound(SoundEvents.BLOCK_GRAVEL_BREAK, 0.5F, 0.8F);
                    }
                    break;

                case UNDERGROUND:
                    if (burrowingTicks >= 60 + worm.random.nextInt(60)) {
                        phase = BurrowPhase.EMERGING;
                        burrowingTicks = 0;
                    }
                    if (burrowingTicks % 20 == 0) {
                        Vec3d randomOffset = new Vec3d(
                                (worm.random.nextDouble() - 0.5) * 4,
                                0,
                                (worm.random.nextDouble() - 0.5) * 4
                        );
                        worm.setPosition(worm.getPos().add(randomOffset));
                    }
                    break;

                case EMERGING:
                    if (burrowingTicks >= 30) {
                        phase = BurrowPhase.IDLE;
                        worm.setBurrowed(false);
                        worm.setBurrowTicks(0);
                        worm.burrowCooldown = 400 + worm.random.nextInt(400);
                    }
                    if (!worm.getWorld().isClient && burrowingTicks % 5 == 0) {
                        worm.playSound(SoundEvents.BLOCK_GRAVEL_BREAK, 0.5F, 1.0F);
                    }
                    break;

                default:
                    break;
            }
        }

        @Override
        public void stop() {
            phase = BurrowPhase.IDLE;
            worm.setBurrowed(false);
            worm.setBurrowTicks(0);
        }
    }

    private class ScaredBurrowGoal extends Goal {
        private final EarthwormEntity worm;
        private int burrowingTicks = 0;
        private BurrowPhase phase = BurrowPhase.IDLE;

        private enum BurrowPhase {
            IDLE, BURROWING_DOWN, UNDERGROUND, EMERGING
        }

        public ScaredBurrowGoal(EarthwormEntity worm) {
            this.worm = worm;
            this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            return worm.isScared() && !worm.isBurrowed();
        }

        @Override
        public void start() {
            phase = BurrowPhase.BURROWING_DOWN;
            burrowingTicks = 0;
            worm.setBurrowed(true);
            worm.getNavigation().stop();
        }

        @Override
        public boolean shouldContinue() {
            return phase != BurrowPhase.IDLE;
        }

        @Override
        public void tick() {
            burrowingTicks++;
            worm.setBurrowTicks(burrowingTicks);

            switch (phase) {
                case BURROWING_DOWN:
                    if (burrowingTicks >= 20) {
                        phase = BurrowPhase.UNDERGROUND;
                        burrowingTicks = 0;
                    }
                    if (!worm.getWorld().isClient && burrowingTicks % 3 == 0) {
                        worm.playSound(SoundEvents.BLOCK_GRAVEL_BREAK, 0.7F, 1.2F);
                    }
                    break;

                case UNDERGROUND:
                    if (burrowingTicks >= 100 + worm.random.nextInt(100)) {
                        phase = BurrowPhase.EMERGING;
                        burrowingTicks = 0;
                    }
                    if (burrowingTicks % 10 == 0) {
                        Vec3d randomOffset = new Vec3d(
                                (worm.random.nextDouble() - 0.5) * 8,
                                0,
                                (worm.random.nextDouble() - 0.5) * 8
                        );
                        worm.setPosition(worm.getPos().add(randomOffset));
                    }
                    break;

                case EMERGING:
                    if (burrowingTicks >= 30) {
                        phase = BurrowPhase.IDLE;
                        worm.setBurrowed(false);
                        worm.setBurrowTicks(0);
                        worm.setScared(false);
                        worm.burrowCooldown = 200;
                    }
                    if (!worm.getWorld().isClient && burrowingTicks % 5 == 0) {
                        worm.playSound(SoundEvents.BLOCK_GRAVEL_BREAK, 0.5F, 1.0F);
                    }
                    break;

                default:
                    break;
            }
        }

        @Override
        public void stop() {
            phase = BurrowPhase.IDLE;
            worm.setBurrowed(false);
            worm.setBurrowTicks(0);
        }
    }
}
