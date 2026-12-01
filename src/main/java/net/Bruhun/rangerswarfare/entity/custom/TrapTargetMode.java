package net.Bruhun.rangerswarfare.entity.custom;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;
import java.util.UUID;

/**
 * Controls which mobs and players a trap is allowed to attack.
 *
 * <p>Hostile mobs implement {@link Enemy}. Passive/non-hostile mobs are other
 * {@link Mob} instances, including animals and neutral mobs. Players are handled
 * separately so the trap owner (and eventually FTB teammates) can be excluded.</p>
 */
public enum TrapTargetMode {
    /** Attack every mob and player, including the trap owner. */
    EVERYTHING,
    /** Attack every mob and player except the owner and, in future, their teammates. */
    ALL_EXCEPT_FRIENDLIES,
    /** Attack only non-hostile mobs; never attack hostile mobs or players. */
    PASSIVE_MOBS_ONLY;

    public static final String SETTING_KEY = "targetMode";

    private static final TrapTargetMode[] VALUES = values();

    public boolean canTarget(LivingEntity target, UUID ownerUUID) {
        // Ignore non-mob LivingEntities such as armor stands in every mode.
        if (!(target instanceof Mob) && !(target instanceof Player)) {
            return false;
        }
        return switch (this) {
            case EVERYTHING -> true;
            case ALL_EXCEPT_FRIENDLIES -> !isFriendly(target, ownerUUID);
            case PASSIVE_MOBS_ONLY -> target instanceof Mob && !(target instanceof Enemy);
        };
    }

    private static boolean isFriendly(LivingEntity target, UUID ownerUUID) {
        // Future FTB Teams integration: also return true for the owner's teammates.
        return ownerUUID != null && target.getUUID().equals(ownerUUID);
    }

    public Component getDisplayName() {
        return Component.translatable("target_mode.rangerswarfare." + name().toLowerCase(Locale.ROOT));
    }

    public static TrapTargetMode fromValue(double value) {
        int index = (int) Math.round(value);
        return index >= 0 && index < VALUES.length ? VALUES[index] : ALL_EXCEPT_FRIENDLIES;
    }
}
