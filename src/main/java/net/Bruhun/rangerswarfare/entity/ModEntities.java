package net.Bruhun.rangerswarfare.entity;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.entity.custom.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, RangersWarfare.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<HandCrossbowBoltEntity>> HAND_CROSSBOW_BOLT =
            ENTITIES.register("hand_crossbow_bolt",
                    () -> EntityType.Builder.<HandCrossbowBoltEntity>of(HandCrossbowBoltEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("hand_crossbow_bolt"));

    public static final DeferredHolder<EntityType<?>, EntityType<TestamentArrowEntity>> TESTAMENT_ARROW =
            ENTITIES.register("testament_arrow",
                    () -> EntityType.Builder.<TestamentArrowEntity>of(TestamentArrowEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("testament_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<FlameTrapEntity>> FLAME_TRAP =
            ENTITIES.register("flame_trap",
                    () -> EntityType.Builder.<FlameTrapEntity>of(FlameTrapEntity::new, MobCategory.MISC)
                            .sized(1.0F, 1.0F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("flame_trap"));

    public static final DeferredHolder<EntityType<?>, EntityType<BearTrapEntity>> BEAR_TRAP =
            ENTITIES.register("bear_trap",
                    () -> EntityType.Builder.<BearTrapEntity>of(BearTrapEntity::new, MobCategory.MISC)
                            .sized(1.0F, 1.0F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("bear_trap"));

    public static final DeferredHolder<EntityType<?>, EntityType<CatapultEntity>> CATAPULT =
            ENTITIES.register("catapult",
                    () -> EntityType.Builder.<CatapultEntity>of(CatapultEntity::new, MobCategory.MISC)
                            .sized(1.0F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("catapult"));

    public static final DeferredHolder<EntityType<?>, EntityType<TeslaTrapEntity>> TESLA_TRAP =
            ENTITIES.register("tesla_trap",
                    () -> EntityType.Builder.<TeslaTrapEntity>of(TeslaTrapEntity::new, MobCategory.MISC)
                            .sized(1.0F, 1.0F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("tesla_trap"));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
