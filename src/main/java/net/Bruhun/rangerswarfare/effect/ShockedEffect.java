package net.Bruhun.rangerswarfare.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Tesla trap stun. It never sets the saved NoAI flag. The effect and its attribute modifiers
 * are saved together, so after a chunk unload or restart the stun runs out as normal:
 * <ul>
 *   <li>Movement speed and jump strength drop to zero via attribute modifiers (registered in
 *       {@link ModEffects}); vanilla removes them automatically when the effect ends.</li>
 *   <li>Mobs get their MOVE/LOOK/JUMP goal flags disabled every tick, which stops walking and
 *       attack goals. {@code Mob#updateControlFlags} re-enables those flags every 5 ticks on its
 *       own, so once the effect is gone the mob recovers without any cleanup.</li>
 *   <li>Stunned attackers cannot deal direct (melee) damage; see {@code ModEvents}.</li>
 * </ul>
 */
public class ShockedEffect extends MobEffect {

    public ShockedEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        // Kill horizontal momentum and any upward motion, but let gravity pull the target down.
        double vertical = Math.min(livingEntity.getDeltaMovement().y, 0.0);
        livingEntity.setDeltaMovement(0.0, vertical, 0.0);

        if (livingEntity instanceof Mob mob && !mob.level().isClientSide()) {
            mob.getNavigation().stop();
            mob.goalSelector.disableControlFlag(Goal.Flag.MOVE);
            mob.goalSelector.disableControlFlag(Goal.Flag.LOOK);
            mob.goalSelector.disableControlFlag(Goal.Flag.JUMP);
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // Apply the stun every tick, not every ~25 ticks like vanilla effects.
        return true;
    }
}
