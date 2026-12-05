package net.Bruhun.rangerswarfare.gametest;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.block.ModBlocks;
import net.Bruhun.rangerswarfare.damage.ModDamageTypes;
import net.Bruhun.rangerswarfare.effect.ModEffects;
import net.Bruhun.rangerswarfare.entity.ModAttachments;
import net.Bruhun.rangerswarfare.entity.ModEntities;
import net.Bruhun.rangerswarfare.entity.custom.AbstractTrapEntity;
import net.Bruhun.rangerswarfare.entity.custom.BearTrapEntity;
import net.Bruhun.rangerswarfare.entity.custom.CatapultEntity;
import net.Bruhun.rangerswarfare.entity.custom.FlameTrapEntity;
import net.Bruhun.rangerswarfare.entity.custom.TeslaTrapEntity;
import net.Bruhun.rangerswarfare.entity.custom.TrapSetting;
import net.Bruhun.rangerswarfare.entity.custom.TrapTargetMode;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.item.custom.GhillieSet;
import net.Bruhun.rangerswarfare.menu.TrapConfigMenu;
import net.Bruhun.rangerswarfare.worldgen.ModBiomeModifiers;
import net.Bruhun.rangerswarfare.worldgen.ModConfiguredFeatures;
import net.Bruhun.rangerswarfare.worldgen.ModPlacedFeatures;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.Bruhun.rangerswarfare.network.GaleForceDashPayload;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.Bruhun.rangerswarfare.Config;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.phys.Vec3;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@GameTestHolder(RangersWarfare.MODID)
@PrefixGameTestTemplate(false)
public final class ModGameTests {
    private static final BlockPos CATAPULT_POS = new BlockPos(1, 1, 1);
    private static final BlockPos ADJACENT_POS = new BlockPos(2, 1, 1);

    private ModGameTests() {
    }

    // ------------------------------------------------------------------
    // Catapult
    // ------------------------------------------------------------------

