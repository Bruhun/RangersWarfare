package net.Bruhun.rangerswarfare.client;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.effect.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.Input;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Client-side stun handling for the tesla trap's shocked effect.
 * Blocks movement input and inventory/container screens while the local player is stunned.
 */
@EventBusSubscriber(modid = RangersWarfare.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class TeslaStunClientHooks {

    private TeslaStunClientHooks() {
    }

    @SubscribeEvent
    public static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        Player player = event.getEntity();
        if (isStunned(player)) {
            Input input = event.getInput();
            input.leftImpulse = 0.0F;
            input.forwardImpulse = 0.0F;
            input.jumping = false;
        }
    }

    @SubscribeEvent
    public static void onScreenOpen(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof AbstractContainerScreen<?>) {
            Player player = Minecraft.getInstance().player;
            if (player != null && isStunned(player)) {
                event.setCanceled(true);
            }
        }
    }

    private static boolean isStunned(Player player) {
        return player.hasEffect(ModEffects.SHOCKED_EFFECT);
    }
}
