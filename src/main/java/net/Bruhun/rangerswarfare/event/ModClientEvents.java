package net.Bruhun.rangerswarfare.event;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.minecraft.client.player.Input;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

@EventBusSubscriber(modid = RangersWarfare.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    // For not slowing down the player while drawing the HandCrossBow.
    public static void onMovementInputUpdate(MovementInputUpdateEvent event) {

        Player player = event.getEntity();

        if (player.isUsingItem() && player.getUseItem().is(ModItems.HAND_CROSSBOW)) {
            float factor = Config.HAND_CROSSBOW_DRAW_SLOWDOWN.get().floatValue();
            float comp = factor / 0.2F; // pre-compensate vanilla's 0.2F multiply
            Input input = event.getInput();
            input.leftImpulse *= comp;
            input.forwardImpulse *= comp;
        }
    }
}
