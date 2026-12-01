package net.Bruhun.rangerswarfare.entity;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.network.GaleForceDashPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.UUID;
import java.util.function.Supplier;

public class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, RangersWarfare.MODID);

    /**
     * UUID of the bear trap currently holding this entity.
     * <p>Intentionally non-persistent (no serializer): stale values can never block
     * targeting after a world reload. Bear traps skip entities that carry another
     * trap's UUID while scanning, which stops adjacent traps from stealing targets.</p>
     */
    public static final Supplier<AttachmentType<UUID>> TRAPPED_BY =
            ATTACHMENT_TYPES.register("trapped_by", () -> AttachmentType.builder(() -> (UUID) null).build());

    /**
     * Dash request waiting for this player's next Gale Force shot.
     * <p>Server-only and non-persistent. The request arrives before the shot, so it is
     * saved here until {@code GaleForceDashPayload#onServerShot} uses it up.</p>
     */
    public static final Supplier<AttachmentType<GaleForceDashPayload.DashRequest>> GALE_FORCE_DASH_REQUEST =
            ATTACHMENT_TYPES.register("gale_force_dash_request", () -> AttachmentType.builder(
                    () -> new GaleForceDashPayload.DashRequest(0.0F, 0.0F, -1L)).build());

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
