package net.Bruhun.rangerswarfare.worldgen;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class ModConfiguredFeatures {
    // CF > PF (how placed) > BM (where it is placed)

    public static final DeferredRegister<ConfiguredFeature<?, ?>> CONFIGURED_FEATURES =
            DeferredRegister.create(Registries.CONFIGURED_FEATURE, RangersWarfare.MODID);

    public static final ResourceKey<ConfiguredFeature<?, ?>> SULPHUR_ORE_KEY =
            ResourceKey.create(Registries.CONFIGURED_FEATURE,
                    ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "sulphur_ore"));

    public static final DeferredHolder<ConfiguredFeature<?, ?>, ConfiguredFeature<?, ?>> SULPHUR_ORE =
            CONFIGURED_FEATURES.register("sulphur_ore", ModConfiguredFeatures::sulphurOreFeature);

    public static void register(IEventBus eventBus) {
        CONFIGURED_FEATURES.register(eventBus);
    }

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(SULPHUR_ORE_KEY, sulphurOreFeature());
    }

    private static ConfiguredFeature<?, ?> sulphurOreFeature() {
        return new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(
                List.of(
                        OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES),
                                ModBlocks.SULPHUR_ORE.get().defaultBlockState()),
                        OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES),
                                ModBlocks.SULPHUR_ORE.get().defaultBlockState())),
                5));
    }
}
