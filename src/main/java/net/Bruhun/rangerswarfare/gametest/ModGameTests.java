package net.Bruhun.rangerswarfare.gametest;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.block.BrokenTrapBlock;
import net.Bruhun.rangerswarfare.block.ModBlocks;
import net.Bruhun.rangerswarfare.entity.ModEntities;
import net.Bruhun.rangerswarfare.entity.custom.CatapultEntity;
import net.Bruhun.rangerswarfare.worldgen.ModBiomeModifiers;
import net.Bruhun.rangerswarfare.worldgen.ModConfiguredFeatures;
import net.Bruhun.rangerswarfare.worldgen.ModPlacedFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@GameTestHolder(RangersWarfare.MODID)
@PrefixGameTestTemplate(false)
public final class ModGameTests {
    private static final BlockPos CATAPULT_POS = new BlockPos(1, 1, 1);

    private ModGameTests() {
    }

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
    public static void catapultExhaustsIntoBrokenBlock(GameTestHelper helper) {
        CatapultEntity catapult = spawnSingleUseCatapult(helper);

        catapult.consumeUse();

        assertBrokenCatapult(helper);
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
                    assertBrokenCatapult(helper);
                })
                .thenSucceed();
    }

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

    private static CatapultEntity spawnSingleUseCatapult(GameTestHelper helper) {
        CatapultEntity catapult = helper.spawn(ModEntities.CATAPULT.get(), CATAPULT_POS);
        catapult.setSettingValue(2, 1.0);
        return catapult;
    }

    private static void assertBrokenCatapult(GameTestHelper helper) {
        helper.assertBlockState(CATAPULT_POS,
                state -> state.is(ModBlocks.BROKEN_TRAP.get())
                        && state.getValue(BrokenTrapBlock.TRAP_TYPE) == BrokenTrapBlock.TrapType.CATAPULT,
                () -> "Catapult should become a broken catapult block after its last use");
    }
}
