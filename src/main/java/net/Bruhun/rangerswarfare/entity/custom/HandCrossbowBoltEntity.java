package net.Bruhun.rangerswarfare.entity.custom;

import net.Bruhun.rangerswarfare.Config;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class HandCrossbowBoltEntity extends Arrow {

    private Vec3 spawnPos;

    public HandCrossbowBoltEntity(EntityType<? extends Arrow> entityType, Level level) {
        super(entityType, level);
    }

    public HandCrossbowBoltEntity(Level level, LivingEntity shooter, ItemStack projectile, @Nullable ItemStack weapon) {
        super(level, shooter, projectile, weapon);
        this.spawnPos = this.position();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.spawnPos != null) {
            double maxRange = Config.HAND_CROSSBOW_MAX_RANGE.get();
            double dx = this.getX() - this.spawnPos.x;
            double dz = this.getZ() - this.spawnPos.z;
            if (dx * dx + dz * dz > maxRange * maxRange) {
                this.discard();
            }
        }
    }
}
