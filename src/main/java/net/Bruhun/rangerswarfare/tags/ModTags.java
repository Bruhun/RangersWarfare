package net.Bruhun.rangerswarfare.tags;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;

public final class ModTags {

    private ModTags() {
    }

    public static final class ItemTags {
        /** Every piece of the ghillie armor set; worn pieces are counted for the set bonuses. */
        public static final TagKey<Item> GHILLIE_PIECES = item("ghillie_pieces");

        private ItemTags() {
        }
    }

    public static final class DamageTypeTags {
        /** Damage types that count as trap damage (ghillie full set grants immunity). */
        public static final TagKey<DamageType> TRAP_DAMAGE =
                TagKey.create(Registries.DAMAGE_TYPE, rl("trap_damage"));

        private DamageTypeTags() {
        }
    }

    public static final class SoundEventTags {
        /**
         * Extra sounds silenced for full-set ghillie wearers. Footstep/fall/swim/splash
         * sounds are already matched by their registry path suffix in code; this tag is
         * the datapack extension point for anything else.
         */
        public static final TagKey<SoundEvent> SILENT_FOR_GHILLIE =
                TagKey.create(Registries.SOUND_EVENT, rl("silent_for_ghillie"));

        private SoundEventTags() {
        }
    }

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registries.ITEM, rl(name));
    }

    private static ResourceLocation rl(String name) {
        return ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, name);
    }
}
