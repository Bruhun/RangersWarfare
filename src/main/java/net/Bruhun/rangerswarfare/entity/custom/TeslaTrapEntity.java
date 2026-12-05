package net.Bruhun.rangerswarfare.entity.custom;

import java.util.Comparator;
import java.util.List;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.damage.ModDamageTypes;
import net.Bruhun.rangerswarfare.effect.ModEffects;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.item.custom.GhillieSet;
import net.Bruhun.rangerswarfare.particle.TeslaZapParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TeslaTrapEntity extends AbstractTrapEntity {

    public static final double ZAP_ORIGIN_HEIGHT = 1.0D;

    /** Ticks between detecting a target and firing the zap volley (0.5 s charge warning). */
    public static final int CHARGE_TICKS = 10;

    private static final List<TrapSetting> SETTINGS = List.of(
            new TrapSetting("damage", 0.0, 6.0, 1.0),
            new TrapSetting("range", 1.0, 15.0, 0.5),
            new TrapSetting("targetCount", 1.0, 4.0, 1.0),
            new TrapSetting("attackSpeed", 5.0, 400.0, 1.0),
            new TrapSetting("maxUses", 0.0, 30.0, 1.0),
            new TrapSetting(TrapTargetMode.SETTING_KEY, 0.0, TrapTargetMode.values().length - 1, 1.0));

    private int cooldownTicksRemaining;
    private int chargeTicksRemaining;

    public TeslaTrapEntity(EntityType<? extends TeslaTrapEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    public List<TrapSetting> getSettings() {
        return SETTINGS;
    }

    @Override
    protected double getDefaultSetting(int index) {
        return switch (index) {
            case 0 -> Config.TESLA_TRAP_DAMAGE.get();
            case 1 -> Config.TESLA_TRAP_RANGE.get();
            case 2 -> Config.TESLA_TRAP_TARGET_COUNT.get();
            case 3 -> Config.TESLA_TRAP_ATTACK_INTERVAL_TICKS.get();
            case 4 -> Config.TESLA_TRAP_MAX_USES.get();
            default -> Config.TRAP_TARGET_MODE.get();
        };
    }

    @Override
    protected int getDefaultMaxUses() {
        int uses = Config.TESLA_TRAP_MAX_USES.get();
        return uses <= 0 ? -1 : uses;
    }

    @Override
    protected int getMaxUsesIndex() {
        return 4;
    }

    @Override
    public ItemStack getTrapItem() {
        return new ItemStack(ModItems.TESLA_TRAP.get());
    }


    public double getDamage() {
        return getSettingValue(0);
    }

    public double getRange() {
        return getSettingValue(1);
    }

    public int getTargetCount() {
        return (int) getSettingValue(2);
    }

    public int getAttackIntervalTicks() {
        return (int) getSettingValue(3);
    }

    public TrapTargetMode getTargetMode() {
        return TrapTargetMode.fromValue(getSettingValue(5));
    }

    public Vec3 getZapOrigin() {
        return this.position().add(0.0D, ZAP_ORIGIN_HEIGHT, 0.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.cooldownTicksRemaining > 0) {
            this.cooldownTicksRemaining--;
            return;
        }
        if (this.chargeTicksRemaining > 0) {
            this.chargeTicksRemaining--;
            if (this.chargeTicksRemaining <= 0) {
                this.fireZapVolley();
            }
            return;
        }
        if (!findTargetsInRange(getRange(), false).isEmpty()) {
            this.chargeTicksRemaining = CHARGE_TICKS;
            this.level().playSound(null, this.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE,
                    this.getSoundSource(), 1.0F, 1.0F);
        }
    }

    private void fireZapVolley() {
        // Re-scan with ghillie stealth ignored: a volley triggered by someone else can
        // still hit a stealthy (2-piece) wearer standing in range; full-set wearers are
        // skipped in zap() and are immune to the damage via the trap damage tag.
        List<LivingEntity> targets = findTargetsInRange(getRange(), true);
        if (targets.isEmpty()) {
            return; // target escaped during the charge — fizzle, re-check next tick
        }
        targets.sort(Comparator.comparingDouble(this::distanceToSqr));
        List<LivingEntity> zapped = targets.subList(0, Math.min(targets.size(), getTargetCount()));
        zapped.forEach(this::zap);
        this.level().playSound(null, this.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(),
                this.getSoundSource(), 1.0F, 1.0F);
        this.consumeUse();
        this.cooldownTicksRemaining = Math.max(getAttackIntervalTicks(), 1);
    }

    private void zap(LivingEntity target) {
        if (GhillieSet.isTrapImmune(target)) {
            return;
        }
        target.hurt(this.level().damageSources().source(ModDamageTypes.TRAP, this), (float) getDamage());
        target.addEffect(new MobEffectInstance(ModEffects.SHOCKED_EFFECT,
                Config.TESLA_TRAP_STUN_TICKS.get()));
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 origin = getZapOrigin();
            Vec3 targetPos = target.getBoundingBox().getCenter();
            serverLevel.sendParticles(new TeslaZapParticleOption(targetPos),
                    origin.x, origin.y, origin.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private List<LivingEntity> findTargetsInRange(double radius, boolean ignoreGhillieStealth) {
        double radiusSquared = radius * radius;
        TrapTargetMode targetMode = getTargetMode();
        return this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius),
                entity -> entity.isAlive()
                        && (ignoreGhillieStealth || !GhillieSet.isTrapStealthy(entity))
                        && targetMode.canTarget(entity, this.getOwnerUUID())
                        && entity.distanceToSqr(this) <= radiusSquared
                        && entity.hasLineOfSight(this));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.cooldownTicksRemaining = compound.getInt("CooldownTicks");
        this.chargeTicksRemaining = compound.getInt("ChargeTicks");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("CooldownTicks", this.cooldownTicksRemaining);
        compound.putInt("ChargeTicks", this.chargeTicksRemaining);
    }
}
