package net.Bruhun.rangerswarfare;

import net.Bruhun.rangerswarfare.effect.ModEffects;
import net.Bruhun.rangerswarfare.entity.ModAttachments;
import net.Bruhun.rangerswarfare.entity.ModEntities;
import net.Bruhun.rangerswarfare.client.renderer.entity.TestamentArrowRenderer;
import net.Bruhun.rangerswarfare.item.ModCreativeModeTabs;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.slf4j.Logger;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.logging.LogUtils;
import net.Bruhun.rangerswarfare.block.ModBlocks;
import net.Bruhun.rangerswarfare.client.model.BearTrapModel;
import net.Bruhun.rangerswarfare.client.model.CatapultModel;
import net.Bruhun.rangerswarfare.client.model.FlameTrapModel;
import net.Bruhun.rangerswarfare.client.model.TeslaTrapModel;
import net.Bruhun.rangerswarfare.client.model.GhillieBodyModel;
import net.Bruhun.rangerswarfare.client.model.GhillieBootsModel;
import net.Bruhun.rangerswarfare.client.model.GhillieHoodModel;
import net.Bruhun.rangerswarfare.client.model.GhillieLegsModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.Bruhun.rangerswarfare.client.particle.TeslaZapParticle;
import net.Bruhun.rangerswarfare.client.renderer.entity.BearTrapRenderer;
import net.Bruhun.rangerswarfare.client.renderer.entity.CatapultRenderer;
import net.Bruhun.rangerswarfare.client.renderer.entity.FlameTrapRenderer;
import net.Bruhun.rangerswarfare.client.renderer.entity.GhilliePlayerRenderer;
import net.Bruhun.rangerswarfare.client.renderer.entity.HandCrossbowBoltRenderer;
import net.Bruhun.rangerswarfare.client.renderer.entity.TeslaTrapRenderer;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.item.ModRecipes;
import net.Bruhun.rangerswarfare.menu.ModMenuTypes;
import net.Bruhun.rangerswarfare.network.GaleForceDashPayload;
import net.Bruhun.rangerswarfare.network.TrapSettingPayload;
import net.Bruhun.rangerswarfare.particle.ModParticles;
import net.Bruhun.rangerswarfare.worldgen.ModConfiguredFeatures;
import net.Bruhun.rangerswarfare.worldgen.ModPlacedFeatures;
import net.Bruhun.rangerswarfare.client.screen.TrapConfigScreen;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.Bruhun.rangerswarfare.client.GhillieSetTooltip;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;


// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(RangersWarfare.MODID)
public class RangersWarfare {
    public static final String MODID = "rangerswarfare";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RangersWarfare(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (RangersWarfare) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        ModCreativeModeTabs.register(modEventBus);

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModEntities.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModParticles.register(modEventBus);
        ModEffects.register(modEventBus);

        ModConfiguredFeatures.register(modEventBus);
        ModPlacedFeatures.register(modEventBus);

        new PayloadRegistrar("1")
                .playToServer(TrapSettingPayload.TYPE, TrapSettingPayload.STREAM_CODEC, TrapSettingPayload::handle)
                .playToServer(GaleForceDashPayload.TYPE, GaleForceDashPayload.STREAM_CODEC, GaleForceDashPayload::handle);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // SERVER config: synced to clients on join, with optional per-world overrides (see Config).
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    // Add items to the vanilla combat tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.TESTAMENT);
            event.accept(ModItems.GHILLIE_HOOD);
            event.accept(ModItems.GHILLIE_SUIT);
            event.accept(ModItems.GHILLIE_LEGGINGS);
            event.accept(ModItems.GHILLIE_BOOTS);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    // Cone hat is not being released yet (see ModItems).
//    // The cone hat is not an ArmorItem, so NeoForge skips it when damaging armor.
//    // Give it iron-helmet behavior by applying the same durability damage vanilla applies to armor.
//    @SubscribeEvent
//    public void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
//        if (!event.isCanceled() && event.getEntity() instanceof Player player) {
//            ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
//            if (helmet.is(ModItems.CONE_HAT.get()) && helmet.canBeHurtBy(event.getSource())) {
//                helmet.hurtAndBreak((int) Math.max(1.0F, event.getAmount() / 4.0F), player, EquipmentSlot.HEAD);
//            }
//        }
//    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @EventBusSubscriber(modid = RangersWarfare.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static class ClientModEvents {

        @SubscribeEvent
        static void onClientSetup(FMLClientSetupEvent event) {
            ItemProperties.register(ModItems.HAND_CROSSBOW.get(), ResourceLocation.withDefaultNamespace("pull"),
                    (stack, level, entity, seed) -> entity == null ? 0.0F
                            : CrossbowItem.isCharged(stack) ? 0.0F
                            : (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks())
                                    / (float) Config.HAND_CROSSBOW_DRAW_TICKS.get());

            ItemProperties.register(ModItems.HAND_CROSSBOW.get(), ResourceLocation.withDefaultNamespace("pulling"),
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem()
                            && entity.getUseItem() == stack ? 1.0F : 0.0F);

            ItemProperties.register(ModItems.HAND_CROSSBOW.get(), ResourceLocation.withDefaultNamespace("charged"),
                    (stack, level, entity, seed) -> entity != null && CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);

            ItemProperties.register(ModItems.HAND_CROSSBOW.get(), ResourceLocation.withDefaultNamespace("firework"),
                    (stack, level, entity, seed) -> entity != null && CrossbowItem.isCharged(stack)
                            && stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY)
                                    .contains(Items.FIREWORK_ROCKET) ? 1.0F : 0.0F);

            ItemProperties.register(ModItems.GALE_FORCE.get(), ResourceLocation.withDefaultNamespace("pull"),
                    (stack, level, entity, seed) -> entity == null ? 0.0F
                            : CrossbowItem.isCharged(stack) ? 0.0F
                            : (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks())
                                    / (float) Config.GALEFORCE_CHARGE_TICKS.get());

            ItemProperties.register(ModItems.GALE_FORCE.get(), ResourceLocation.withDefaultNamespace("pulling"),
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem()
                            && entity.getUseItem() == stack ? 1.0F : 0.0F);

            ItemProperties.register(ModItems.GALE_FORCE.get(), ResourceLocation.withDefaultNamespace("charged"),
                    (stack, level, entity, seed) -> entity != null && CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);

            ItemProperties.register(ModItems.GALE_FORCE.get(),
                    ResourceLocation.fromNamespaceAndPath(MODID, "testament"),
                    (stack, level, entity, seed) -> entity != null && CrossbowItem.isCharged(stack)
                            && stack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY)
                                    .contains(ModItems.TESTAMENT.get()) ? 1.0F : 0.0F);


            EntityRenderers.register(ModEntities.TESTAMENT_ARROW.get(), TestamentArrowRenderer::new);

            EntityRenderers.register(ModEntities.HAND_CROSSBOW_BOLT.get(), HandCrossbowBoltRenderer::new);

            EntityRenderers.register(ModEntities.FLAME_TRAP.get(), FlameTrapRenderer::new);

            EntityRenderers.register(ModEntities.TESLA_TRAP.get(), TeslaTrapRenderer::new);

            EntityRenderers.register(ModEntities.CATAPULT.get(), CatapultRenderer::new);

            EntityRenderers.register(ModEntities.BEAR_TRAP.get(), BearTrapRenderer::new);

