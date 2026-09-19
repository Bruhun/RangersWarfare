package net.Bruhun.rangerswarfare.entity.custom;

import java.util.List;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.block.BrokenTrapBlock;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FlameTrapEntity extends AbstractTrapEntity {

    private static final double[][] FLAME_DIRECTIONS = {
            { 1.0, 0.0 }, { -1.0, 0.0 }, { 0.0, 1.0 }, { 0.0, -1.0 } };

    private static final List<TrapSetting> SETTINGS = List.of(
            new TrapSetting("damage", 0.0, 50.0, 0.1),
            new TrapSetting("duration", 0.0, 30.0, 0.1),
            new TrapSetting("distance", 1.0, 15.0, 0.1),
            new TrapSetting("maxUses", 0.0, 100.0, 1.0));

    private int activeTicksRemaining;

    public FlameTrapEntity(EntityType<? extends FlameTrapEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    public List<TrapSetting> getSettings() {
        return SETTINGS;
    }

    @Override
    protected double getDefaultSetting(int index) {
        return switch (index) {
            case 0 -> Config.FLAME_TRAP_BURN_DAMAGE.get();
            case 1 -> Config.FLAME_TRAP_BURN_DURATION.get();
            case 2 -> Config.FLAME_TRAP_BURN_DISTANCE.get();
            default -> Config.FLAME_TRAP_MAX_USES.get();
        };
    }

    @Override
    protected int getDefaultMaxUses() {
        int uses = Config.FLAME_TRAP_MAX_USES.get();
        return uses <= 0 ? -1 : uses;
    }

    @Override
    protected int getMaxUsesIndex() {
        return 3;
    }

    @Override
    public ItemStack getTrapItem() {
        return new ItemStack(ModItems.FLAME_TRAP.get());
    }

    @Override
    public BrokenTrapBlock.TrapType getTrapType() {
        return BrokenTrapBlock.TrapType.FLAME;
    }

    public double getDamage() {
        return getSettingValue(0);
    }

    public double getDuration() {
        return getSettingValue(1);
    }

    public double getDistance() {
        return getSettingValue(2);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.activeTicksRemaining > 0) {
            this.activeTicksRemaining--;
            if (this.tickCount % 2 == 0) {
                spawnFlameJets((ServerLevel) this.level());
            }
            if (this.tickCount % 10 == 0) {
                burnTargetsInRange();
            }
            if (this.tickCount % 20 == 0) {
                this.level().playSound(null, this.blockPosition(), SoundEvents.FIRE_AMBIENT,
                        SoundSource.BLOCKS, 0.8F, 0.5F);
            }
        } else if (this.tickCount % 10 == 0) {
            List<LivingEntity> targets = findTargetsInRange(getDistance());
            if (!targets.isEmpty()) {
                this.activeTicksRemaining = Math.max((int) (getDuration() * 20), 1);
                burnTargets(targets);
                this.level().playSound(null, this.blockPosition(), SoundEvents.FIRECHARGE_USE,
                        SoundSource.BLOCKS, 1.0F, 1.0F);
                this.consumeUse();
            }
        }
    }

    private void spawnFlameJets(ServerLevel level) {
        for (double[] direction : FLAME_DIRECTIONS) {
            level.sendParticles(ParticleTypes.FLAME,
                    this.getX(), this.getY() + 0.8, this.getZ(),
                    0, direction[0], 0.02, direction[1],
                    getDistance() * 0.05);
        }
    }

    private void burnTargetsInRange() {
        burnTargets(findTargetsInRange(getDistance()));
    }

    private void burnTargets(List<LivingEntity> targets) {
        targets.forEach(target -> {
            target.hurt(this.level().damageSources().onFire(), (float) getDamage());
            target.setRemainingFireTicks((int) (getDuration() * 20));
        });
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
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("ActiveTicks", this.activeTicksRemaining);
    }
}
