package net.Bruhun.rangerswarfare.item.custom;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.entity.custom.HandCrossbowBoltEntity;
import net.Bruhun.rangerswarfare.entity.custom.TestamentArrowEntity;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class HandCrossbowItem extends CrossbowItem {
    public HandCrossbowItem(Properties properties) {
        super(properties);
    }

    /** Keeps Quick Charge out of the enchanting table. */
    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return !QuickChargeBlocker.isQuickCharge(enchantment) && super.isPrimaryItemFor(stack, enchantment);
    }

    /** Refuses any book with Quick Charge on it, even if it has other enchantments too. */
    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return !QuickChargeBlocker.hasQuickCharge(book) && super.isBookEnchantable(stack, book);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return Config.HAND_CROSSBOW_DRAW_TICKS.get() + 3;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
        int useTicks = this.getUseDuration(stack, user) - timeLeft;
        if (useTicks >= Config.HAND_CROSSBOW_DRAW_TICKS.get() && !CrossbowItem.isCharged(stack)) {
            List<ItemStack> projectiles = draw(stack, user.getProjectile(stack), user);
            if (!projectiles.isEmpty()) {
                stack.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(projectiles));
                level.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.CROSSBOW_LOADING_END.value(), user.getSoundSource(),
                        1.0F, 1.0F / (level.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F);
            }
        }
    }

    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float speed,
                                   float divergence, float yaw, @Nullable LivingEntity target) {
        float ourSpeed = projectile instanceof FireworkRocketEntity
                ? speed
                : Config.HAND_CROSSBOW_BOLT_SPEED.get().floatValue();
        super.shootProjectile(shooter, projectile, index, ourSpeed, divergence, yaw, target);
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon,
                                          ItemStack projectile, boolean isCrit) {
        if (projectile.is(Items.FIREWORK_ROCKET)) {
            return super.createProjectile(level, shooter, weapon, projectile, isCrit);
        }
        if (projectile.is(ModItems.TESTAMENT)) {
            return new TestamentArrowEntity(level, shooter, projectile.copyWithCount(1), weapon);
        }
        HandCrossbowBoltEntity bolt = new HandCrossbowBoltEntity(level, shooter, projectile, weapon);
        bolt.setSoundEvent(SoundEvents.CROSSBOW_HIT);
        bolt.setBaseDamage(Config.HAND_CROSSBOW_BOLT_DAMAGE.get());
        return bolt;
    }
}
