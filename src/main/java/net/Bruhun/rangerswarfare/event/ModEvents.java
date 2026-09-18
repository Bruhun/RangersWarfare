package net.Bruhun.rangerswarfare.event;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.entity.custom.HandCrossbowBoltEntity;
import net.Bruhun.rangerswarfare.entity.custom.TestamentArrowEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = RangersWarfare.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ModEvents {

    @SubscribeEvent
    // for HandCrossbow's custom bolt disappearance particle spawning logic
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof HandCrossbowBoltEntity bolt) {
            if (event.getLevel() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SMOKE,
                        bolt.getX(), bolt.getY(), bolt.getZ(), 10, 0.25, 0.25, 0.25, 0.05);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0) {
            return;
        }
        if (!(event.getSource().getDirectEntity() instanceof TestamentArrowEntity arrow)) {
            return;
        }
        PotionContents contents = arrow.getPickupItemStackOrigin().get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return;
        }
        contents.forEachEffect(instance -> event.getEntity().addEffect(new MobEffectInstance(
                instance.getEffect(),
                Math.max(instance.mapDuration(d -> d / 8), 1), // Tipped arrows last 1/8 of potions duration.
                instance.getAmplifier(),
                instance.isAmbient(),
                instance.isVisible())));
    }
}
