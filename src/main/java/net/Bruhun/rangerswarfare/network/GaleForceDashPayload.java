package net.Bruhun.rangerswarfare.network;

import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.entity.ModAttachments;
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

    /** Oldest a saved request may be, in ticks, when the server fires the crossbow. */
    private static final long REQUEST_MAX_AGE_TICKS = 5L;

    /** A dash the client asked for; it does nothing until the server fires a Gale Force. */
    public record DashRequest(float left, float forward, long gameTime) {
        //Stores direction and the game time when the request was made, to check for staleness.
    }

    /**
     * Only saves the request. The client runs {@code Item#use} (which sends this payload)
     * before it sends the vanilla use-item packet, so this always arrives before the shot.
     */
    public static void handle(GaleForceDashPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            saveRequest(player, payload);
        }
    }

    /** Saves the request for this player's next shot, replacing any older one. */
    public static void saveRequest(ServerPlayer player, GaleForceDashPayload payload) {
        float left = payload.leftImpulse();
        float forward = payload.forwardImpulse();
        if (!Float.isFinite(left) || !Float.isFinite(forward)) {
            left = 0.0F;
            forward = 0.0F;
        }
        player.setData(ModAttachments.GALE_FORCE_DASH_REQUEST,
                new DashRequest(left, forward, player.level().getGameTime()));
    }

    /**
     * Called on the server by {@code GaleForceItem} after a Gale Force shot attempt. Always
     * uses up the saved request, and dashes only if the crossbow really fired, the request
     * is recent, and the player is on the ground.
     */
    public static void onServerShot(ServerPlayer player, boolean fired) {
        DashRequest request = player.removeData(ModAttachments.GALE_FORCE_DASH_REQUEST);
        if (request == null || !fired) {
            return;
        }
        long age = player.level().getGameTime() - request.gameTime();
        if (age < 0L || age > REQUEST_MAX_AGE_TICKS) {
            return;
        }
        if (!player.isAlive() || player.isSpectator() || player.isPassenger() || !player.onGround()) {
            return;
        }
        applyDash(player, request.left(), request.forward());
    }

    private static void applyDash(ServerPlayer player, float left, float forward) {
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
