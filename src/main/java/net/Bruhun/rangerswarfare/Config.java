package net.Bruhun.rangerswarfare;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    //
    // Hand Crossbow Values
    //
    public static final ModConfigSpec.IntValue HAND_CROSSBOW_DRAW_TICKS = BUILDER
            .comment("Ticks to fully draw the hand crossbow (20 = 1 second).Vanilla crossbow is 25.")
            .defineInRange("handCrossbowDrawTicks", 8, 1, 72000);

    public static final ModConfigSpec.DoubleValue HAND_CROSSBOW_BOLT_SPEED =
            BUILDER
                    .comment("Bolt velocity multiplier. Vanilla crossbow arrow speed is 3.15 (fireworks 1.6).")
            .defineInRange("handCrossbowBoltSpeed", 2.0D, 0.1D, 10.0D);

    public static final ModConfigSpec.DoubleValue HAND_CROSSBOW_BOLT_DAMAGE =
            BUILDER
                    .comment("Bolt damage. Vanilla crossbow bolts deal a random 6-11; this value is flat.")
            .defineInRange("handCrossbowBoltDamage", 4.0D, 0.5D, 100.0D);

    public static final ModConfigSpec.DoubleValue HAND_CROSSBOW_MAX_RANGE =
            BUILDER
                    .comment("Bolt maximum range, this value is flat.")
                    .defineInRange("handCrossbowBoltRange", 28.0D, 5.0D, 100.0D);

    public static final ModConfigSpec.DoubleValue HAND_CROSSBOW_DRAW_SLOWDOWN =
            BUILDER
                    .comment("Slowdown while drawing the hand crossbow, vanilla = 0.2, 1.0 = no slowdown")
                    .defineInRange("handCrossbowDrawSlowdown", 0.6D, 0.2D, 1.0D);

    public static final ModConfigSpec.IntValue GALEFORCE_CHARGE_TICKS =
            BUILDER
                    .comment("Ticks to fully charge the Gale Force crossbow (20 = 1 second). Auto-load finishes at full draw. default = 8")
                    .defineInRange("galeForceChargeTicks", 8, 1, 72000);

    public static final ModConfigSpec.DoubleValue GALE_FORCE_DASH_SPEED =
            BUILDER
                    .comment("Gale Force dash speed in blocks per tick when firing while moving (8-way). default = 1.2")
                    .defineInRange("galeForceDashSpeed", 1.2D, 0.1D, 5.0D);

    public static final ModConfigSpec.DoubleValue TESTAMENT_EXPLOSION_RADIUS =
            BUILDER
                    .comment("Arrow testament's explosion radius, default = 3.0")
                    .defineInRange("testamentExplosionRadius", 3.0D, 0.2D, 10.0D);

    public static final ModConfigSpec.DoubleValue TESTAMENT_EXPLOSION_DAMAGE =
            BUILDER
                    .comment("Testament arrow explosion damage dealt to entities. default = 3.0")
                                    .defineInRange("testamentExplosionDamage", 3.0D, 0.0D, 100.0D);

    public static final ModConfigSpec.DoubleValue FLAME_TRAP_BURN_DAMAGE =
            BUILDER
                    .comment("Flame trap damage to entities. default = 4.0")
                    .defineInRange("flameTrapDamage", 4.0D, 0.0D, 50.0D);

    public static final ModConfigSpec.DoubleValue FLAME_TRAP_BURN_DURATION =
            BUILDER
                    .comment("Flame traps' duration while active. default = 8.0 seconds")
                    .defineInRange("flameTrapDuration", 8.0D, 0.0D, 30.0D);

    public static final ModConfigSpec.DoubleValue FLAME_TRAP_BURN_DISTANCE =
            BUILDER
                    .comment("Flame traps damage distance while active. default = 3.0")
                    .defineInRange("flameTrapBurnDistance", 3.0D, 1.0D, 15.0D);

    public static final ModConfigSpec.DoubleValue CATAPULT_FORCE =
            BUILDER
                    .comment("Catapult launch force (velocity in blocks per tick). default = 2.0")
                    .defineInRange("catapultForce", 2.0D, 0.5D, 5.0D);

    public static final ModConfigSpec.DoubleValue CATAPULT_LAUNCH_ANGLE =
            BUILDER
                    .comment("Catapult launch angle (pitch) in degrees. default = 45")
                    .defineInRange("catapultLaunchAngle", 45.0D, 5.0D, 90.0D);

    public static final ModConfigSpec.DoubleValue CATAPULT_CHARGE_SECONDS =
            BUILDER
                    .comment("Catapult charge time in seconds before throwing. default = 2.0")
                    .defineInRange("catapultChargeSeconds", 2.0D, 0.0D, 10.0D);

    public static final ModConfigSpec.IntValue FLAME_TRAP_MAX_USES =
            BUILDER
                    .comment("Flame trap activations before it breaks and turns into a broken block. 0 = never breaks. default = 10")
                    .defineInRange("flameTrapMaxUses", 10, 0, 1000);

    public static final ModConfigSpec.IntValue CATAPULT_MAX_USES =
            BUILDER
                    .comment("Catapult throws before it breaks and turns into a broken block. 0 = never breaks. default = 10")
                    .defineInRange("catapultMaxUses", 10, 0, 1000);

    public static final ModConfigSpec.DoubleValue BEAR_TRAP_DAMAGE =
            BUILDER
                    .comment("Bear trap damage to entities. default = 4.0")
                    .defineInRange("bearTrapDamage", 4.0D, 0.0D, 50.0D);

    public static final ModConfigSpec.DoubleValue BEAR_TRAP_DURATION =
            BUILDER
                    .comment("Bear trap hold duration in seconds after snapping shut. default = 8.0")
                    .defineInRange("bearTrapDuration", 8.0D, 0.0D, 30.0D);

    public static final ModConfigSpec.IntValue BEAR_TRAP_MAX_USES =
            BUILDER
                    .comment("Bear trap snaps before it breaks and turns into a broken block. 0 = never breaks. default = 10")
                    .defineInRange("bearTrapMaxUses", 10, 0, 1000);

    static final ModConfigSpec SPEC = BUILDER.build();
}
