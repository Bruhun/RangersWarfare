package net.Bruhun.rangerswarfare;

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

import com.mojang.logging.LogUtils;
import net.Bruhun.rangerswarfare.block.ModBlocks;
import net.Bruhun.rangerswarfare.client.model.BearTrapModel;
import net.Bruhun.rangerswarfare.client.model.CatapultModel;
import net.Bruhun.rangerswarfare.client.model.FlameTrapModel;
import net.Bruhun.rangerswarfare.client.renderer.entity.BearTrapRenderer;
import net.Bruhun.rangerswarfare.client.renderer.entity.CatapultRenderer;
import net.Bruhun.rangerswarfare.client.renderer.entity.FlameTrapRenderer;
import net.Bruhun.rangerswarfare.client.renderer.entity.HandCrossbowBoltRenderer;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.item.ModRecipes;
import net.Bruhun.rangerswarfare.menu.ModMenuTypes;
import net.Bruhun.rangerswarfare.network.GaleForceDashPayload;
import net.Bruhun.rangerswarfare.network.TrapSettingPayload;
import net.Bruhun.rangerswarfare.worldgen.ModConfiguredFeatures;
import net.Bruhun.rangerswarfare.worldgen.ModPlacedFeatures;
import net.Bruhun.rangerswarfare.client.screen.TrapConfigScreen;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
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
        ModMenuTypes.register(modEventBus);

        ModConfiguredFeatures.register(modEventBus);
        ModPlacedFeatures.register(modEventBus);

        new PayloadRegistrar("1")
                .playToServer(TrapSettingPayload.TYPE, TrapSettingPayload.STREAM_CODEC, TrapSettingPayload::handle)
                .playToServer(GaleForceDashPayload.TYPE, GaleForceDashPayload.STREAM_CODEC, GaleForceDashPayload::handle);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.TESTAMENT);
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS){
            event.accept(ModItems.TEST_BLOCK_ITEM);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    // The cone hat is not an ArmorItem, so NeoForge skips it when damaging armor.
    // Give it iron-helmet behavior by applying the same durability damage vanilla applies to armor.
    @SubscribeEvent
    public void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!event.isCanceled() && event.getEntity() instanceof Player player) {
            ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
            if (helmet.is(ModItems.CONE_HAT.get()) && helmet.canBeHurtBy(event.getSource())) {
                helmet.hurtAndBreak((int) Math.max(1.0F, event.getAmount() / 4.0F), player, EquipmentSlot.HEAD);
            }
        }
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @EventBusSubscriber(modid = RangersWarfare.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static class ClientModEvents {

        @SubscribeEvent
        static void onClientSetup(FMLClientSetupEvent event) {
            // Some client setup code
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());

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

            EntityRenderers.register(ModEntities.CATAPULT.get(), CatapultRenderer::new);

            EntityRenderers.register(ModEntities.BEAR_TRAP.get(), BearTrapRenderer::new);
        }

        @SubscribeEvent
        static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
            event.register(ModMenuTypes.TRAP_CONFIG.get(), TrapConfigScreen::new);
        }

        @SubscribeEvent
        static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(FlameTrapModel.LAYER_LOCATION, FlameTrapModel::createBodyLayer);
            event.registerLayerDefinition(CatapultModel.LAYER_LOCATION, CatapultModel::createBodyLayer);
            event.registerLayerDefinition(BearTrapModel.LAYER_LOCATION, BearTrapModel::createBodyLayer);
        }
    }
}
