package net.Bruhun.rangerswarfare.entity.custom;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.block.BrokenTrapBlock;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class CatapultEntity extends AbstractTrapEntity {

    private static final List<TrapSetting> SETTINGS = List.of(
            new TrapSetting("force", 0.5, 5.0, 0.1),
            new TrapSetting("launchAngle", 5.0, 90.0, 1.0),
            new TrapSetting("maxUses", 0.0, 100.0, 1.0));

    private static final double FORCE_TO_VELOCITY = 1.0;
    private static final int THROW_COOLDOWN_TICKS = 20;

    private static final EntityDataAccessor<Integer> DATA_CHARGE =
            SynchedEntityData.defineId(CatapultEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CHARGE_MAX =
            SynchedEntityData.defineId(CatapultEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PITCH =
            SynchedEntityData.defineId(CatapultEntity.class, EntityDataSerializers.INT);

    private int chargeTicks;
    private int throwCooldown;

    public CatapultEntity(EntityType<? extends CatapultEntity> entityType, Level world) {
        super(entityType, world);
        this.entityData.set(DATA_PITCH, getRawSetting(1));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_CHARGE, 0);
        builder.define(DATA_CHARGE_MAX, 0);
        builder.define(DATA_PITCH, 0);
    }

    @Override
    public List<TrapSetting> getSettings() {
        return SETTINGS;
    }

    @Override
    protected double getDefaultSetting(int index) {
        return switch (index) {
            case 0 -> Config.CATAPULT_FORCE.get();
            case 1 -> Config.CATAPULT_LAUNCH_ANGLE.get();
            default -> Config.CATAPULT_MAX_USES.get();
        };
    }

    @Override
    protected int getDefaultMaxUses() {
        int uses = Config.CATAPULT_MAX_USES.get();
        return uses <= 0 ? -1 : uses;
    }

    @Override
    protected int getMaxUsesIndex() {
        return 2;
    }

    @Override
    public ItemStack getTrapItem() {
        return new ItemStack(ModItems.CATAPULT.get());
    }

    @Override
    public BrokenTrapBlock.TrapType getTrapType() {
        return BrokenTrapBlock.TrapType.CATAPULT;
    }

    @Override
    protected void onToolShiftInteract(Player player) {
        Vec3 pivot = this.position();
        Vec3 eye = player.getEyePosition();
        double dx = pivot.x - eye.x;
        double dz = pivot.z - eye.z;
        if (dx * dx + dz * dz < 0.01) {
            return;
        }
        this.setYRot((float) Math.toDegrees(Math.atan2(-dx, dz)));
        this.level().playSound(null, this.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(),
                SoundSource.BLOCKS, 1.0F, 1.2F);
    }

    @Override
    public void setSettingValue(int index, double value) {
        super.setSettingValue(index, value);
        if (index == 1) {
            this.entityData.set(DATA_PITCH, getRawSetting(1));
        }
    }

    public double getForce() {
        return getSettingValue(0);
    }

    public double getLaunchAngle() {
        return getSettingValue(1);
    }

    public int getCharge() {
        return this.entityData.get(DATA_CHARGE);
    }

    public int getChargeMax() {
        return this.entityData.get(DATA_CHARGE_MAX);
    }

    public float getLaunchPitch() {
        return this.entityData.get(DATA_PITCH) / 10.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.throwCooldown > 0) {
            this.throwCooldown--;
        }
        if (this.chargeTicks == 0 && this.tickCount % 5 != 0) {
            return;
        }

        List<LivingEntity> targets = findTargets(new AABB(this.blockPosition()).inflate(1.0));
        if (targets.isEmpty()) {
            if (this.chargeTicks > 0) {
                this.chargeTicks = 0;
                this.entityData.set(DATA_CHARGE, 0);
            }
            return;
        }

        if (this.chargeTicks == 0) {
            int maxTicks = Math.max((int) (Config.CATAPULT_CHARGE_SECONDS.get() * 20), 1);
            this.entityData.set(DATA_CHARGE_MAX, maxTicks);
        }
        this.chargeTicks++;
        this.entityData.set(DATA_CHARGE, this.chargeTicks);

        if (this.chargeTicks >= getChargeMax()) {
            throwEntities(targets);
            this.chargeTicks = 0;
            this.entityData.set(DATA_CHARGE, 0);
            this.throwCooldown = THROW_COOLDOWN_TICKS;
            this.consumeUse();
        }
    }

    private void throwEntities(List<LivingEntity> targets) {
        double pitch = Math.clamp(getLaunchAngle(), 5, 90);
        double force = getForce();

        Vec3 direction = Vec3.directionFromRotation((float) -pitch, this.getYRot() + 180.0F);

        for (LivingEntity e : targets) {
            e.setDeltaMovement(direction.scale(force * FORCE_TO_VELOCITY));
            e.fallDistance = 0.0F;
            e.hurtMarked = true;
        }
        this.level().playSound(null, blockPosition(), SoundEvents.PISTON_EXTEND,
                SoundSource.BLOCKS, 0.8F, 1.0F);
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.5, getZ(),
                    10, 0.3, 0.1, 0.3, 0.05);
        }
    }
}
