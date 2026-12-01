package net.Bruhun.rangerswarfare.item.custom;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.client.GaleForceClientHooks;
import net.Bruhun.rangerswarfare.entity.custom.HandCrossbowBoltEntity;
import net.Bruhun.rangerswarfare.entity.custom.TestamentArrowEntity;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.network.GaleForceDashPayload;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.Nullable;

public class GaleForceItem extends CrossbowItem {

    private static final int RELEASE_MARGIN_TICKS = 3;

    public GaleForceItem(Properties properties){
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
        // Vanilla adds a few ticks on top of the charge time so the release action can
        // land inside the margin (release only fires while useItemRemaining > 0).
        return Config.GALEFORCE_CHARGE_TICKS.get() + RELEASE_MARGIN_TICKS;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level.isClientSide() || !(entity instanceof LivingEntity user) || !isSelected) {
            return;
        }
        if (CrossbowItem.isCharged(stack) || user.getProjectile(stack).isEmpty()) {
            return;
        }
        // Auto-load only kicks in while the player is actively charging: once the draw
        // reaches the release margin, finish the charge without the player releasing.
        if (!user.isUsingItem() || user.getUseItem() != stack) {
            return;
        }
        if (user.getUseItemRemainingTicks() <= RELEASE_MARGIN_TICKS) {
            user.releaseUsingItem();
        }
    }

    @Override
    public void performShooting(Level level, LivingEntity shooter, InteractionHand hand, ItemStack weapon,
                                float velocity, float inaccuracy, @Nullable LivingEntity target) {
        boolean wasCharged = CrossbowItem.isCharged(weapon);
        super.performShooting(level, shooter, hand, weapon, velocity, inaccuracy, target);
        if (!wasCharged) {
            return;
        }
        if (level.isClientSide()) {
            GaleForceClientHooks.onGaleForceShoot(shooter);
        } else if (shooter instanceof ServerPlayer player) {
            // Still charged means an ArrowLooseEvent listener cancelled the shot: no dash.
            GaleForceDashPayload.onServerShot(player, !CrossbowItem.isCharged(weapon));
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, net.minecraft.world.level.Level level, LivingEntity user, int timeLeft) {
        int useTicks = this.getUseDuration(stack, user) - timeLeft;
        if (useTicks >= Config.GALEFORCE_CHARGE_TICKS.get() && !CrossbowItem.isCharged(stack)) {
            java.util.List<ItemStack> projectiles = draw(stack, user.getProjectile(stack), user);
            if (!projectiles.isEmpty()) {
                stack.set(net.minecraft.core.component.DataComponents.CHARGED_PROJECTILES, net.minecraft.world.item.component.ChargedProjectiles.of(projectiles));
                level.playSound(null, user.getX(), user.getY(), user.getZ(),
                        net.minecraft.sounds.SoundEvents.CROSSBOW_LOADING_END.value(), user.getSoundSource(),
                        1.0F, 1.0F / (level.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F);
            }
        }
    }
    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float speed,
                                   float divergence, float yaw, @Nullable LivingEntity target) {
        float ourSpeed = projectile instanceof FireworkRocketEntity
                ? speed
                : Config.HAND_CROSSBOW_BOLT_SPEED.get().floatValue(); // HAND_CROSSBOW_BOLT_SPEED is SHOULD be different for GaleForce, but for now we can use the same value.

        // Replicates CrossbowItem shootProjectile without calling super so the vanilla
        // crossbow shot sound can be replaced (vanilla plays its sound in that method).
        Vector3f shotVector;
        if (target != null) {
            double dx = target.getX() - shooter.getX();
            double dz = target.getZ() - shooter.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            double dy = target.getY(0.3333333333333333) - projectile.getY() + horizontal * 0.2F;
            shotVector = getProjectileShotVector(shooter, new Vec3(dx, dy, dz), yaw);
        } else {
            Vec3 up = shooter.getUpVector(1.0F);
            Quaternionf quaternionf = new Quaternionf()
                    .setAngleAxis(yaw * (float) (Math.PI / 180.0), up.x, up.y, up.z);
            shotVector = shooter.getViewVector(1.0F).toVector3f().rotate(quaternionf);
        }

        projectile.shoot(shotVector.x(), shotVector.y(), shotVector.z(), ourSpeed, divergence);

        float pitch = getShotPitch(shooter.getRandom(), index);
        // TODO: replace the wind charge throw sound with a dedicated sound for this crossbow.
        shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                SoundEvents.WIND_CHARGE_THROW, shooter.getSoundSource(), 1.0F, pitch);
    }

    private static Vector3f getProjectileShotVector(LivingEntity shooter, Vec3 distance, float angle) {
        Vector3f vector3f = distance.toVector3f().normalize();
        Vector3f vector3f1 = new Vector3f(vector3f).cross(new Vector3f(0.0F, 1.0F, 0.0F));
        if (vector3f1.lengthSquared() <= 1.0E-7) {
            Vec3 up = shooter.getUpVector(1.0F);
            vector3f1 = new Vector3f(vector3f).cross(up.toVector3f());
        }
        Vector3f vector3f2 = new Vector3f(vector3f).rotateAxis(
                (float) (Math.PI / 2), vector3f1.x, vector3f1.y, vector3f1.z);
        return new Vector3f(vector3f).rotateAxis(
                angle * (float) (Math.PI / 180.0), vector3f2.x, vector3f2.y, vector3f2.z);
    }

    private static float getShotPitch(RandomSource random, int index) {
        return index == 0 ? 1.0F : getRandomShotPitch((index & 1) == 1, random);
    }

    private static float getRandomShotPitch(boolean highPitch, RandomSource random) {
        float f = highPitch ? 0.63F : 0.43F;
        return 1.0F / (random.nextFloat() * 0.5F + 1.8F) + f;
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