    @GameTest(template = "catapult_pad")
    public static void catapultDefaults(GameTestHelper helper) {
        CatapultEntity catapult = helper.spawn(ModEntities.CATAPULT.get(), CATAPULT_POS);

        helper.assertTrue(catapult.getForce() >= 0.5 && catapult.getForce() <= 5.0,
                "Catapult force should use a valid configured default");
        helper.assertTrue(catapult.getLaunchAngle() >= 5.0 && catapult.getLaunchAngle() <= 90.0,
                "Catapult launch angle should use a valid configured default");
        helper.assertTrue(catapult.getCharge() == 0, "A new catapult should not be charged");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void catapultExhaustsAndFallsApart(GameTestHelper helper) {
        CatapultEntity catapult = spawnSingleUseCatapult(helper);

        catapult.consumeUse();

        assertTrapExhausted(helper, ModEntities.CATAPULT.get());
        helper.assertTrue(catapult.isRemoved(), "An exhausted catapult should be discarded");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void catapultChargesThrowsAndExhausts(GameTestHelper helper) {
        spawnSingleUseCatapult(helper);
        Pig pig = helper.spawn(EntityType.PIG, CATAPULT_POS);
        pig.setNoAi(true);
        double pigX = pig.getX();
        double pigY = pig.getY();
        double pigZ = pig.getZ();

        helper.startSequence()
                .thenWaitUntil(() -> {
                    // Keep the target on the pad so entity collision cannot interrupt the charge.
                    pig.setPos(pigX, pigY, pigZ);
                    assertTrapExhausted(helper, ModEntities.CATAPULT.get());
                })
                .thenSucceed();
    }

    // ------------------------------------------------------------------
    // Flame trap
    // ------------------------------------------------------------------

    @GameTest(template = "catapult_pad")
    public static void flameTrapDefaults(GameTestHelper helper) {
        FlameTrapEntity trap = helper.spawn(ModEntities.FLAME_TRAP.get(), CATAPULT_POS);

        helper.assertTrue(trap.getDamage() >= 0.0 && trap.getDamage() <= 10.0,
                "Flame trap damage should use a valid configured default");
        helper.assertTrue(trap.getDuration() >= 0.0 && trap.getDuration() <= 30.0,
                "Flame trap duration should use a valid configured default");
        helper.assertTrue(trap.getDistance() >= 1.0 && trap.getDistance() <= 15.0,
                "Flame trap distance should use a valid configured default");
        helper.assertTrue(trap.getTargetMode() == TrapTargetMode.ALL_EXCEPT_FRIENDLIES,
                "Flame trap default target mode should be ALL_EXCEPT_FRIENDLIES");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void flameTrapTriggersAndBurnsTarget(GameTestHelper helper) {
        FlameTrapEntity trap = helper.spawn(ModEntities.FLAME_TRAP.get(), CATAPULT_POS);
        trap.setSettingValue(2, 3.0);
        Pig pig = spawnPigOnPad(helper);

        helper.startSequence()
                .thenWaitUntil(() -> {
                    helper.assertTrue(pig.getHealth() < pig.getMaxHealth(),
                            "Pig should have taken flame trap damage");
                    helper.assertTrue(pig.getRemainingFireTicks() > 0,
                            "Pig should be burning after the flame trap triggered");
                })
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void flameTrapExhaustsAndFallsApart(GameTestHelper helper) {
        FlameTrapEntity trap = helper.spawn(ModEntities.FLAME_TRAP.get(), CATAPULT_POS);
        trap.setSettingValue(2, 3.0);
        trap.setSettingValue(3, 1.0);
        spawnPigOnPad(helper);

        helper.startSequence()
                .thenWaitUntil(() -> assertTrapExhausted(helper, ModEntities.FLAME_TRAP.get()))
                .thenSucceed();
    }

    // ------------------------------------------------------------------
    // Bear trap
    // ------------------------------------------------------------------

    @GameTest(template = "catapult_pad")
    public static void bearTrapDefaults(GameTestHelper helper) {
        BearTrapEntity trap = helper.spawn(ModEntities.BEAR_TRAP.get(), CATAPULT_POS);

        helper.assertTrue(trap.getDamage() >= 0.0 && trap.getDamage() <= 10.0,
                "Bear trap damage should use a valid configured default");
        helper.assertTrue(trap.getDuration() >= 0.0 && trap.getDuration() <= 10.0,
                "Bear trap duration should use a valid configured default");
        helper.assertTrue(trap.getDistance() == 1.0,
                "Bear trap detection radius should be fixed at 1.0");
        helper.assertTrue(trap.getTriggerTicks() == 0, "A new bear trap should not be triggered");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void bearTrapTriggersDamagesAndHolds(GameTestHelper helper) {
        BearTrapEntity trap = spawnBearTrap(helper, 5.0, 8.0);
        Pig pig = spawnPigOnPad(helper);

        helper.startSequence()
                .thenWaitUntil(() -> {
                    assertHealthEquals(helper, pig, 5.0F);
                    helper.assertTrue(trap.getTriggerTicks() >= BearTrapEntity.TRIGGER_TICKS,
                            "Bear trap should be snapped shut while holding its target");
                })
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void bearTrapExhaustsAndFallsApartAndReleases(GameTestHelper helper) {
        BearTrapEntity trap = spawnBearTrap(helper, 5.0, 0.5);
        trap.setSettingValue(2, 1.0);
        Pig pig = spawnPigOnPad(helper);

        helper.startSequence()
                .thenWaitUntil(() -> assertHealthEquals(helper, pig, 5.0F))
                .thenWaitUntil(() -> {
                    assertTrapExhausted(helper, ModEntities.BEAR_TRAP.get());
                    helper.assertTrue(!pig.hasData(ModAttachments.TRAPPED_BY),
                            "Exhausting the trap should clear the hold marker from the pig");
                })
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void bearTrapDoesNotStealFromAdjacentTrap(GameTestHelper helper) {
        Pig pig = spawnPigOnPad(helper);
        BearTrapEntity trapA = spawnBearTrapAt(helper, CATAPULT_POS, 5.0);
        BearTrapEntity trapB = spawnBearTrapAt(helper, ADJACENT_POS, 5.0);

        helper.startSequence()
                .thenWaitUntil(() -> assertHealthEquals(helper, pig, 5.0F))
                .thenExecuteAfter(20, () -> {
                    assertHealthEquals(helper, pig, 5.0F);
                    int active = (trapA.getTriggerTicks() > 0 ? 1 : 0) + (trapB.getTriggerTicks() > 0 ? 1 : 0);
                    helper.assertTrue(active == 1,
                            "Exactly one bear trap should hold the pig, the other must not steal it");
                })
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void bearTrapRemovalMidHoldReleasesTarget(GameTestHelper helper) {
        BearTrapEntity trap = spawnBearTrap(helper, 5.0, 8.0);
        Pig pig = spawnPigOnPad(helper);

        helper.startSequence()
                .thenWaitUntil(() -> assertHealthEquals(helper, pig, 5.0F))
                .thenExecute(() -> {
                    helper.assertTrue(pig.hasData(ModAttachments.TRAPPED_BY),
                            "Held pig should carry the trap marker while held");
                    trap.discard();
                    helper.assertTrue(!pig.hasData(ModAttachments.TRAPPED_BY),
                            "Removing the trap mid-hold should clear the hold marker");
                })
                .thenExecuteAfter(2, () -> spawnBearTrap(helper, 5.0, 1.0))
                .thenWaitUntil(() -> helper.assertTrue(pig.getHealth() <= 0.0F,
                        "A freed pig should be trapped again by a fresh trap"))
                .thenSucceed();
    }

    // ------------------------------------------------------------------
    // Tesla trap
    // ------------------------------------------------------------------

    @GameTest(template = "catapult_pad")
    public static void teslaTrapDefaults(GameTestHelper helper) {
        TeslaTrapEntity trap = helper.spawn(ModEntities.TESLA_TRAP.get(), CATAPULT_POS);

        helper.assertTrue(trap.getDamage() >= 0.0 && trap.getDamage() <= 6.0,
                "Tesla trap damage should use a valid configured default");
        helper.assertTrue(trap.getRange() >= 0.5 && trap.getRange() <= 15.0,
                "Tesla trap range should use a valid configured default");
        helper.assertTrue(trap.getTargetCount() >= 1 && trap.getTargetCount() <= 4,
                "Tesla trap target count should use a valid configured default");
        helper.assertTrue(trap.getAttackIntervalTicks() >= 5 && trap.getAttackIntervalTicks() <= 400,
                "Tesla trap attack interval should use a valid configured default");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void teslaTrapChargesAndZaps(GameTestHelper helper) {
        TeslaTrapEntity trap = helper.spawn(ModEntities.TESLA_TRAP.get(), CATAPULT_POS);
        trap.setSettingValue(0, 5.0);
        trap.setSettingValue(1, 2.0);
        trap.setSettingValue(3, 5.0);
        Pig pig = spawnPigOnPad(helper);

        helper.startSequence()
                .thenWaitUntil(() -> {
                    assertHealthEquals(helper, pig, 5.0F);
                    helper.assertTrue(pig.hasEffect(ModEffects.SHOCKED_EFFECT),
                            "Zapped pig should carry the shocked effect");
                    helper.assertTrue(pig.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0.0,
                            "Zapped pig should be stunned (zero movement speed)");
                })
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void teslaTrapStunWearsOff(GameTestHelper helper) {
        TeslaTrapEntity trap = helper.spawn(ModEntities.TESLA_TRAP.get(), CATAPULT_POS);
        trap.setSettingValue(0, 5.0);
        trap.setSettingValue(1, 2.0);
        trap.setSettingValue(3, 400.0);
        // Spawn WITHOUT NoAI: the stun must never touch the NoAI flag.
        Pig pig = helper.spawn(EntityType.PIG, CATAPULT_POS);
        double pigX = pig.getX();
        double pigY = pig.getY();
        double pigZ = pig.getZ();

        helper.startSequence()
                .thenWaitUntil(() -> {
                    // Keep the target in range until the zap lands and freezes it.
                    pig.setPos(pigX, pigY, pigZ);
                    assertHealthEquals(helper, pig, 5.0F);
                    helper.assertTrue(pig.hasEffect(ModEffects.SHOCKED_EFFECT),
                            "Zapped pig should carry the shocked effect");
                    helper.assertTrue(!pig.isNoAi(), "The stun must not use the persistent NoAI flag");
                })
                .thenWaitUntil(() -> {
                    helper.assertTrue(!pig.hasEffect(ModEffects.SHOCKED_EFFECT),
                            "Stun should wear off");
                    helper.assertTrue(pig.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.0,
                            "Movement speed should be restored once the effect expires");
                })
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void teslaTrapExhaustsAndFallsApart(GameTestHelper helper) {
        TeslaTrapEntity trap = helper.spawn(ModEntities.TESLA_TRAP.get(), CATAPULT_POS);
        trap.setSettingValue(0, 5.0);
        trap.setSettingValue(1, 2.0);
        trap.setSettingValue(3, 5.0);
        trap.setSettingValue(4, 1.0);
        spawnPigOnPad(helper);

        helper.startSequence()
                .thenWaitUntil(() -> assertTrapExhausted(helper, ModEntities.TESLA_TRAP.get()))
                .thenSucceed();
    }

    // ------------------------------------------------------------------
    // Trap target modes
    // ------------------------------------------------------------------

    @GameTest(template = "catapult_pad")
    public static void trapTargetModeEverythingTargetsAll(GameTestHelper helper) {
        Pig pig = spawnPigOnPad(helper);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, ADJACENT_POS);
        zombie.setNoAi(true);

        helper.assertTrue(TrapTargetMode.EVERYTHING.canTarget(pig, null),
                "EVERYTHING should target passive mobs");
        helper.assertTrue(TrapTargetMode.EVERYTHING.canTarget(zombie, null),
                "EVERYTHING should target hostile mobs");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void trapTargetModeAllExceptFriendlies(GameTestHelper helper) {
        Pig pig = spawnPigOnPad(helper);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, ADJACENT_POS);
        zombie.setNoAi(true);
        UUID owner = pig.getUUID();

        helper.assertTrue(TrapTargetMode.ALL_EXCEPT_FRIENDLIES.canTarget(zombie, owner),
                "ALL_EXCEPT_FRIENDLIES should target mobs that are not the owner");
        helper.assertTrue(!TrapTargetMode.ALL_EXCEPT_FRIENDLIES.canTarget(pig, owner),
                "ALL_EXCEPT_FRIENDLIES should not target the trap owner");
        helper.assertTrue(TrapTargetMode.ALL_EXCEPT_FRIENDLIES.canTarget(pig, null),
                "ALL_EXCEPT_FRIENDLIES should target everyone when the trap has no owner");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void trapTargetModePassiveMobsOnly(GameTestHelper helper) {
        Pig pig = spawnPigOnPad(helper);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, ADJACENT_POS);
        zombie.setNoAi(true);

        helper.assertTrue(TrapTargetMode.PASSIVE_MOBS_ONLY.canTarget(pig, null),
                "PASSIVE_MOBS_ONLY should target passive mobs");
        helper.assertTrue(!TrapTargetMode.PASSIVE_MOBS_ONLY.canTarget(zombie, null),
                "PASSIVE_MOBS_ONLY should never target hostile mobs");
        helper.succeed();
    }

    // ------------------------------------------------------------------
    // Ghillie set
    // ------------------------------------------------------------------

    @GameTest(template = "catapult_pad")
    public static void ghillieSetCountsWornPieces(GameTestHelper helper) {
        Player twoPieces = spawnMockPlayerWithGhillie(helper, 2);
        helper.assertTrue(GhillieSet.countWornPieces(twoPieces) == 2,
                "Wearing two ghillie pieces should count as two");
        helper.assertTrue(GhillieSet.isTrapStealthy(twoPieces),
                "Two pieces should grant trap detection stealth");
        helper.assertTrue(!GhillieSet.isFullSet(twoPieces),
                "Two pieces should not grant the full set bonus");

        Player fourPieces = spawnMockPlayerWithGhillie(helper, 4);
        helper.assertTrue(GhillieSet.countWornPieces(fourPieces) == 4,
                "Wearing four ghillie pieces should count as four");
        helper.assertTrue(GhillieSet.isTrapStealthy(fourPieces) && GhillieSet.isFullSet(fourPieces),
                "Four pieces should grant the full set bonus");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void flameTrapDoesNotTriggerOnStealthyWearer(GameTestHelper helper) {
        FlameTrapEntity trap = helper.spawn(ModEntities.FLAME_TRAP.get(), CATAPULT_POS);
        trap.setSettingValue(2, 3.0);
        LivingEntity wearer = spawnGhillieWearer(helper, 2);

        helper.startSequence()
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(wearer.getHealth() >= wearer.getMaxHealth(),
                            "Flame trap must not detect a stealthy ghillie wearer");
                    helper.assertTrue(wearer.getRemainingFireTicks() <= 0,
                            "Stealthy ghillie wearer should not be set on fire");
                })
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void flameTrapActiveBurnStillHitsTwoPieceWearer(GameTestHelper helper) {
        FlameTrapEntity trap = helper.spawn(ModEntities.FLAME_TRAP.get(), CATAPULT_POS);
        trap.setSettingValue(2, 3.0);
        Pig pig = spawnPigOnPad(helper);
        LivingEntity wearer = spawnGhillieWearer(helper, 2);

        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(pig.getHealth() < pig.getMaxHealth(),
                        "Pig should trigger the flame trap"))
                .thenWaitUntil(() -> helper.assertTrue(wearer.getHealth() < wearer.getMaxHealth(),
                        "A 2-piece wearer walking into active flames should still burn"))
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void flameTrapCannotHurtFullSetWearer(GameTestHelper helper) {
        // Trap immunity is opt-in (off by default): enable it for this test, restore after.
        boolean immunityWas = Config.GHILLIE_TRAP_IMMUNITY.get();
        Config.GHILLIE_TRAP_IMMUNITY.set(true);
        FlameTrapEntity trap = helper.spawn(ModEntities.FLAME_TRAP.get(), CATAPULT_POS);
        trap.setSettingValue(2, 3.0);
        Pig pig = spawnPigOnPad(helper);
        LivingEntity wearer = spawnGhillieWearer(helper, 4);

        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(pig.getHealth() < pig.getMaxHealth(),
                        "Pig should trigger the flame trap"))
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(wearer.getHealth() >= wearer.getMaxHealth(),
                            "Full-set wearer must be immune to trap damage");
                    helper.assertTrue(wearer.getRemainingFireTicks() <= 0,
                            "Full-set wearer should not be set on fire by the trap");
                })
                .thenExecute(() -> Config.GHILLIE_TRAP_IMMUNITY.set(immunityWas))
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void bearTrapDoesNotTriggerOnStealthyWearer(GameTestHelper helper) {
        BearTrapEntity trap = spawnBearTrap(helper, 5.0, 8.0);
        LivingEntity wearer = spawnGhillieWearer(helper, 2);

        helper.startSequence()
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(wearer.getHealth() >= wearer.getMaxHealth(),
                            "Bear trap must not detect a stealthy ghillie wearer");
                    helper.assertTrue(trap.getTriggerTicks() == 0,
                            "Bear trap should never have snapped on a stealthy wearer");
                })
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void teslaTrapDoesNotChargeOnStealthyWearer(GameTestHelper helper) {
        TeslaTrapEntity trap = helper.spawn(ModEntities.TESLA_TRAP.get(), CATAPULT_POS);
        trap.setSettingValue(0, 5.0);
        trap.setSettingValue(1, 2.0);
        trap.setSettingValue(3, 5.0);
        LivingEntity wearer = spawnGhillieWearer(helper, 2);

        helper.startSequence()
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(wearer.getHealth() >= wearer.getMaxHealth(),
                            "Tesla trap must not zap a stealthy ghillie wearer");
                    helper.assertTrue(!wearer.hasEffect(ModEffects.SHOCKED_EFFECT),
                            "Tesla trap must not shock a stealthy ghillie wearer");
                })
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void catapultStillThrowsFullSetWearer(GameTestHelper helper) {
        spawnSingleUseCatapult(helper);
        spawnGhillieWearer(helper, 4);

        // Nothing hides from the catapult: even the full set gets charged and thrown.
        helper.startSequence()
                .thenWaitUntil(() -> assertTrapExhausted(helper, ModEntities.CATAPULT.get()))
                .thenSucceed();
    }

    @GameTest(template = "catapult_pad")
    public static void ghillieSilencesFootstepSoundsOnly(GameTestHelper helper) {
        Player fourPieces = spawnMockPlayerWithGhillie(helper, 4);
        Holder<SoundEvent> step = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.STONE_STEP);
        helper.assertTrue(GhillieSet.shouldSilenceSound(fourPieces, step),
                "Footsteps should be silenced for a full-set wearer");

        Holder<SoundEvent> hurt = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.PLAYER_HURT);
        helper.assertTrue(!GhillieSet.shouldSilenceSound(fourPieces, hurt),
                "Hurt sounds should still play for a full-set wearer");

        Player naked = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertTrue(!GhillieSet.shouldSilenceSound(naked, step),
                "Without the full set nothing should be silenced");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void ghillieSoundHandlerCancelsFootsteps(GameTestHelper helper) {
        Player fourPieces = spawnMockPlayerWithGhillie(helper, 4);

        PlayLevelSoundEvent.AtEntity step = new PlayLevelSoundEvent.AtEntity(fourPieces,
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.STONE_STEP),
                SoundSource.PLAYERS, 1.0F, 1.0F);
        NeoForge.EVENT_BUS.post(step);
        helper.assertTrue(step.isCanceled(),
                "Footstep sound events should be canceled for a full-set wearer");

        PlayLevelSoundEvent.AtEntity hurt = new PlayLevelSoundEvent.AtEntity(fourPieces,
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.PLAYER_HURT),
                SoundSource.PLAYERS, 1.0F, 1.0F);
        NeoForge.EVENT_BUS.post(hurt);
        helper.assertTrue(!hurt.isCanceled(),
                "Hurt sound events should not be canceled for a full-set wearer");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void ghillieDamageHandlerIgnoresTrapDamageForFullSet(GameTestHelper helper) {
        Player fourPieces = spawnMockPlayerWithGhillie(helper, 4);
        DamageSource trapSource = helper.getLevel().damageSources().source(ModDamageTypes.TRAP, null);

        LivingIncomingDamageEvent protectedEvent =
                new LivingIncomingDamageEvent(fourPieces, new DamageContainer(trapSource, 4.0F));
        NeoForge.EVENT_BUS.post(protectedEvent);
        helper.assertTrue(protectedEvent.isCanceled(),
                "Trap damage should be canceled for a full-set wearer");

        Player naked = helper.makeMockPlayer(GameType.SURVIVAL);
        LivingIncomingDamageEvent unprotectedEvent =
                new LivingIncomingDamageEvent(naked, new DamageContainer(trapSource, 4.0F));
        NeoForge.EVENT_BUS.post(unprotectedEvent);
        helper.assertTrue(!unprotectedEvent.isCanceled(),
                "Trap damage should still apply without the full set");
        helper.succeed();
    }

    // ------------------------------------------------------------------
    // Worldgen
    // ------------------------------------------------------------------

    @GameTest(template = "catapult_pad")
    public static void sulphurWorldgenIsLoadedFromDatapack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        RegistryAccess registries = level.registryAccess();

        Registry<ConfiguredFeature<?, ?>> configuredFeatures = registries.registryOrThrow(Registries.CONFIGURED_FEATURE);
        helper.assertTrue(configuredFeatures.containsKey(ModConfiguredFeatures.SULPHUR_ORE_KEY),
                "Sulphur ore configured feature should be registered");

        Registry<PlacedFeature> placedFeatures = registries.registryOrThrow(Registries.PLACED_FEATURE);
        helper.assertTrue(placedFeatures.containsKey(ModPlacedFeatures.SULPHUR_ORE_PLACED_KEY),
                "Sulphur ore placed feature should be registered");

        Registry<BiomeModifier> biomeModifiers = registries.registryOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
        BiomeModifier modifier = biomeModifiers.get(ModBiomeModifiers.ADD_SULPHUR_ORE_KEY);
        helper.assertTrue(modifier instanceof BiomeModifiers.AddFeaturesBiomeModifier,
                "Sulphur ore biome modifier should be registered as an add_features modifier");

        registries.lookupOrThrow(Registries.BIOME).getOrThrow(BiomeTags.IS_OVERWORLD);
        helper.succeed();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static CatapultEntity spawnSingleUseCatapult(GameTestHelper helper) {
        CatapultEntity catapult = helper.spawn(ModEntities.CATAPULT.get(), CATAPULT_POS);
        catapult.setSettingValue(2, 1.0);
        return catapult;
    }

    private static Pig spawnPigOnPad(GameTestHelper helper) {
        Pig pig = helper.spawn(EntityType.PIG, CATAPULT_POS);
        pig.setNoAi(true);
        return pig;
    }

    /** Mock player for pure logic checks; NOT added to the level (no trap detection). */
    private static Player spawnMockPlayerWithGhillie(GameTestHelper helper, int pieces) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        equipGhilliePieces(player, pieces);
        return player;
    }

    /**
     * Trap-interaction wearer: an armored zombie standing in for a player. The trap-side
     * set logic is entity-agnostic (LivingEntity + worn item tag), and zombies can be
     * spawned by the framework (added to the level, damageable, auto-cleaned), unlike
     * mock players. The level time is set to night so the zombie does not burn in
     * daylight and skew the fire-ticks assertions.
     */
    private static Zombie spawnGhillieWearer(GameTestHelper helper, int pieces) {
        helper.getLevel().setDayTime(18000);
        Zombie wearer = helper.spawn(EntityType.ZOMBIE, CATAPULT_POS);
        wearer.setNoAi(true);
        equipGhilliePieces(wearer, pieces);
        return wearer;
    }

    private static void equipGhilliePieces(LivingEntity entity, int pieces) {
        if (pieces >= 1) {
            entity.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.GHILLIE_SUIT.get()));
        }
        if (pieces >= 2) {
            entity.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.GHILLIE_LEGGINGS.get()));
        }
        if (pieces >= 3) {
            entity.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.GHILLIE_BOOTS.get()));
        }
        if (pieces >= 4) {
            entity.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.GHILLIE_HOOD.get()));
        }
    }

    // ------------------------------------------------------------------
    // Recipes and enchantments
    // ------------------------------------------------------------------

    @GameTest(template = "catapult_pad")
    public static void survivalRecipesWork(GameTestHelper helper) {
        ItemStack none = ItemStack.EMPTY;
        // Two kinds of leaves, to check that the recipes use the leaves tag.
        ItemStack oak = new ItemStack(Items.OAK_LEAVES);
        ItemStack cherry = new ItemStack(Items.CHERRY_LEAVES);

        assertCrafts(helper, 2, 1, ModItems.TESTAMENT.get(), 4,
                new ItemStack(Items.ARROW), new ItemStack(Items.GUNPOWDER));
        assertCrafts(helper, 2, 1, ModItems.HAND_CROSSBOW.get(), 1,
                new ItemStack(Items.CROSSBOW), new ItemStack(Items.TRIPWIRE_HOOK));
        assertCrafts(helper, 3, 1, ModItems.GALE_FORCE.get(), 1,
                new ItemStack(ModItems.HAND_CROSSBOW.get()), new ItemStack(Items.FEATHER), new ItemStack(Items.DIAMOND));
        assertCrafts(helper, 3, 2, ModItems.GHILLIE_HOOD.get(), 1, oak, cherry, oak, cherry, none, oak);
        assertCrafts(helper, 3, 3, ModItems.GHILLIE_SUIT.get(), 1,
                oak, none, cherry, oak, cherry, oak, oak, oak, cherry);
        assertCrafts(helper, 3, 3, ModItems.GHILLIE_LEGGINGS.get(), 1,
                oak, cherry, oak, oak, none, cherry, oak, none, oak);
        assertCrafts(helper, 3, 2, ModItems.GHILLIE_BOOTS.get(), 1, oak, none, cherry, cherry, none, oak);

        // Shapeless recipes, with the ingredients in the opposite order to the recipe files.
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        assertCrafts(helper, 2, 1, ModItems.FLAME_TRAP.get(), 1, iron, new ItemStack(Items.FLINT_AND_STEEL));
        assertCrafts(helper, 2, 1, ModItems.BEAR_TRAP.get(), 1, iron, new ItemStack(Items.IRON_BARS));
        assertCrafts(helper, 2, 1, ModItems.CATAPULT.get(), 1, iron, new ItemStack(Items.HEAVY_WEIGHTED_PRESSURE_PLATE));
        assertCrafts(helper, 2, 1, ModItems.TESLA_TRAP.get(), 1, iron, new ItemStack(Items.LIGHTNING_ROD));
        assertCrafts(helper, 3, 1, ModItems.TRAP_TOOLS.get(), 1,
                iron, new ItemStack(Items.IRON_BARS), new ItemStack(Items.SHEARS));
        ItemStack sulphur = new ItemStack(ModItems.SULPHUR.get());
        assertCrafts(helper, 3, 1, Items.GUNPOWDER, 3, new ItemStack(Items.CHARCOAL), sulphur, sulphur);
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void tippedTestamentRecipeWorks(GameTestHelper helper) {
        ItemStack testament = new ItemStack(ModItems.TESTAMENT.get());
        // Normal drinkable potions are accepted too (unlike vanilla tipped arrows, which need lingering).
        for (Item potionItem : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)) {
            ItemStack potion = PotionContents.createItemStack(potionItem, Potions.REGENERATION);
            ItemStack result = craft(helper, 3, 3, testament, testament, testament, testament, potion,
                    testament, testament, testament, testament);
            helper.assertTrue(result.is(ModItems.TESTAMENT.get()) && result.getCount() == 8,
                    potionItem + ": expected 8 Testament but crafted " + result);
            helper.assertTrue(result.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                    .is(Potions.REGENERATION), potionItem + ": the Testament should keep the potion");
        }

        ItemStack water = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        helper.assertTrue(craft(helper, 3, 3, testament, testament, testament, testament, water,
                testament, testament, testament, testament).isEmpty(), "Water bottles must not tip Testament");
        helper.assertTrue(craft(helper, 3, 3, testament, testament, testament, testament,
                PotionContents.createItemStack(Items.POTION, Potions.REGENERATION),
                testament, testament, testament, ItemStack.EMPTY).isEmpty(), "Every slot needs a Testament");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void crossbowsAreEnchantableAndGhillieIsNot(GameTestHelper helper) {
        List<Holder.Reference<Enchantment>> enchantments = helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).listElements().toList();
        ItemStack vanilla = new ItemStack(Items.CROSSBOW);
        for (Item crossbow : List.of(ModItems.HAND_CROSSBOW.get(), ModItems.GALE_FORCE.get())) {
            ItemStack stack = new ItemStack(crossbow);
            helper.assertTrue(stack.isEnchantable(), crossbow + " should work in an enchanting table");
            for (Holder.Reference<Enchantment> enchantment : enchantments) {
                helper.assertTrue(enchantment.value().canEnchant(stack) == enchantment.value().canEnchant(vanilla),
                        crossbow + " should match the vanilla crossbow for " + enchantment.key().location());
            }
        }
        for (Item piece : List.of(ModItems.GHILLIE_HOOD.get(), ModItems.GHILLIE_SUIT.get(),
                ModItems.GHILLIE_LEGGINGS.get(), ModItems.GHILLIE_BOOTS.get())) {
            ItemStack stack = new ItemStack(piece);
            helper.assertTrue(!stack.isEnchantable(), piece + " must not work in an enchanting table");
            helper.assertTrue(!stack.isBookEnchantable(new ItemStack(Items.ENCHANTED_BOOK)),
                    piece + " must not accept enchanted books");
            for (Holder.Reference<Enchantment> enchantment : enchantments) {
                helper.assertTrue(!enchantment.value().canEnchant(stack),
                        piece + " must not support " + enchantment.key().location());
            }
        }
        // A missing item in our tag files would break these tags for vanilla items too.
        for (TagKey<Item> tag : List.of(ItemTags.ARMOR_ENCHANTABLE, ItemTags.HEAD_ARMOR_ENCHANTABLE,
                ItemTags.DURABILITY_ENCHANTABLE, ItemTags.VANISHING_ENCHANTABLE)) {
            helper.assertTrue(new ItemStack(Items.IRON_HELMET).is(tag), tag.location() + " should still load");
        }
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void ghilliePiecesGiveFractionalArmor(GameTestHelper helper) {
        // Expected armor points per piece: hood 0.5, suit 1, leggings 1, boots 0.5.
        Map<Item, Double> expected = Map.of(
                ModItems.GHILLIE_HOOD.get(), 0.5,
                ModItems.GHILLIE_SUIT.get(), 1.0,
                ModItems.GHILLIE_LEGGINGS.get(), 1.0,
                ModItems.GHILLIE_BOOTS.get(), 0.5);
        expected.forEach((piece, armor) -> {
            ItemStack stack = new ItemStack(piece);
            EquipmentSlot slot = ((ArmorItem) piece).getEquipmentSlot();
            double[] total = {0};
            stack.forEachModifier(slot, (attribute, modifier) -> {
                if (attribute.is(Attributes.ARMOR)) {
                    total[0] += modifier.amount();
                }
            });
            helper.assertTrue(total[0] == armor, piece + " should give " + armor + " armor, got " + total[0]);
        });
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void quickChargeIsBlockedOnModCrossbows(GameTestHelper helper) {
        ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.nameUUIDFromBytes("quick_charge".getBytes()), "quick_charge"));
        var lookup = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Holder<Enchantment> quickCharge = lookup.getOrThrow(Enchantments.QUICK_CHARGE);
        Holder<Enchantment> piercing = lookup.getOrThrow(Enchantments.PIERCING);
        Holder<Enchantment> multishot = lookup.getOrThrow(Enchantments.MULTISHOT);
        Holder<Enchantment> unbreaking = lookup.getOrThrow(Enchantments.UNBREAKING);

        for (Item crossbow : List.of(ModItems.HAND_CROSSBOW.get(), ModItems.GALE_FORCE.get())) {
            ItemStack stack = new ItemStack(crossbow);
            helper.assertTrue(!stack.isPrimaryItemFor(quickCharge), crossbow + ": table must not offer Quick Charge");
            helper.assertTrue(stack.isPrimaryItemFor(piercing) && stack.isPrimaryItemFor(multishot)
                    && stack.isPrimaryItemFor(unbreaking), crossbow + ": table should offer other enchantments");

            for (boolean creative : new boolean[] {false, true}) {
                player.getAbilities().instabuild = creative;
                helper.assertTrue(anvilResult(player, stack, quickCharge).isEmpty(),
                        crossbow + ": anvil must refuse Quick Charge, creative=" + creative);
                helper.assertTrue(anvilResult(player, stack, quickCharge, unbreaking).isEmpty(),
                        crossbow + ": anvil must refuse mixed Quick Charge books, creative=" + creative);
                helper.assertTrue(anvilResult(player, stack, piercing).getEnchantmentLevel(piercing) == 1,
                        crossbow + ": anvil should accept Piercing, creative=" + creative);
            }
        }
        player.getAbilities().instabuild = false;
        ItemStack vanilla = anvilResult(player, new ItemStack(Items.CROSSBOW), quickCharge);
        helper.assertTrue(vanilla.getEnchantmentLevel(quickCharge) == 1, "Vanilla crossbows must keep Quick Charge");
        helper.succeed();
    }

    @SafeVarargs
    private static ItemStack anvilResult(ServerPlayer player, ItemStack item, Holder<Enchantment>... enchantments) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        for (Holder<Enchantment> enchantment : enchantments) {
            book.enchant(enchantment, 1);
        }
        AnvilMenu menu = new AnvilMenu(0, player.getInventory());
        menu.getSlot(AnvilMenu.INPUT_SLOT).set(item.copy());
        menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(book);
        return menu.getSlot(AnvilMenu.RESULT_SLOT).getItem();
    }

    @GameTest(template = "catapult_pad")
    public static void catapultRemoveButtonOnlyWorksForOwnerOnce(GameTestHelper helper) {
        ServerPlayer owner = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.nameUUIDFromBytes("catapult_owner".getBytes()), "catapult_owner"));
        ServerPlayer stranger = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.nameUUIDFromBytes("catapult_stranger".getBytes()), "catapult_stranger"));
        owner.getInventory().clearContent();
        stranger.getInventory().clearContent();
        CatapultEntity catapult = helper.spawn(ModEntities.CATAPULT.get(), CATAPULT_POS);
        catapult.setOwner(owner.getUUID());
        // The same server-side menu that Trap Tools opens.
        TrapConfigMenu menu = new TrapConfigMenu(0, catapult);

        helper.assertTrue(!menu.clickMenuButton(stranger, TrapConfigMenu.BUTTON_REMOVE),
                "Someone else must not be able to remove the catapult");
        helper.assertTrue(catapult.isAlive() && stranger.getInventory().countItem(ModItems.CATAPULT.get()) == 0,
                "The catapult should still be there after a stranger's click");
        helper.assertTrue(!menu.clickMenuButton(owner, TrapConfigMenu.BUTTON_REMOVE + 1),
                "Other button numbers must do nothing");

        helper.assertTrue(menu.clickMenuButton(owner, TrapConfigMenu.BUTTON_REMOVE),
                "The owner's click should remove the catapult");
        helper.assertTrue(catapult.isRemoved(), "The catapult should be gone");
        helper.assertTrue(owner.getInventory().countItem(ModItems.CATAPULT.get()) == 1,
                "The owner should get exactly one catapult back");

        // Minecraft only passes a click on when stillValid is true, so a second click
        // (or a faked one) after removal can't give another catapult.
        helper.assertTrue(!menu.stillValid(owner), "The menu must stop working once the catapult is gone");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void trapsCannotBePlacedInsideBlocks(GameTestHelper helper) {
        ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.nameUUIDFromBytes("trap_placement".getBytes()), "trap_placement"));
        player.getAbilities().instabuild = false;
        helper.setBlock(CATAPULT_POS.below(), Blocks.GRASS_BLOCK);

        for (Item trap : List.of(ModItems.FLAME_TRAP.get(), ModItems.BEAR_TRAP.get(),
                ModItems.CATAPULT.get(), ModItems.TESLA_TRAP.get())) {
            for (Block blocked : List.of(Blocks.STONE, Blocks.CHEST, Blocks.TORCH, Blocks.RAIL)) {
                assertTrapPlacement(helper, player, trap, blocked, false);
            }
            for (Block free : List.of(Blocks.AIR, Blocks.SHORT_GRASS, Blocks.WATER)) {
                assertTrapPlacement(helper, player, trap, free, true);
            }
        }
        // A trap on top of a fence is not inside it, even though fences are 1.5 blocks tall.
        helper.setBlock(CATAPULT_POS.below(), Blocks.OAK_FENCE);
        assertTrapPlacement(helper, player, ModItems.BEAR_TRAP.get(), Blocks.AIR, true);
        helper.succeed();
    }

    /** Uses a trap on the block below {@code CATAPULT_POS} while the given block fills that space. */
    private static void assertTrapPlacement(GameTestHelper helper, ServerPlayer player, Item trap, Block inSpace,
            boolean allowed) {
        helper.setBlock(CATAPULT_POS, inSpace);
        helper.assertBlockPresent(inSpace, CATAPULT_POS);
        ItemStack stack = new ItemStack(trap, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos clicked = helper.absolutePos(CATAPULT_POS.below());
        InteractionResult result = trap.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(clicked), Direction.UP, clicked, false)));

        List<AbstractTrapEntity> placed = helper.getLevel().getEntitiesOfClass(AbstractTrapEntity.class,
                new AABB(helper.absolutePos(CATAPULT_POS)));
        placed.forEach(AbstractTrapEntity::discard);
        helper.setBlock(CATAPULT_POS, Blocks.AIR);

        String message = trap + " in " + inSpace + ", allowed=" + allowed;
        helper.assertTrue(result.consumesAction() == allowed, message + ": wrong result " + result);
        helper.assertTrue(placed.size() == (allowed ? 1 : 0), message + ": placed " + placed.size());
        helper.assertTrue(stack.getCount() == (allowed ? 1 : 2), message + ": items left " + stack.getCount());
    }

    /** Crafts with the real recipe list, like a crafting table. Empty if nothing matches. */
    private static ItemStack craft(GameTestHelper helper, int width, int height, ItemStack... grid) {
        CraftingInput input = CraftingInput.of(width, height, List.of(grid));
        return helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    private static void assertCrafts(GameTestHelper helper, int width, int height, Item expected, int count,
            ItemStack... grid) {
        ItemStack result = craft(helper, width, height, grid);
        helper.assertTrue(result.is(expected) && result.getCount() == count,
                "Expected " + count + " " + expected + " but crafted " + result);
    }

    // ------------------------------------------------------------------
    // Trap setting steps
    // ------------------------------------------------------------------

    @GameTest(template = "catapult_pad")
    public static void trapSettingsSnapToStepAndLimits(GameTestHelper helper) {
        TeslaTrapEntity tesla = helper.spawn(ModEntities.TESLA_TRAP.get(), CATAPULT_POS);
        assertSetting(helper, tesla, 0, 5.3, 5.0);
        assertSetting(helper, tesla, 0, 5.6, 6.0);
        assertSetting(helper, tesla, 0, 50.0, 6.0);
        assertSetting(helper, tesla, 1, 1.7, 1.5);

        CatapultEntity catapult = helper.spawn(ModEntities.CATAPULT.get(), CATAPULT_POS);
        assertSetting(helper, catapult, 0, 2.0, 2.0);
        assertSetting(helper, catapult, 0, 2.25, 2.2);
        assertSetting(helper, catapult, 0, 2.35, 2.4);
        assertSetting(helper, catapult, 0, 0.5, 0.5);
        assertSetting(helper, catapult, 0, 0.6, 0.6);
        assertSetting(helper, catapult, 0, 5.0, 5.0);

        // The slider rounds a value, sends it in tenths, and the server rounds it again.
        // The second rounding must never change it, or the label would be wrong.
        for (AbstractTrapEntity trap : List.of(tesla, catapult,
                helper.spawn(ModEntities.FLAME_TRAP.get(), CATAPULT_POS),
                helper.spawn(ModEntities.BEAR_TRAP.get(), CATAPULT_POS))) {
            for (TrapSetting spec : trap.getSettings()) {
                for (double value = spec.min(); value <= spec.max(); value += 0.05) {
                    double shown = spec.snap(value);
                    double saved = spec.snap(Math.round(shown * 10.0) / 10.0);
                    helper.assertTrue(shown == saved, spec.key() + ": slider shows " + shown
                            + " but the server would save " + saved);
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void oldSavedTrapValuesAreSnappedOnLoad(GameTestHelper helper) {
        TeslaTrapEntity trap = helper.spawn(ModEntities.TESLA_TRAP.get(), CATAPULT_POS);
        loadOldTrap(trap, 50.0, 1000.0, 800);
        helper.assertTrue(trap.getDamage() == 6.0, "Old damage should drop to the max");
        helper.assertTrue(trap.getSettingValue(4) == 30.0, "Old max uses should drop to the max");
        helper.assertTrue(savedUses(trap) == 30, "Old remaining uses should drop to the max");

        loadOldTrap(trap, 5.3, 10.0, 3);
        helper.assertTrue(trap.getDamage() == 5.0, "Old damage should move to the nearest step");
        helper.assertTrue(savedUses(trap) == 3, "Loading must not refill a partly used trap");

        loadOldTrap(trap, 4.0, 0.0, -1);
        helper.assertTrue(savedUses(trap) == -1, "Unbreakable traps should stay unbreakable");
        helper.succeed();
    }

    private static void assertSetting(GameTestHelper helper, AbstractTrapEntity trap, int index, double value,
            double expected) {
        trap.setSettingValue(index, value);
        helper.assertTrue(trap.getSettingValue(index) == expected,
                value + " should be saved as " + expected + " but was " + trap.getSettingValue(index));
    }

    private static void loadOldTrap(TeslaTrapEntity trap, double damage, double maxUses, int usesRemaining) {
        CompoundTag tag = trap.saveWithoutId(new CompoundTag());
        ListTag settings = tag.getList("Settings", ListTag.TAG_DOUBLE);
        settings.set(0, DoubleTag.valueOf(damage));
        settings.set(4, DoubleTag.valueOf(maxUses));
        tag.put("Settings", settings);
        tag.putInt("UsesRemaining", usesRemaining);
        trap.load(tag);
    }

    private static int savedUses(TeslaTrapEntity trap) {
        return trap.saveWithoutId(new CompoundTag()).getInt("UsesRemaining");
    }

    // ------------------------------------------------------------------
    // Gale Force dash validation
    // ------------------------------------------------------------------

    @GameTest(template = "catapult_pad")
    public static void galeForceDashesWhenRequestArrivesBeforeShot(GameTestHelper helper) {
        ServerPlayer player = dashTestPlayer(helper, "gf_dash_order");

        // Same order as a real client: dash request first, then the shot.
        GaleForceDashPayload.saveRequest(player, new GaleForceDashPayload(0.0F, 1.0F));
        assertDashed(helper, player, false, "A request without a shot must not move the player");
        fireCrossbow(helper, player, ModItems.GALE_FORCE.get());
        assertDashed(helper, player, true, "A request followed by a real shot should dash");

        player.setDeltaMovement(Vec3.ZERO);
        fireCrossbow(helper, player, ModItems.GALE_FORCE.get());
        assertDashed(helper, player, false, "A request must only work for one shot");

        GaleForceDashPayload.saveRequest(player, new GaleForceDashPayload(Float.NaN, Float.POSITIVE_INFINITY));
        fireCrossbow(helper, player, ModItems.GALE_FORCE.get());
        assertDashed(helper, player, true, "Invalid directions should become a normal forward dash");
        helper.succeed();
    }

    @GameTest(template = "catapult_pad")
    public static void galeForceDashIsRefusedWhenRulesFail(GameTestHelper helper) {
        ServerPlayer player = dashTestPlayer(helper, "gf_dash_rules");
        GaleForceDashPayload request = new GaleForceDashPayload(0.0F, 1.0F);

        fireCrossbow(helper, player, ModItems.GALE_FORCE.get());
        assertDashed(helper, player, false, "A shot without a request must not dash");

        player.setOnGround(false);
        GaleForceDashPayload.saveRequest(player, request);
        fireCrossbow(helper, player, ModItems.GALE_FORCE.get());
        assertDashed(helper, player, false, "Dash must be refused in mid-air");
        player.setOnGround(true);
        fireCrossbow(helper, player, ModItems.GALE_FORCE.get());
        assertDashed(helper, player, false, "A refused request must not be kept for a later shot");

        long now = player.level().getGameTime();
        player.setData(ModAttachments.GALE_FORCE_DASH_REQUEST,
                new GaleForceDashPayload.DashRequest(0.0F, 1.0F, now - 6L));
        fireCrossbow(helper, player, ModItems.GALE_FORCE.get());
        assertDashed(helper, player, false, "A request older than 5 ticks must be refused");

        GaleForceDashPayload.saveRequest(player, request);
        fireCrossbow(helper, player, ModItems.HAND_CROSSBOW.get());
        assertDashed(helper, player, false, "Firing another crossbow must not dash");
        helper.succeed();
    }

    private static ServerPlayer dashTestPlayer(GameTestHelper helper, String name) {
        // Vanilla's mock server player cannot be created on NeoForge 21.0 (it trips the payload
        // check), so use a FakePlayer, which is a real ServerPlayer.
        ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
        BlockPos pos = helper.absolutePos(CATAPULT_POS);
        player.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        player.setOnGround(true);
        player.setDeltaMovement(Vec3.ZERO);
        return player;
    }

    /** Fires a loaded crossbow through its normal use code and checks the charge was spent. */
    private static void fireCrossbow(GameTestHelper helper, ServerPlayer player, Item crossbow) {
        ItemStack weapon = new ItemStack(crossbow);
        weapon.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(new ItemStack(Items.ARROW)));
        player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
        weapon.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(!CrossbowItem.isCharged(weapon), "The crossbow should have fired");
    }

    private static void assertDashed(GameTestHelper helper, ServerPlayer player, boolean expected, String message) {
        // Yaw 0 + forward input = a dash toward +Z at the configured speed.
        Vec3 dash = new Vec3(0.0, 0.0, Config.GALE_FORCE_DASH_SPEED.get());
        Vec3 wanted = expected ? dash : Vec3.ZERO;
        helper.assertTrue(player.getDeltaMovement().distanceTo(wanted) < 0.001,
                message + " (movement was " + player.getDeltaMovement() + ")");
    }

    private static BearTrapEntity spawnBearTrap(GameTestHelper helper, double damage, double durationSeconds) {
        return spawnBearTrapAt(helper, CATAPULT_POS, damage, durationSeconds);
    }

    private static BearTrapEntity spawnBearTrapAt(GameTestHelper helper, BlockPos pos, double damage) {
        return spawnBearTrapAt(helper, pos, damage, 8.0);
    }

    private static BearTrapEntity spawnBearTrapAt(GameTestHelper helper, BlockPos pos, double damage,
            double durationSeconds) {
        BearTrapEntity trap = helper.spawn(ModEntities.BEAR_TRAP.get(), pos);
        trap.setSettingValue(0, damage);
        trap.setSettingValue(1, durationSeconds);
        return trap;
    }

    private static void assertHealthEquals(GameTestHelper helper, LivingEntity entity, float expected) {
        helper.assertTrue(Math.abs(entity.getHealth() - expected) < 0.01F,
                "Expected health " + expected + " but was " + entity.getHealth());
    }

    private static void assertTrapExhausted(GameTestHelper helper, EntityType<?> trapType) {
        // Exhausted traps are discarded and leave no block behind (only a possible iron ingot).
        helper.assertEntityNotPresent(trapType, CATAPULT_POS);
        helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.AIR, CATAPULT_POS);
    }
}
