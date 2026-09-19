package net.Bruhun.rangerswarfare.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.client.model.FlameTrapModel;
import net.Bruhun.rangerswarfare.entity.custom.FlameTrapEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class FlameTrapRenderer extends EntityRenderer<FlameTrapEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "textures/entity/traps/flame_trap.png");
    private final FlameTrapModel<FlameTrapEntity> model;

    public FlameTrapRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new FlameTrapModel<>(context.bakeLayer(FlameTrapModel.LAYER_LOCATION));
    }

    @Override
    public void render(FlameTrapEntity entity, float yaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.501F, 0.0D);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(FlameTrapEntity entity) {
        return TEXTURE;
    }
}
