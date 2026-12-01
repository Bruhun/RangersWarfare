package net.Bruhun.rangerswarfare.event;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.item.custom.GhillieSet;
import net.minecraft.client.player.Input;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.Bruhun.rangerswarfare.client.GhillieSetTooltip;
import net.Bruhun.rangerswarfare.tags.ModTags;
import com.mojang.datafixers.util.Either;
import net.neoforged.neoforge.common.util.TriState;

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

    @SubscribeEvent
    // Full ghillie set: nametag stays hidden for every viewer, since each client checks
    // the rendered entity's armor (armor contents are synced).
    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (Config.GHILLIE_HIDE_NAMETAG.get()
                && event.getEntity() instanceof Player player
                && GhillieSet.isFullSet(player)) {
            event.setCanRender(TriState.FALSE);
        }
    }

    @SubscribeEvent
    // Ghillie pieces: append the set-bonus lines (small font, blue once each tier is active).
    public static void onGatherTooltipComponents(RenderTooltipEvent.GatherComponents event) {
        if (event.getItemStack().is(ModTags.ItemTags.GHILLIE_PIECES)) {
            event.getTooltipElements().add(Either.right(GhillieSetTooltip.forLocalPlayer()));
        }
    }
}
