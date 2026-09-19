package net.Bruhun.rangerswarfare.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.client.model.CatapultModel;
import net.Bruhun.rangerswarfare.entity.custom.CatapultEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class CatapultRenderer extends EntityRenderer<CatapultEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "textures/entity/traps/catapult.png");
    private static final int WHITE = 0xFFFFFFFF;
    private static final float PULL_BACK_DEGREES = 45.0F;
    private static final float ARM_START_OFFSET_DEGREES = 270.0F;

    private final CatapultModel<CatapultEntity> model;

    public CatapultRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new CatapultModel<>(context.bakeLayer(CatapultModel.LAYER_LOCATION));
    }

    @Override
    public void render(CatapultEntity entity, float yaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.501F, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot() - 90.0F));

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

        float progress = entity.getChargeMax() <= 0 ? 0.0F : entity.getCharge() / (float) entity.getChargeMax();
        int padColor = entity.getCharge() > 0 ? redToGreen(progress) : WHITE;

        this.model.renderBase(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, WHITE);
        this.model.renderChargePad(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, WHITE);
        this.model.renderOuterRing(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, padColor);

        this.model.setArmRotation(entity.getLaunchPitch() + ARM_START_OFFSET_DEGREES + progress * PULL_BACK_DEGREES);
        this.model.renderArm(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, WHITE);
        this.model.resetArmRotation();

        poseStack.popPose();
    }

    private static int redToGreen(float progress) {
        return hsvToRgb(progress * 120.0F, 1.0F, 1.0F);
    }

    private static int hsvToRgb(float hueDegrees, float saturation, float value) {
        float h = ((hueDegrees % 360.0F) / 60.0F);
        float c = value * saturation;
        float x = c * (1.0F - Math.abs(h % 2.0F - 1.0F));
        float m = value - c;
        float r = 0.0F;
        float g = 0.0F;
        float b = 0.0F;
        if (h < 1.0F) {
            r = c; g = x;
        } else if (h < 2.0F) {
            r = x; g = c;
        } else if (h < 3.0F) {
            g = c; b = x;
        } else if (h < 4.0F) {
            g = x; b = c;
        } else if (h < 5.0F) {
            r = x; b = c;
        } else {
            r = c; b = x;
        }
        int ri = (int) ((r + m) * 255.0F);
        int gi = (int) ((g + m) * 255.0F);
        int bi = (int) ((b + m) * 255.0F);
        return 0xFF000000 | (ri << 16) | (gi << 8) | bi;
    }

    @Override
    public ResourceLocation getTextureLocation(CatapultEntity entity) {
        return TEXTURE;
    }
}
