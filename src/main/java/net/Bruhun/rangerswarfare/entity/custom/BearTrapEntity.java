package net.Bruhun.rangerswarfare.entity.custom;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.block.BrokenTrapBlock;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

public class BearTrapEntity extends AbstractTrapEntity{

    private static final int COOLDOWN_TICKS = 20;

    public static final int TRIGGER_TICKS = 4;

    private static final EntityDataAccessor<Integer> DATA_TRIGGER_TICKS =
            SynchedEntityData.defineId(BearTrapEntity.class, EntityDataSerializers.INT);

    private static final List<TrapSetting> SETTINGS = List.of(
            new TrapSetting("damage", 0.0, 50.0, 0.5),
            new TrapSetting("duration", 0.0, 30.0, 0.5),
            new TrapSetting("maxUses", 0.0, 1000.0, 1.0));

    private int activeTicksRemaining;
    private int cooldownTicksRemaining;
    private UUID trappedTargetUUID;
    private LivingEntity trappedTarget;

    public BearTrapEntity(EntityType<? extends BearTrapEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_TRIGGER_TICKS, 0);
    }

    @Override
    public List<TrapSetting> getSettings() {
        return SETTINGS;
    }

    @Override
    protected double getDefaultSetting(int index) {
        return switch (index) {
            case 0 -> Config.BEAR_TRAP_DAMAGE.get();
            case 1 -> Config.BEAR_TRAP_DURATION.get();
            default -> Config.BEAR_TRAP_MAX_USES.get();
        };
    }

    @Override
    protected int getDefaultMaxUses() {
        int uses = Config.BEAR_TRAP_MAX_USES.get();
        return uses <= 0 ? -1 : uses;
    }

    @Override
    protected int getMaxUsesIndex() {
        return 2;
    }

    @Override
    public ItemStack getTrapItem() {
        return new ItemStack(ModItems.BEAR_TRAP.get());
    }

    @Override
    public BrokenTrapBlock.TrapType getTrapType() {
        return BrokenTrapBlock.TrapType.BEAR;
    }

    public double getDamage() {
        return getSettingValue(0);
    }

    public double getDuration() {
        return getSettingValue(1);
    }

    public double getDistance() {
        return 1.0;
    }

    public int getTriggerTicks() {
        return this.entityData.get(DATA_TRIGGER_TICKS);
    }

    private void setTriggerTicks(int ticks) {
        this.entityData.set(DATA_TRIGGER_TICKS, ticks);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.activeTicksRemaining > 0) {
            this.activeTicksRemaining--;
            if (getTriggerTicks() < TRIGGER_TICKS) {
                setTriggerTicks(getTriggerTicks() + 1);
            }
            holdTarget();
            if (this.activeTicksRemaining <= 0) {
                finishActivePhase();
            }
        } else if (this.cooldownTicksRemaining > 0) {
            this.cooldownTicksRemaining--;
            if (getTriggerTicks() > 0) {
                setTriggerTicks(getTriggerTicks() - 1);
            }
        } else {
            if (getTriggerTicks() > 0) {
                setTriggerTicks(getTriggerTicks() - 1);
            }
            if (this.tickCount % 10 == 0) {
                List<LivingEntity> targets = findTargetsInRange(getDistance());
                if (!targets.isEmpty()) {
                    activate(targets.get(0));
                }
            }
        }
    }

    private void activate(LivingEntity target) {
        this.trappedTarget = target;
        this.trappedTargetUUID = target.getUUID();
        target.hurt(this.level().damageSources().generic(), (float) getDamage());
        this.activeTicksRemaining = Math.max((int) (getDuration() * 20), 1);
        this.level().playSound(null, this.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private void holdTarget() {
        if (this.trappedTarget == null || !this.trappedTarget.isAlive()) {
            this.trappedTarget = null;
            return;
        }
        Vec3 holdPos = new Vec3(this.getX(), this.getY(), this.getZ());
        this.trappedTarget.setDeltaMovement(Vec3.ZERO);
        this.trappedTarget.fallDistance = 0.0F;
        if (this.trappedTarget.distanceToSqr(holdPos) > 0.04) {
            this.trappedTarget.setPos(holdPos.x, holdPos.y, holdPos.z);
        }
    }

    private void finishActivePhase() {
        this.releaseTarget();
        if (getUsesRemaining() == -1 || getUsesRemaining() > 1) {
            this.consumeUse();
            this.cooldownTicksRemaining = COOLDOWN_TICKS;
            this.level().playSound(null, this.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        } else {
            this.exhaust();
        }
    }

    private void releaseTarget() {
        this.trappedTarget = null;
        this.trappedTargetUUID = null;
    }

    private List<LivingEntity> findTargetsInRange(double radius) {
        double radiusSquared = radius * radius;
        return this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius),
                entity -> entity.isAlive()
                        && (entity instanceof Mob || entity instanceof Player)
                        && (this.getOwnerUUID() == null || !entity.getUUID().equals(this.getOwnerUUID()))
                        && entity.distanceToSqr(this) <= radiusSquared
                        && entity.hasLineOfSight(this));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.activeTicksRemaining = compound.getInt("ActiveTicks");
        this.cooldownTicksRemaining = compound.getInt("CooldownTicks");
        if (compound.hasUUID("TrappedTarget")) {
            this.trappedTargetUUID = compound.getUUID("TrappedTarget");
            if (this.level() instanceof ServerLevel serverLevel
                    && serverLevel.getEntity(this.trappedTargetUUID) instanceof LivingEntity living) {
                this.trappedTarget = living;
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("ActiveTicks", this.activeTicksRemaining);
        compound.putInt("CooldownTicks", this.cooldownTicksRemaining);
        if (this.trappedTargetUUID != null) {
            compound.putUUID("TrappedTarget", this.trappedTargetUUID);
        }
    }
}
