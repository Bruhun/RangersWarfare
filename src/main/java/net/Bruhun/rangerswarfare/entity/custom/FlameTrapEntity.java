package net.Bruhun.rangerswarfare.entity.custom;

import java.util.List;
import java.util.UUID;

import net.Bruhun.rangerswarfare.Config;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class FlameTrapEntity extends Entity {

    private static final double[][] FLAME_DIRECTIONS = {
            { 1.0, 0.0 }, { -1.0, 0.0 }, { 0.0, 1.0 }, { 0.0, -1.0 } };

    private int activeTicksRemaining;
    private UUID ownerUUID;

    public FlameTrapEntity(EntityType<? extends FlameTrapEntity> entityType, Level world) {
        super(entityType, world);
    }

    public void setOwner(UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        this.activeTicksRemaining = compound.getInt("ActiveTicks");
        if (compound.hasUUID("OwnerUUID")) {
            this.ownerUUID = compound.getUUID("OwnerUUID");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putInt("ActiveTicks", this.activeTicksRemaining);
        if (this.ownerUUID != null) {
            compound.putUUID("OwnerUUID", this.ownerUUID);
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.activeTicksRemaining > 0) {
            this.activeTicksRemaining--;
            ServerLevel level = (ServerLevel) this.level();
            if (this.tickCount % 2 == 0) {
                spawnFlameJets(level);
            }
            if (this.tickCount % 10 == 0) {
                burnTargetsInRange();
            }
            if (this.activeTicksRemaining <= 0) {
                this.discard();
            }
        } else {
            if (!findTargetsInRange(Config.FLAME_TRAP_BURN_DISTANCE.get()).isEmpty()) {
                this.activeTicksRemaining = (int) (Config.FLAME_TRAP_BURN_DURATION.get() * 20);
                burnTargetsInRange();
            }
        }
    }

    private void spawnFlameJets(ServerLevel level) {
        for (double[] direction : FLAME_DIRECTIONS) { // This implementation is bit iffy, particles does not reflect true distance
            level.sendParticles(ParticleTypes.FLAME,
                    this.getX(), this.getY() + 0.8, this.getZ(),
                    0, direction[0], 0.02, direction[1],
                    Config.FLAME_TRAP_BURN_DISTANCE.get() * 0.05 );
        }
    }

    private void burnTargetsInRange() {
        findTargetsInRange(Config.FLAME_TRAP_BURN_DISTANCE.get()).forEach(target -> {
            target.hurt(level().damageSources().onFire(), Config.FLAME_TRAP_BURN_DAMAGE.get().floatValue());
            target.setRemainingFireTicks(Config.FLAME_TRAP_BURN_DURATION.get().intValue() * 20);
        });
    }

    public List<LivingEntity> findTargetsInRange(double radius) {
        double radiusSquared = radius * radius;
        return this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius),
                entity -> entity.isAlive()
                        && (entity instanceof Mob || entity instanceof Player)
                        && (this.ownerUUID == null || !entity.getUUID().equals(this.ownerUUID))
                        && entity.distanceToSqr(this) <= radiusSquared);
    }
}
