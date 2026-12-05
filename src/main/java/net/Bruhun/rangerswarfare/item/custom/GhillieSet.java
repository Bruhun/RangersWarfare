package net.Bruhun.rangerswarfare.item.custom;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.tags.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Set logic for the ghillie armor. Everything checks worn piece counts against
 * {@code #rangerswarfare:ghillie_pieces}, so future set pieces count automatically.
 *
 * <p>Safe on both sides: armor contents are synced to clients.</p>
 */
public final class GhillieSet {

    /** Id of the full-set movement speed modifier (see {@code ModEvents#onPlayerTick}). */
    public static final ResourceLocation SPEED_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "ghillie_speed");

    /**
     * Full-set speed bonus, e.g. 15 in the config becomes +15% of base speed. Built on demand
     * (not a static final) because SERVER config values can't be read before a world loads.
     */
    public static AttributeModifier speedModifier() {
        return new AttributeModifier(SPEED_MODIFIER_ID,
                Config.GHILLIE_SPEED_BOOST.get() / 100.0,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private GhillieSet() {
    }

    public static int countWornPieces(LivingEntity entity) {
        int count = 0;
        for (ItemStack stack : entity.getArmorSlots()) {
            if (stack.is(ModTags.ItemTags.GHILLIE_PIECES)) {
                count++;
            }
        }
        return count;
    }

    /** Detection stealth tier: traps (except the catapult) don't detect the wearer. */
    public static boolean isTrapStealthy(LivingEntity entity) {
        return countWornPieces(entity) >= Config.GHILLIE_STEALTH_PIECES.get();
    }

    /** Full set tier: trap damage immunity, hidden nametag, silenced noise, translucency. */
    public static boolean isFullSet(LivingEntity entity) {
        return countWornPieces(entity) >= Config.GHILLIE_FULL_SET_PIECES.get();
    }

    /** Full set + {@code ghillieTrapImmunity} config (off by default): trap damage is ignored. */
    public static boolean isTrapImmune(LivingEntity entity) {
        return Config.GHILLIE_TRAP_IMMUNITY.get() && isFullSet(entity);
    }


    /**
     * Whether a sound played at the given entity should be silenced by the ghillie set.
     * Silences footstep/fall/swim/splash sounds (matched by registry path suffix, which
     * also covers modded block step sounds) plus anything in
     * {@code #rangerswarfare:silent_for_ghillie}.
     */
    public static boolean shouldSilenceSound(Entity entity, @Nullable Holder<SoundEvent> sound) {
        if (!Config.GHILLIE_SILENCE_SOUNDS.get() || sound == null) {
            return false;
        }
        if (!(entity instanceof Player player) || !isFullSet(player)) {
            return false;
        }
        if (sound.is(ModTags.SoundEventTags.SILENT_FOR_GHILLIE)) {
            return true;
        }
        String path = sound.unwrapKey().map(key -> key.location().getPath()).orElse("");
        return path.endsWith(".step")
                || path.endsWith("fall")
                || path.endsWith("swim")
                || path.endsWith("splash");
    }

}
