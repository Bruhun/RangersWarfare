package net.Bruhun.rangerswarfare.client;

import net.Bruhun.rangerswarfare.network.GaleForceDashPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

public final class GaleForceClientHooks {

    private GaleForceClientHooks() {
    }

    public static void onGaleForceShoot(LivingEntity shooter) {
        // Sent before the use-item packet; the server saves it and dashes when it fires the shot.
        // It also refuses mid-air dashes, so skip the packet when not on the ground.
        if (shooter instanceof LocalPlayer player && player.onGround()) {
            PacketDistributor.sendToServer(new GaleForceDashPayload(
                    player.input.leftImpulse, player.input.forwardImpulse));
        }
    }
}
