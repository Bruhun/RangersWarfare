package net.Bruhun.rangerswarfare.damage;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

public final class ModDamageTypes {

    private ModDamageTypes() {
    }

    /** Damage type dealt by traps; defined by data/rangerswarfare/damage_type/trap.json. */
    public static final ResourceKey<DamageType> TRAP =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "trap"));
}