            // NeoForge 21.0 ignores EntityType.PLAYER entries in the normal renderer map:
            // players always render via EntityRenderers#PLAYER_PROVIDERS (made accessible
            // by the access transformer). Replace both skin providers so wide and slim
            // players render through the ghillie renderer.
            Map<PlayerSkin.Model, EntityRendererProvider<AbstractClientPlayer>> playerProviders =
                    new EnumMap<>(PlayerSkin.Model.class);
            playerProviders.put(PlayerSkin.Model.WIDE, ctx -> new GhilliePlayerRenderer(ctx, false));
            playerProviders.put(PlayerSkin.Model.SLIM, ctx -> new GhilliePlayerRenderer(ctx, true));
            EntityRenderers.PLAYER_PROVIDERS = playerProviders;
        }

        @SubscribeEvent
        static void onRegisterTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(GhillieSetTooltip.class, GhillieSetTooltip.Client::new);
        }

        @SubscribeEvent
        static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
            event.register(ModMenuTypes.TRAP_CONFIG.get(), TrapConfigScreen::new);
        }

        @SubscribeEvent
        static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(FlameTrapModel.LAYER_LOCATION, FlameTrapModel::createBodyLayer);
            event.registerLayerDefinition(TeslaTrapModel.LAYER_LOCATION, TeslaTrapModel::createBodyLayer);
            event.registerLayerDefinition(CatapultModel.LAYER_LOCATION, CatapultModel::createBodyLayer);
            event.registerLayerDefinition(BearTrapModel.LAYER_LOCATION, BearTrapModel::createBodyLayer);
            event.registerLayerDefinition(GhillieHoodModel.LAYER_LOCATION, GhillieHoodModel::createBodyLayer);
            event.registerLayerDefinition(GhillieBodyModel.LAYER_LOCATION, GhillieBodyModel::createBodyLayer);
            event.registerLayerDefinition(GhillieLegsModel.LAYER_LOCATION, GhillieLegsModel::createBodyLayer);
            event.registerLayerDefinition(GhillieBootsModel.LAYER_LOCATION, GhillieBootsModel::createBodyLayer);
        }

        @SubscribeEvent
        static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
            event.registerItem(new IClientItemExtensions() {
                private GhillieHoodModel model;

                @Override
                public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
                        EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                    if (equipmentSlot == EquipmentSlot.HEAD) {
                        if (this.model == null) {
                            this.model = new GhillieHoodModel(
                                    Minecraft.getInstance().getEntityModels().bakeLayer(GhillieHoodModel.LAYER_LOCATION));
                        }
                        return this.model;
                    }
                    return original;
                }
            }, ModItems.GHILLIE_HOOD.get());

            event.registerItem(new IClientItemExtensions() {
                private GhillieBodyModel model;

                @Override
                public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
                        EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                    if (equipmentSlot == EquipmentSlot.CHEST) {
                        if (this.model == null) {
                            this.model = new GhillieBodyModel(
                                    Minecraft.getInstance().getEntityModels().bakeLayer(GhillieBodyModel.LAYER_LOCATION));
                        }
                        return this.model;
                    }
                    return original;
                }
            }, ModItems.GHILLIE_SUIT.get());

            event.registerItem(new IClientItemExtensions() {
                private GhillieLegsModel model;

                @Override
                public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
                        EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                    if (equipmentSlot == EquipmentSlot.LEGS) {
                        if (this.model == null) {
                            this.model = new GhillieLegsModel(
                                    Minecraft.getInstance().getEntityModels().bakeLayer(GhillieLegsModel.LAYER_LOCATION));
                        }
                        return this.model;
                    }
                    return original;
                }
            }, ModItems.GHILLIE_LEGGINGS.get());

            event.registerItem(new IClientItemExtensions() {
                private GhillieBootsModel model;

                @Override
                public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
                        EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                    if (equipmentSlot == EquipmentSlot.FEET) {
                        if (this.model == null) {
                            this.model = new GhillieBootsModel(
                                    Minecraft.getInstance().getEntityModels().bakeLayer(GhillieBootsModel.LAYER_LOCATION));
                        }
                        return this.model;
                    }
                    return original;
                }
            }, ModItems.GHILLIE_BOOTS.get());
        }

        @SubscribeEvent
        static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ModParticles.TESLA_ZAP.get(), TeslaZapParticle.Provider::new);
        }
    }
}
