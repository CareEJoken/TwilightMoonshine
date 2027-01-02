package twilightmoonshine.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import twilightforest.entity.EnforcedHomePoint;
import twilightforest.entity.boss.IBossLootBuffer;
import twilightforest.init.TFBlocks;
import twilightforest.loot.TFLootTables;
import twilightforest.util.entities.EntityUtil;
import twilightmoonshine.TwilightMoonshine;

public class MushroomKing extends Monster implements IBossLootBuffer, EnforcedHomePoint {
    private static final EntityDataAccessor<Integer> DATA_SPORE_TICKS =
        SynchedEntityData.defineId(MushroomKing.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ATTACK_TICKS =
        SynchedEntityData.defineId(MushroomKing.class, EntityDataSerializers.INT);

    private static final int SPORE_ANIM_LENGTH = 26;
    private static final int ATTACK_ANIM_LENGTH = 14;

    private final ServerBossEvent bossEvent = new ServerBossEvent(
        this.getUUID(), this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);

    private final NonNullList<ItemStack> dyingInventory = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
    @Nullable
    private GlobalPos restrictionPoint;

    private int sporeCooldown = 80;
    private int summonCooldown = 140;
    private int prevSporeTicks;
    private int prevAttackTicks;

    public MushroomKing(EntityType<? extends MushroomKing> type, Level level) {
        super(type, level);
        this.xpReward = 80;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 180.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.25D)
            .add(Attributes.ATTACK_DAMAGE, 8.0D)
            .add(Attributes.ATTACK_KNOCKBACK, 1.1D)
            .add(Attributes.ARMOR, 6.0D)
            .add(Attributes.FOLLOW_RANGE, 28.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPORE_TICKS, 0);
        builder.define(DATA_ATTACK_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, false));
        this.addRestrictionGoals(this, this.goalSelector);
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public @Nullable GlobalPos getRestrictionPoint() {
        return this.restrictionPoint;
    }

    @Override
    public void setRestrictionPoint(@Nullable GlobalPos pos) {
        this.restrictionPoint = pos;
    }

    @Override
    public int getHomeRadius() {
        return 16;
    }

    @Override
    public NonNullList<ItemStack> getItemStacks() {
        return this.dyingInventory;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.saveHomePointToNbt(output);
        this.addDeathItemsSaveData(output, this.registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.loadHomePointFromNbt(input);
        this.readDeathItemsSaveData(input, this.registryAccess());
    }

    @Override
    protected boolean shouldDropLoot(ServerLevel level) {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_DROPS)) {
            LootParams lootParams = TFLootTables.createLootParams(this, true, source).create(LootContextParamSets.ENTITY);
            IBossLootBuffer.saveDropsIntoBoss(this, lootParams, serverLevel);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        if (reason == RemovalReason.KILLED && this.level() instanceof ServerLevel serverLevel) {
            BlockPos chestPos = EntityUtil.bossChestLocation(this);
            IBossLootBuffer.depositDropsIntoChest(this, TFBlocks.CANOPY_CHEST.get().defaultBlockState(), chestPos, serverLevel);
        }
    }

