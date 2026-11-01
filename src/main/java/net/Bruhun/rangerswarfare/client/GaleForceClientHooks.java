package net.Bruhun.rangerswarfare.client;

import net.Bruhun.rangerswarfare.network.GaleForceDashPayload;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

public final class GaleForceClientHooks {

    private GaleForceClientHooks() {
    }

    public static void onGaleForceShoot(LivingEntity shooter) {
        if (shooter instanceof LocalPlayer player) {
            PacketDistributor.sendToServer(new GaleForceDashPayload(
                    player.input.leftImpulse, player.input.forwardImpulse));
        }
    }
}
