package net.Bruhun.rangerswarfare.entity.custom;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.entity.ModEntities;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

import javax.annotation.Nullable;

public class TestamentArrowEntity extends Arrow {

    public TestamentArrowEntity(EntityType<? extends Arrow> entityType, Level level) {
        super(entityType, level);
    }

    public TestamentArrowEntity(Level level, LivingEntity shooter, ItemStack projectile, @Nullable ItemStack weapon) {
        super(ModEntities.TESTAMENT_ARROW.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ());
        this.setPickupItemStack(projectile.copyWithCount(1));
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        this.explode();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.explode();
    }

    private void explode() {
        if (!this.level().isClientSide()) {
            this.level().explode(this, Explosion.getDefaultDamageSource(this.level(), this),  // credits player for kills
                    DAMAGE_CALCULATOR, this.getX(), this.getY(), this.getZ(),
                    Config.TESTAMENT_EXPLOSION_RADIUS.get().floatValue(),
                    false, Level.ExplosionInteraction.NONE);
        }
        this.discard();
    }
        // Adding calculator separately to make damage configurable.
    private static final ExplosionDamageCalculator DAMAGE_CALCULATOR = new
            ExplosionDamageCalculator() {
                @Override
                public float getEntityDamageAmount(Explosion explosion, Entity entity) {


                    return Config.TESTAMENT_EXPLOSION_DAMAGE.get().floatValue();

                }
    };

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.TESTAMENT.get());
    }
}
