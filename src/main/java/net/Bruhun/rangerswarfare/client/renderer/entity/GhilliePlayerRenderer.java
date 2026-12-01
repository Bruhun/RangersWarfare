package net.Bruhun.rangerswarfare.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.Bruhun.rangerswarfare.Config;
import net.Bruhun.rangerswarfare.item.custom.GhillieArmorItem;
import net.Bruhun.rangerswarfare.item.custom.GhillieSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Player renderer with the ghillie translucency effect. When a player wears the full
 * ghillie set, the whole model (skin + armor layer) is drawn in the translucent pass at
 * the opacity configured in {@link Config#GHILLIE_TRANSLUCENCY}. Held items and other
 * layers keep their usual render types, so they stay fully visible.
 *
 * <p>No effect, particle or icon is involved — it is pure render-side geometry.</p>
 *
 * <p>Registered by replacing {@code EntityRenderers#PLAYER_PROVIDERS} in
 * {@code RangersWarfare.ClientModEvents#onClientSetup} (see the access transformer);
 * NeoForge 21.0 ignores {@code EntityType.PLAYER} entries in the normal renderer map.</p>
 */
public class GhilliePlayerRenderer extends PlayerRenderer {

    /**
     * Armor layer textures that should also render translucent. Chainmail is the current
     * placeholder material; the ghillie leaf textures get added here when they land.
     */
    private static final ResourceLocation[] CAMO_ARMOR_TEXTURES = {
            ResourceLocation.withDefaultNamespace("textures/models/armor/chainmail_layer_1.png"),
            ResourceLocation.withDefaultNamespace("textures/models/armor/chainmail_layer_2.png"),
            GhillieArmorItem.OAK_LEAVES_ARMOR_TEXTURE
    };

    public GhilliePlayerRenderer(EntityRendererProvider.Context context, boolean useSlimArms) {
        super(context, useSlimArms);
    }

    @Override
    public void render(AbstractClientPlayer player, float entityYaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        if (!GhillieSet.isFullSet(player)) {
            super.render(player, entityYaw, partialTick, poseStack, buffer, packedLight);
            return;
        }
        float alpha = (float) Config.GHILLIE_TRANSLUCENCY.get().doubleValue();
        if (alpha >= 1.0F) {
            super.render(player, entityYaw, partialTick, poseStack, buffer, packedLight);
            return;
        }
        super.render(player, entityYaw, partialTick, poseStack,
                new CamoBufferSource(buffer, alpha), packedLight);
    }

    @Override
    protected RenderType getRenderType(AbstractClientPlayer player, boolean bodyVisible, boolean invisible,
            boolean glowing) {
        if (GhillieSet.isFullSet(player)) {
            return RenderType.entityTranslucent(getTextureLocation(player), false);
        }
        return super.getRenderType(player, bodyVisible, invisible, glowing);
    }

    /**
     * Rewrites render types and vertex alpha for the camouflaged pass: the armor layer's
     * cutout types are swapped for a translucent type, and every vertex consumer scales
     * its alpha by the configured opacity. Cutout types that are NOT rewritten (held
     * items, cape) keep their alpha above the cutout shader's discard threshold, so they
     * render fully visible as intended.
     */
    private static final class CamoBufferSource implements MultiBufferSource {
        private final MultiBufferSource delegate;
        private final float alpha;

        private CamoBufferSource(MultiBufferSource delegate, float alpha) {
            this.delegate = delegate;
            this.alpha = alpha;
        }

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            for (ResourceLocation texture : CAMO_ARMOR_TEXTURES) {
                if (type == RenderType.armorCutoutNoCull(texture)) {
                    return new AlphaMaskConsumer(
                            delegate.getBuffer(RenderType.entityTranslucent(texture, false)), alpha);
                }
            }
            return new AlphaMaskConsumer(delegate.getBuffer(type), alpha);
        }
    }

    /** Delegating VertexConsumer that scales every vertex alpha by a fixed factor. */
    private static final class AlphaMaskConsumer implements VertexConsumer {
        private final VertexConsumer delegate;
        private final float alpha;

        private AlphaMaskConsumer(VertexConsumer delegate, float alpha) {
            this.delegate = delegate;
            this.alpha = alpha;
        }

        private int scaleAlpha(int rgba) {
            int scaled = Math.round(((rgba >>> 24) & 0xFF) * alpha);
            return (rgba & 0x00FFFFFF) | (scaled << 24);
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            delegate.setColor(r, g, b, Math.round(a * alpha));
            return this;
        }

        @Override
        public VertexConsumer setColor(int rgba) {
            delegate.setColor(scaleAlpha(rgba));
            return this;
        }

        @Override
        public VertexConsumer setColor(float r, float g, float b, float a) {
            delegate.setColor(r, g, b, a * alpha);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setLight(int packed) {
            delegate.setLight(packed);
            return this;
        }

        @Override
        public VertexConsumer setOverlay(int packed) {
            delegate.setOverlay(packed);
            return this;
        }

        @Override
        public VertexConsumer setWhiteAlpha(int whiteAlpha) {
            delegate.setWhiteAlpha(whiteAlpha);
            return this;
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light,
                float normalX, float normalY, float normalZ) {
            delegate.addVertex(x, y, z, scaleAlpha(color), u, v, overlay, light, normalX, normalY, normalZ);
        }

        @Override
        public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float r, float g, float b, float a,
                int packedLight, int packedOverlay) {
            delegate.putBulkData(pose, quad, r, g, b, a * alpha, packedLight, packedOverlay);
        }

        @Override
        public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] colors, float r, float g, float b,
                float a, int[] lights, int packedOverlay, boolean readAlpha) {
            delegate.putBulkData(pose, quad, colors, r, g, b, a * alpha, lights, packedOverlay, readAlpha);
        }
    }
}
