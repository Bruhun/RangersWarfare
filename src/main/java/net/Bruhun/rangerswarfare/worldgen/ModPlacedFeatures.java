package net.Bruhun.rangerswarfare.worldgen;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class ModPlacedFeatures {

    public static final DeferredRegister<PlacedFeature> PLACED_FEATURES =
            DeferredRegister.create(Registries.PLACED_FEATURE, RangersWarfare.MODID);

    public static final ResourceKey<PlacedFeature> SULPHUR_ORE_PLACED_KEY =
            ResourceKey.create(Registries.PLACED_FEATURE,
                    ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "sulphur_ore_placed"));

    static {
        PLACED_FEATURES.register("sulphur_ore_placed", ModPlacedFeatures::sulphurOrePlaced);
    }

    public static void register(IEventBus eventBus) {
        PLACED_FEATURES.register(eventBus);
    }

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);
        context.register(SULPHUR_ORE_PLACED_KEY,
                new PlacedFeature(configuredFeatures.getOrThrow(ModConfiguredFeatures.SULPHUR_ORE_KEY),
                        placements()));
    }

    private static PlacedFeature sulphurOrePlaced() {
        return new PlacedFeature(ModConfiguredFeatures.SULPHUR_ORE, placements());
    }

    private static List<PlacementModifier> placements() {
        return List.of(
                CountPlacement.of(12),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(52)),
                BiomeFilter.biome());
    }
}
