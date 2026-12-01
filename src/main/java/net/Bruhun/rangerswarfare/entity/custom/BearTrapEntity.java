package net.Bruhun.rangerswarfare.entity.custom;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.damage.ModDamageTypes;
import net.Bruhun.rangerswarfare.entity.ModAttachments;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.item.custom.GhillieSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
            new TrapSetting("damage", 0.0, 10.0, 1.0),
            new TrapSetting("duration", 0.0, 10.0, 0.5),
            new TrapSetting("maxUses", 0.0, 30.0, 1.0),
            new TrapSetting(TrapTargetMode.SETTING_KEY, 0.0, TrapTargetMode.values().length - 1, 1.0));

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
            case 2 -> Config.BEAR_TRAP_MAX_USES.get();
            default -> Config.TRAP_TARGET_MODE.get();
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


    public double getDamage() {
        return getSettingValue(0);
    }

    public double getDuration() {
        return getSettingValue(1);
    }

    public double getDistance() {
        return 1.0;
    }

    public TrapTargetMode getTargetMode() {
        return TrapTargetMode.fromValue(getSettingValue(3));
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
        // Mark the target so nearby traps never steal it while this trap holds it.
        target.setData(ModAttachments.TRAPPED_BY, this.getUUID());
        target.hurt(this.level().damageSources().source(ModDamageTypes.TRAP, this), (float) getDamage());
        this.activeTicksRemaining = Math.max((int) (getDuration() * 20), 1);
        this.level().playSound(null, this.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private void holdTarget() {
        if (this.trappedTarget == null || !this.trappedTarget.isAlive()) {
            this.releaseTarget();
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
        if (this.trappedTarget != null) {
            this.trappedTarget.removeData(ModAttachments.TRAPPED_BY);
        }
        this.trappedTarget = null;
        this.trappedTargetUUID = null;
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        // Release on every removal path (pickup, exhaust, commands, chunk unload) so the
        // target is never left with a stale TRAPPED_BY marker or a dangling hold.
        this.releaseTarget();
        super.remove(reason);
    }

    private List<LivingEntity> findTargetsInRange(double radius) {
        double radiusSquared = radius * radius;
        TrapTargetMode targetMode = getTargetMode();
        return this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius),
                entity -> entity.isAlive()
                        && !entity.hasData(ModAttachments.TRAPPED_BY)
                        && !GhillieSet.isTrapStealthy(entity)
                        && targetMode.canTarget(entity, this.getOwnerUUID())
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