    @Override
    public void checkDespawn() {
        if (this.level().getDifficulty() == Difficulty.PEACEFUL && !this.isRemoved()) {
            if (this.isRestrictionPointValid(this.level().dimension()) && this.getRestrictionPoint() != null) {
                this.level().setBlockAndUpdate(
                    this.getRestrictionPoint().pos(),
                    TwilightMoonshine.MUSHROOM_KING_BOSS_SPAWNER.get().defaultBlockState()
                );
            }
            this.discard();
            return;
        }
        super.checkDespawn();
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(MobEffects.POISON) && super.canBeAffected(effect);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    public boolean isEnraged() {
        return this.getHealth() <= this.getMaxHealth() * 0.5F;
    }

    public float getSporeProgress(float partialTick) {
        float current = this.entityData.get(DATA_SPORE_TICKS);
        float interp = this.prevSporeTicks + (current - this.prevSporeTicks) * partialTick;
        return Math.clamp(interp / (float) SPORE_ANIM_LENGTH, 0.0F, 1.0F);
    }

    public float getAttackProgress(float partialTick) {
        float current = this.entityData.get(DATA_ATTACK_TICKS);
        float interp = this.prevAttackTicks + (current - this.prevAttackTicks) * partialTick;
        return Math.clamp(interp / (float) ATTACK_ANIM_LENGTH, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.prevSporeTicks = this.entityData.get(DATA_SPORE_TICKS);
        this.prevAttackTicks = this.entityData.get(DATA_ATTACK_TICKS);
        super.tick();

        if (!this.level().isClientSide()) {
            this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            this.bossEvent.setColor(this.isEnraged() ? BossEvent.BossBarColor.PINK : BossEvent.BossBarColor.PURPLE);

            int spore = this.entityData.get(DATA_SPORE_TICKS);
            if (spore > 0) {
                this.entityData.set(DATA_SPORE_TICKS, spore - 1);
                if (spore == SPORE_ANIM_LENGTH / 2) {
                    this.releaseSporeNova();
                }
            }
            int atk = this.entityData.get(DATA_ATTACK_TICKS);
            if (atk > 0) {
                this.entityData.set(DATA_ATTACK_TICKS, atk - 1);
            }

            if (this.sporeCooldown > 0) this.sporeCooldown--;
            if (this.summonCooldown > 0) this.summonCooldown--;

            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive()) {
                double distSq = this.distanceToSqr(target);
                if (this.sporeCooldown <= 0 && distSq <= 36.0D) {
                    this.entityData.set(DATA_SPORE_TICKS, SPORE_ANIM_LENGTH);
                    this.sporeCooldown = this.isEnraged() ? 95 : 140;
                    this.playSound(TwilightMoonshine.MUSHROOM_KING_SPORE_NOVA.get(), 0.9F, 0.82F);
                } else if (this.isEnraged() && this.summonCooldown <= 0 && distSq <= 196.0D) {
                    this.summonRoyalGuards();
                    this.summonCooldown = 260;
                }
            }
        } else {
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(
                    this.isEnraged() ? ParticleTypes.WITCH : ParticleTypes.SPORE_BLOSSOM_AIR,
                    this.getRandomX(0.85D),
                    this.getY(0.32D) + this.random.nextDouble() * 0.45D,
                    this.getRandomZ(0.85D),
                    (this.random.nextDouble() - 0.5D) * 0.03D,
                    -0.02D,
                    (this.random.nextDouble() - 0.5D) * 0.03D
                );
            }
            if (this.random.nextInt(8) == 0) {
                this.level().addParticle(
                    ParticleTypes.END_ROD,
                    this.getRandomX(0.55D),
                    this.getY(0.28D) + this.random.nextDouble() * 0.35D,
                    this.getRandomZ(0.55D),
                    0.0D, -0.015D, 0.0D
                );
            }
        }
    }

    private void releaseSporeNova() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        serverLevel.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, this.getX(), this.getY(0.55D), this.getZ(), 42, 2.2D, 0.8D, 2.2D, 0.06D);
        serverLevel.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY(0.45D), this.getZ(), 32, 2.4D, 0.5D, 2.4D, 0.08D);
        this.playSound(TwilightMoonshine.MUSHROOM_KING_SPORE_NOVA.get(), 1.25F, 1.05F);

        AABB area = this.getBoundingBox().inflate(5.5D, 2.0D, 5.5D);
        for (LivingEntity nearby : serverLevel.getEntitiesOfClass(LivingEntity.class, area,
            entity -> entity != this && !(entity instanceof MushroomMonster) && entity.isAlive() && !entity.isSpectator())) {
            nearby.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
            nearby.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0));
            double dx = nearby.getX() - this.getX();
            double dz = nearby.getZ() - this.getZ();
            double len = Math.max(0.01D, Math.hypot(dx, dz));
            nearby.push((dx / len) * 0.65D, 0.25D, (dz / len) * 0.65D);
        }
    }

    private void summonRoyalGuards() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        int existing = serverLevel.getEntitiesOfClass(MushroomMonster.class, this.getBoundingBox().inflate(14.0D)).size();
        if (existing >= 4) return;

        int toSpawn = Math.min(2, 4 - existing);
        for (int i = 0; i < toSpawn; i++) {
            MushroomMonster guard = TwilightMoonshine.MUSHROOM_MONSTER.get().create(serverLevel, EntitySpawnReason.REINFORCEMENT);
            if (guard == null) continue;
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double gx = this.getX() + Math.cos(angle) * 2.2D;
            double gz = this.getZ() + Math.sin(angle) * 2.2D;
            guard.snapTo(gx, this.getY(), gz, this.random.nextFloat() * 360.0F, 0.0F);
            guard.setVariant(this.random.nextBoolean() ? MushroomMonster.VARIANT_MUSHGLOOM : MushroomMonster.VARIANT_RED);
            guard.setTarget(this.getTarget());
            serverLevel.addFreshEntity(guard);
            serverLevel.sendParticles(ParticleTypes.WITCH, gx, this.getY() + 0.8D, gz, 16, 0.4D, 0.5D, 0.4D, 0.05D);
        }
        this.playSound(TwilightMoonshine.MUSHROOM_KING_SUMMON.get(), 1.15F, 0.9F);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        this.entityData.set(DATA_ATTACK_TICKS, ATTACK_ANIM_LENGTH);
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.playSound(TwilightMoonshine.MUSHROOM_KING_ATTACK.get(), 1.0F, 0.95F + this.random.nextFloat() * 0.15F);
            if (target instanceof LivingEntity living && this.random.nextFloat() < 0.45F) {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
            }
        }
        return hit;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return TwilightMoonshine.MUSHROOM_KING_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return TwilightMoonshine.MUSHROOM_KING_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return TwilightMoonshine.MUSHROOM_KING_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }
}
