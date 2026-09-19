package net.Bruhun.rangerswarfare.network;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.menu.TrapConfigMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TrapSettingPayload(int entityId, int settingIndex, int rawValue) implements CustomPacketPayload {

    public static final Type<TrapSettingPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "trap_setting"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TrapSettingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TrapSettingPayload::entityId,
            ByteBufCodecs.VAR_INT, TrapSettingPayload::settingIndex,
            ByteBufCodecs.VAR_INT, TrapSettingPayload::rawValue,
            TrapSettingPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TrapSettingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player
                && player.containerMenu instanceof TrapConfigMenu menu
                && menu.getEntityId() == payload.entityId()) {
            menu.updateSetting(payload.settingIndex(), payload.rawValue());
        }
    }
}
