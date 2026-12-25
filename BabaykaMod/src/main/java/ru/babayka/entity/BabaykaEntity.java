package ru.babayka.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import ru.babayka.registry.ModSounds;

import java.util.EnumSet;

/**
 * Главная сущность. Стадия синхронизируется на клиент и управляет скоростью,
 * уроном, анимацией и поведением преследования.
 */
public class BabaykaEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Integer> STAGE =
            SynchedEntityData.defineId(BabaykaEntity.class, EntityDataSerializers.INT);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.babayka.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.babayka.walk");
    private static final RawAnimation SPRINT = RawAnimation.begin().thenLoop("animation.babayka.sprint");
    private static final RawAnimation CRAWL = RawAnimation.begin().thenLoop("animation.babayka.crawl");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int retreatUntilTick = 0;
    private int nextScreamTick = 0;
    private int dawnRetreatTick = 0;
    private Vec3 retreatDestination;

    public BabaykaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 48.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 52.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STAGE, 1);
    }

    public int getStage() {
        return this.entityData.get(STAGE);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BabaykaHuntStage", this.getStage());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BabaykaHuntStage")) {
            this.setStage(tag.getInt("BabaykaHuntStage"));
        }
    }

    public void setStage(int stage) {
        int safeStage = Math.max(1, Math.min(3, stage));
        // Стадия не может откатываться назад из-за другого игрока или повторного вызова.
        if (safeStage <= this.getStage()) return;
        this.entityData.set(STAGE, safeStage);
        if (!this.level().isClientSide && safeStage == 3) {
            // Переход в ярость немедленно отменяет восстановление после атаки второй стадии.
            this.retreatUntilTick = 0;
            this.retreatDestination = null;
            this.getNavigation().stop();
            if (this.nextScreamTick == 0) this.nextScreamTick = this.tickCount + 1;
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, true) {
            @Override
            public boolean canUse() {
                return BabaykaEntity.this.getStage() >= 2
                        && BabaykaEntity.this.tickCount >= BabaykaEntity.this.retreatUntilTick
                        && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return BabaykaEntity.this.getStage() >= 2
                        && BabaykaEntity.this.tickCount >= BabaykaEntity.this.retreatUntilTick
                        && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(2, new Goal() {
            {
                this.setFlags(EnumSet.of(Goal.Flag.MOVE));
            }

            @Override
            public boolean canUse() {
                return BabaykaEntity.this.getStage() == 2
                        && BabaykaEntity.this.retreatDestination != null
                        && BabaykaEntity.this.tickCount < BabaykaEntity.this.retreatUntilTick;
            }

            @Override
            public boolean canContinueToUse() {
                return this.canUse() && !BabaykaEntity.this.getNavigation().isDone();
            }

            @Override
            public void start() {
                Vec3 destination = BabaykaEntity.this.retreatDestination;
                if (destination != null) {
                    BabaykaEntity.this.getNavigation().moveTo(
                            destination.x, destination.y, destination.z, 1.15D);
                }
            }

            @Override
            public void stop() {
                BabaykaEntity.this.getNavigation().stop();
                BabaykaEntity.this.retreatDestination = null;
            }
        });
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        // В низких проходах уменьшаем хитбокс: 1 блок — ползком, 2 блока — пригнувшись.
        // Поза синхронизируется стандартным EntityDataAccessor Minecraft.
        BlockPos feet = this.blockPosition();
        boolean blockedAtHead = !this.level().getBlockState(feet.above()).getCollisionShape(this.level(), feet.above()).isEmpty();
        boolean blockedWhenCrouched = !this.level().getBlockState(feet.above(2)).getCollisionShape(this.level(), feet.above(2)).isEmpty();
        Pose desiredPose = blockedAtHead ? Pose.SWIMMING
                : (blockedWhenCrouched ? Pose.CROUCHING : Pose.STANDING);
        if (this.getPose() != desiredPose) this.setPose(desiredPose);

        // В Верхнем мире охота обрывается на рассвете: существо растворяется в тумане.
        if (this.level().dimension().equals(Level.OVERWORLD) && this.level().isDay()
                && this.getStage() >= 2) {
            if (this.dawnRetreatTick == 0) this.dawnRetreatTick = this.tickCount + 80;
            if (this.tickCount >= this.dawnRetreatTick) {
                this.discard();
                return;
            }
        }

        Player nearest = this.level().getNearestPlayer(this, 48.0D);
        if ((this.getTarget() == null || !this.getTarget().isAlive())
                && nearest != null && this.getStage() >= 2
                && this.tickCount >= this.retreatUntilTick) {
            this.setTarget(nearest);
        }

        if (nearest != null && this.getStage() == 1 && this.distanceToSqr(nearest) < 100.0D
                && isLookedAtBy(nearest)) {
            // На первой стадии Бабайка исчезает, если игрок поймал её взглядом.
            this.discard();
            return;
        }

        double speed = this.getStage() == 3 ? 0.42D : (this.getStage() == 2 ? 0.30D : 0.20D);
        if (this.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed);
        }
        if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(this.getStage() == 3 ? 18.0D : 4.0D);
        }

        if (this.getStage() == 3 && this.tickCount >= this.nextScreamTick) {
            this.playSound(ModSounds.CHASE_SCREAM.get(), 1.35F, 0.82F + this.getRandom().nextFloat() * 0.12F);
            this.nextScreamTick = this.tickCount + 100;
        }

        if (this.getStage() == 3 && this.tickCount % 8 == 0) {
            breakWoodenDoorAhead();
        }
    }

    private boolean isLookedAtBy(Player player) {
        if (!player.hasLineOfSight(this)) return false;
        Vec3 look = player.getViewVector(1.0F).normalize();
        Vec3 toEntity = this.position().subtract(player.getEyePosition()).normalize();
        return look.dot(toEntity) > 0.965D;
    }

    private void breakWoodenDoorAhead() {
        Direction direction = this.getDirection();
        BlockPos front = this.blockPosition().relative(direction);
        for (int dy = 0; dy <= 1; dy++) {
            BlockPos check = front.above(dy);
            if (this.level().getBlockState(check).is(BlockTags.WOODEN_DOORS)) {
                this.level().destroyBlock(check, true, this);
            }
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            if (this.getStage() == 2) {
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
                // После короткой атаки отступает в темноту на четыре секунды.
                this.retreatUntilTick = this.tickCount + 80;
                this.setTarget(null);
                // Отходим от игрока, пока восстанавливаемся, вместо простого замирания.
                Vec3 away = this.position().subtract(living.position());
                if (away.lengthSqr() < 0.0001D) away = this.getLookAngle().scale(-1.0D);
                this.retreatDestination = this.position().add(away.normalize().scale(8.0D));
            } else if (this.getStage() == 3) {
                living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 0));
            }
        }
        return hit;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getStage() == 1 ? ModSounds.WHISPER.get() : ModSounds.AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return ModSounds.RUSTLE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CHASE_SCREAM.get();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        if (pose == Pose.SWIMMING) return EntityDimensions.scalable(0.72F, 0.62F);
        if (pose == Pose.CROUCHING) return EntityDimensions.scalable(0.72F, 1.48F);
        return super.getDimensions(pose);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 4, state -> {
            if (this.getPose() == Pose.SWIMMING || this.getPose() == Pose.CROUCHING) {
                return state.setAndContinue(CRAWL);
            }
            if (state.isMoving()) {
                return state.setAndContinue(this.getStage() == 3 ? SPRINT : WALK);
            }
            return state.setAndContinue(IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
