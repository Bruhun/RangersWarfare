package net.Bruhun.rangerswarfare.entity.custom;

import java.util.List;

import net.Bruhun.rangerswarfare.Config;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

public class FlameTrapEntity extends Entity {
    public FlameTrapEntity(EntityType<? extends FlameTrapEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {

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
        List<Mob> mobsInRange = findMobsInRange(Config.FLAME_TRAP_BURN_DISTANCE.get());
        if (!mobsInRange.isEmpty()) {
            ServerLevel level = (ServerLevel) this.level();

            level.sendParticles(ParticleTypes.FLAME,
                    this.getX(),this.getY(),this.getZ(),
                    10, 0.5, 0.5, 0.5, 0.05);

            mobsInRange.forEach(mob -> {
                mob.hurt(level().damageSources().onFire(), Config.FLAME_TRAP_BURN_DAMAGE.get().floatValue());
                mob.setRemainingFireTicks(Config.FLAME_TRAP_BURN_DURATION.get().intValue() * 20);
            });

            this.discard(); // this will have to change. discard > drop depleted trap or else.
        }
    }

    public List<Mob> findMobsInRange(double radius) {
        double radiusSquared = radius * radius;
        return this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(radius),
                mob -> mob.isAlive() && mob.distanceToSqr(this) <= radiusSquared);
    }
}
