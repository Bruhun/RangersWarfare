package net.Bruhun.rangerswarfare.event;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.effect.ModEffects;
import net.Bruhun.rangerswarfare.entity.custom.HandCrossbowBoltEntity;
import net.Bruhun.rangerswarfare.entity.custom.TestamentArrowEntity;
import net.Bruhun.rangerswarfare.item.custom.GhillieSet;
import net.Bruhun.rangerswarfare.tags.ModTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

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

    @SubscribeEvent
    // Tesla stun: a shocked entity cannot land direct hits (melee). Server-side, so it also
    // applies to players whose client ignores the movement lock.
    public static void onStunnedAttack(LivingIncomingDamageEvent event) {
        if (!event.isCanceled()
                && event.getSource().getDirectEntity() instanceof LivingEntity attacker
                && attacker.hasEffect(ModEffects.SHOCKED_EFFECT)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    // Full ghillie set: ignore trap damage (flame burns, tesla zaps, bear snaps).
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!event.isCanceled()
                && event.getEntity() instanceof Player player
                && event.getSource().is(ModTags.DamageTypeTags.TRAP_DAMAGE)
                && GhillieSet.isFullSet(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    // Full ghillie set: silence footsteps/fall/swim. Fires on the server (sound is never
    // broadcast to other players) and on the client (the wearer's own predicted sounds).
    public static void onPlayLevelSoundAtEntity(PlayLevelSoundEvent.AtEntity event) {
        if (GhillieSet.shouldSilenceSound(event.getEntity(), event.getSound())) {
            event.setCanceled(true);
        }
    }
}
