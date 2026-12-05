package net.Bruhun.rangerswarfare;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Gameplay settings, registered as a SERVER config. The main file is
 * {@code config/rangerswarfare-server.toml}; an optional copy in
 * {@code <world>/serverconfig/} overrides it for that world. The server sends its values to
 * every player who joins, so clients use the server's values (draw times, ghillie
 * thresholds, nametag hiding, translucency). Values are only readable while a world is loaded.
 */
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
                    .comment("Gale Force dash speed in blocks per tick when firing on the ground (8-way; forward if standing still). default = 1.2")
                    .defineInRange("galeForceDashSpeed", 1.2D, 0.1D, 5.0D);

    public static final ModConfigSpec.DoubleValue TESTAMENT_EXPLOSION_RADIUS =
            BUILDER
                    .comment("Arrow testament's explosion radius, default = 3.0")
                    .defineInRange("testamentExplosionRadius", 3.0D, 0.2D, 10.0D);

    public static final ModConfigSpec.DoubleValue TESTAMENT_EXPLOSION_DAMAGE =
            BUILDER
                    .comment("Testament arrow explosion damage dealt to entities. default = 3.0")
                                    .defineInRange("testamentExplosionDamage", 3.0D, 0.0D, 100.0D);

    public static final ModConfigSpec.IntValue TRAP_TARGET_MODE =
            BUILDER
                    .comment("Default trap target mode: 0 = everything, 1 = all except friendly players (owner; teammates with future FTB Teams integration), 2 = passive mobs only. default = 1")
                    .defineInRange("trapTargetMode", 1, 0, 2);

    public static final ModConfigSpec.DoubleValue FLAME_TRAP_BURN_DAMAGE =
            BUILDER
                    .comment("Flame trap damage to entities. default = 4.0")
                    .defineInRange("flameTrapDamage", 4.0D, 0.0D, 10.0D);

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
                    .comment("Flame trap activations before it falls apart (50% chance to drop an iron ingot). 0 = never breaks. default = 10")
                    .defineInRange("flameTrapMaxUses", 10, 0, 30);

    public static final ModConfigSpec.IntValue CATAPULT_MAX_USES =
            BUILDER
                    .comment("Catapult throws before it falls apart (50% chance to drop an iron ingot). 0 = never breaks. default = 10")
                    .defineInRange("catapultMaxUses", 10, 0, 30);

    public static final ModConfigSpec.DoubleValue BEAR_TRAP_DAMAGE =
            BUILDER
                    .comment("Bear trap damage to entities. default = 4.0")
                    .defineInRange("bearTrapDamage", 4.0D, 0.0D, 10.0D);

    public static final ModConfigSpec.DoubleValue BEAR_TRAP_DURATION =
            BUILDER
                    .comment("Bear trap hold duration in seconds after snapping shut. default = 8.0")
                    .defineInRange("bearTrapDuration", 8.0D, 0.0D, 10.0D);

    public static final ModConfigSpec.IntValue BEAR_TRAP_MAX_USES =
            BUILDER
                    .comment("Bear trap snaps before it falls apart (50% chance to drop an iron ingot). 0 = never breaks. default = 10")
                    .defineInRange("bearTrapMaxUses", 10, 0, 30);

    public static final ModConfigSpec.DoubleValue TESLA_TRAP_DAMAGE =
            BUILDER
                    .comment("Tesla trap damage dealt per zap. default = 4.0")
                    .defineInRange("teslaTrapDamage", 4.0D, 0.0D, 6.0D);

    public static final ModConfigSpec.DoubleValue TESLA_TRAP_RANGE =
            BUILDER
                    .comment("Tesla trap zap range in blocks (radius). 1.5 covers a full 3x3 area. default = 1.5")
                    .defineInRange("teslaTrapRange", 1.5D, 1.0D, 15.0D);

    public static final ModConfigSpec.IntValue TESLA_TRAP_TARGET_COUNT =
            BUILDER
                    .comment("Tesla trap max targets per zap volley. default = 2")
                    .defineInRange("teslaTrapTargetCount", 2, 1, 4);

    public static final ModConfigSpec.IntValue TESLA_TRAP_ATTACK_INTERVAL_TICKS =
            BUILDER
                    .comment("Ticks between tesla trap zap volleys (20 = 1 second). default = 50")
                    .defineInRange("teslaTrapAttackIntervalTicks", 50, 5, 400);

    public static final ModConfigSpec.IntValue TESLA_TRAP_STUN_TICKS =
            BUILDER
                    .comment("Tesla trap stun duration applied per zap in ticks. default = 20")
                    .defineInRange("teslaTrapStunTicks", 20, 1, 200);

    public static final ModConfigSpec.IntValue TESLA_TRAP_MAX_USES =
            BUILDER
                    .comment("Tesla trap zap volleys before it falls apart (50% chance to drop an iron ingot). 0 = never breaks. default = 10")
                    .defineInRange("teslaTrapMaxUses", 10, 0, 30);

    public static final ModConfigSpec.IntValue GHILLIE_STEALTH_PIECES =
            BUILDER
                    .comment("Ghillie pieces worn for trap detection stealth (traps won't detect you). The catapult ignores this. default = 2")
                    .defineInRange("ghillieStealthPieces", 2, 1, 4);

    public static final ModConfigSpec.IntValue GHILLIE_FULL_SET_PIECES =
            BUILDER
                    .comment("Ghillie pieces worn for the full set bonus: speed boost, hidden nametag, silenced footsteps/fall/swim, translucency (and trap damage immunity if enabled). default = 4")
                    .defineInRange("ghillieFullSetPieces", 4, 1, 4);

    public static final ModConfigSpec.IntValue GHILLIE_SPEED_BOOST =
            BUILDER
                    .comment("Speed boost given to player when full set pieces is achieved . default = (%)15")
                    .defineInRange("ghillieSpeedBoost", 15, 0, 100);

    public static final ModConfigSpec.BooleanValue GHILLIE_TRAP_IMMUNITY =
            BUILDER
                    .comment("Full ghillie set makes the wearer immune to trap damage (flame, tesla, bear trap). default = false")
                    .define("ghillieTrapImmunity", false);

    public static final ModConfigSpec.DoubleValue GHILLIE_TRANSLUCENCY =
            BUILDER
                    .comment("Opacity of the player model while wearing the full ghillie set (1.0 = opaque, 0.0 = invisible). default = 0.6")
                    .defineInRange("ghillieTranslucency", 0.6D, 0.0D, 1.0D);

    public static final ModConfigSpec.BooleanValue GHILLIE_HIDE_NAMETAG =
            BUILDER
                    .comment("Hide the nametag above players wearing the full ghillie set. default = true")
                    .define("ghillieHideNametag", true);

    public static final ModConfigSpec.BooleanValue GHILLIE_SILENCE_SOUNDS =
            BUILDER
                    .comment("Silence footstep, fall and swim sounds from players wearing the full ghillie set. default = true")
                    .define("ghillieSilenceSounds", true);


    static final ModConfigSpec SPEC = BUILDER.build();
}
