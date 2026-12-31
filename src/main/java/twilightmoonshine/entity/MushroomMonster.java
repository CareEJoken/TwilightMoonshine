package twilightmoonshine.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import twilightmoonshine.TwilightMoonshine;

public class MushroomMonster extends Monster {

    public static final int VARIANT_RED = 0;
    public static final int VARIANT_MUSHGLOOM = 1;
    private static final int SPORE_PUFF_DURATION = 16;
    private static final int SPORE_PUFF_COOLDOWN = 140;
    private static final int ATTACK_ANIM_DURATION = 10;

    private static final EntityDataAccessor<Byte> DATA_VARIANT =
        SynchedEntityData.defineId(MushroomMonster.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_SPORE_TICKS =
        SynchedEntityData.defineId(MushroomMonster.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ATTACK_TICKS =
        SynchedEntityData.defineId(MushroomMonster.class, EntityDataSerializers.INT);

    private int sporeCooldown = 60;

    public MushroomMonster(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 26.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.24D)
            .add(Attributes.ATTACK_DAMAGE, 5.0D)
            .add(Attributes.ARMOR, 2.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D)
            .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    public static boolean checkMushroomTowerSpawnRules(
            EntityType<MushroomMonster> type,
            ServerLevelAccessor level,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
            && checkMobSpawnRules(type, level, spawnReason, pos, random);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, (byte) VARIANT_RED);
        builder.define(DATA_SPORE_TICKS, 0);
        builder.define(DATA_ATTACK_TICKS, 0);
    }

    public int getVariant() {
        return this.entityData.get(DATA_VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(DATA_VARIANT, (byte) (variant == VARIANT_MUSHGLOOM ? VARIANT_MUSHGLOOM : VARIANT_RED));
    }

    public int getSporeTicks() {
        return this.entityData.get(DATA_SPORE_TICKS);
    }

    public float getSporeProgress(float partialTick) {
        int ticks = this.getSporeTicks();
        if (ticks <= 0) return 0.0F;
        float remaining = Math.max(0.0F, ticks - partialTick);
        return 1.0F - (remaining / SPORE_PUFF_DURATION);
    }

    public float getAttackProgress(float partialTick) {
        int ticks = this.entityData.get(DATA_ATTACK_TICKS);
        if (ticks <= 0) return 0.0F;
        float remaining = Math.max(0.0F, ticks - partialTick);
        return 1.0F - (remaining / ATTACK_ANIM_DURATION);
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason spawnReason,
            @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        this.setVariant(level.getRandom().nextFloat() < 0.25F ? VARIANT_MUSHGLOOM : VARIANT_RED);
        return data;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.level().isClientSide()) {
            if (this.getSporeTicks() > 0) {
                spawnClientSporeParticles(this.getSporeTicks() == SPORE_PUFF_DURATION / 2 ? 10 : 2);
            } else if (this.getVariant() == VARIANT_MUSHGLOOM && this.random.nextInt(10) == 0) {
                this.level().addParticle(
                    ParticleTypes.GLOW,
                    this.getRandomX(0.7D),
                    this.getY() + 0.9D + this.random.nextDouble() * 0.45D,
                    this.getRandomZ(0.7D),
                    0.0D, 0.02D, 0.0D
                );
            }
            return;
        }

        int attackTicks = this.entityData.get(DATA_ATTACK_TICKS);
        if (attackTicks > 0) {
            this.entityData.set(DATA_ATTACK_TICKS, attackTicks - 1);
        }

        int sporeTicks = this.getSporeTicks();
        if (sporeTicks > 0) {
            int next = sporeTicks - 1;
            this.entityData.set(DATA_SPORE_TICKS, next);
            if (next == SPORE_PUFF_DURATION / 2) {
                releaseSporeBurst();
            }
        } else {
            if (this.sporeCooldown > 0) {
                this.sporeCooldown--;
            } else {
                LivingEntity target = this.getTarget();
                if (target != null && target.isAlive() && this.distanceToSqr(target) <= 12.25D && this.hasLineOfSight(target)) {
                    this.entityData.set(DATA_SPORE_TICKS, SPORE_PUFF_DURATION);
                    this.sporeCooldown = SPORE_PUFF_COOLDOWN + this.random.nextInt(40);
                    this.playSound(TwilightMoonshine.MUSHROOM_MONSTER_SPORE.get(), 0.85F, 0.85F);
                }
            }
        }
    }

    private void releaseSporeBurst() {
        this.playSound(TwilightMoonshine.MUSHROOM_MONSTER_SPORE.get(), 0.95F, 1.15F);
        if (this.level() instanceof ServerLevel serverLevel) {
            var particle = this.getVariant() == VARIANT_MUSHGLOOM
                ? ParticleTypes.WARPED_SPORE
                : ParticleTypes.CRIMSON_SPORE;
            serverLevel.sendParticles(particle, this.getX(), this.getY() + 0.95D, this.getZ(), 26, 1.1D, 0.45D, 1.1D, 0.04D);
            serverLevel.sendParticles(ParticleTypes.MYCELIUM, this.getX(), this.getY() + 0.85D, this.getZ(), 18, 1.2D, 0.4D, 1.2D, 0.02D);
        }
        AABB area = this.getBoundingBox().inflate(2.75D, 1.25D, 2.75D);
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (entity == this || entity instanceof MushroomMonster) continue;
            if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) continue;
            entity.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), this);
        }
    }

    private void spawnClientSporeParticles(int count) {
        var particle = this.getVariant() == VARIANT_MUSHGLOOM
            ? ParticleTypes.WARPED_SPORE
            : ParticleTypes.CRIMSON_SPORE;
        for (int index = 0; index < count; index++) {
            double vx = (this.random.nextDouble() - 0.5D) * 0.12D;
            double vy = 0.03D + this.random.nextDouble() * 0.06D;
            double vz = (this.random.nextDouble() - 0.5D) * 0.12D;
            this.level().addParticle(
                particle,
                this.getRandomX(0.9D),
                this.getY() + 0.85D + this.random.nextDouble() * 0.35D,
                this.getRandomZ(0.9D),
                vx, vy, vz
            );
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        this.entityData.set(DATA_ATTACK_TICKS, ATTACK_ANIM_DURATION);
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt) {
            this.playSound(TwilightMoonshine.MUSHROOM_MONSTER_ATTACK.get(), 0.9F, 0.95F + this.random.nextFloat() * 0.15F);
        }
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return TwilightMoonshine.MUSHROOM_MONSTER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return TwilightMoonshine.MUSHROOM_MONSTER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return TwilightMoonshine.MUSHROOM_MONSTER_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        this.playSound(TwilightMoonshine.MUSHROOM_MONSTER_STEP.get(), 0.45F, 0.9F + this.random.nextFloat() * 0.2F);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("MushroomVariant", (byte) this.getVariant());
        tag.putInt("SporeCooldown", this.sporeCooldown);
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        this.setVariant(tag.getByteOr("MushroomVariant", (byte) VARIANT_RED));
        this.sporeCooldown = tag.getIntOr("SporeCooldown", 60);
    }
}
