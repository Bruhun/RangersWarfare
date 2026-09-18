package net.Bruhun.rangerswarfare.entity;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.entity.custom.HandCrossbowBoltEntity;
import net.Bruhun.rangerswarfare.entity.custom.TestamentArrowEntity;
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

    public static final DeferredHolder<EntityType<?>, EntityType<FireTrapEntity>> FIRE_TRAP =
            ENTITIES.register("fire_trap",
                    () -> EntityType.Builder.<FireTrapEntity>of(FireTrapEntity::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("fire_trap"));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
