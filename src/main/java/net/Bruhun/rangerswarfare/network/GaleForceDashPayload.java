package net.Bruhun.rangerswarfare.network;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record GaleForceDashPayload(float leftImpulse, float forwardImpulse) implements CustomPacketPayload {

    public static final Type<GaleForceDashPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "galeforce_dash"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GaleForceDashPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, GaleForceDashPayload::leftImpulse,
            ByteBufCodecs.FLOAT, GaleForceDashPayload::forwardImpulse,
            GaleForceDashPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(GaleForceDashPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            float left = payload.leftImpulse();
            float forward = payload.forwardImpulse();

            // Snap the movement input to the nearest of the 8 compass directions.
            if (left * left + forward * forward < 0.0001F) {
                forward = 1.0F;
            } else {
                double angle = Math.atan2(left, forward);
                angle = Math.round(angle / (Math.PI / 4.0)) * (Math.PI / 4.0);
                left = (float) Math.sin(angle);
                forward = (float) Math.cos(angle);
            }

            Vec3 direction = new Vec3(left, 0.0, forward)
                    .yRot(-player.getYRot() * (float) (Math.PI / 180.0));
            player.setDeltaMovement(direction.scale(Config.GALE_FORCE_DASH_SPEED.get()));
            player.hurtMarked = true;
            player.fallDistance = 0.0F;
        }
    }
}
