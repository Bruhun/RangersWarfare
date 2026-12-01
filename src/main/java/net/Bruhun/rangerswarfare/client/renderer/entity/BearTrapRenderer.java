package net.Bruhun.rangerswarfare.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.client.model.BearTrapModel;
import net.Bruhun.rangerswarfare.entity.custom.BearTrapEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

public class BearTrapRenderer extends EntityRenderer<BearTrapEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "textures/entity/traps/bear_trap.png");
    private static final int WHITE = 0xFFFFFFFF;
    private static final float CLOSED_DEGREES = 75.0F;
    private static final int MAX_CACHED_ANGLES = 32;

    private final BearTrapModel<BearTrapEntity> model;
    private final Map<Integer, Float> previousJawAngles = new HashMap<>();

    public BearTrapRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new BearTrapModel<>(context.bakeLayer(BearTrapModel.LAYER_LOCATION));
    }

    @Override
    public void render(BearTrapEntity entity, float yaw, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int packedLight) {
        super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
        this.pruneStaleAngles(entity.level());
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.501F, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot() - 90.0F));

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));

        float progress = entity.getTriggerTicks() / (float) BearTrapEntity.TRIGGER_TICKS;
        float targetAngle = CLOSED_DEGREES * progress;
        float previousAngle = this.previousJawAngles.getOrDefault(entity.getId(), targetAngle);
        float angle = Mth.lerp(partialTick, previousAngle, targetAngle);
        if (Math.abs(previousAngle - targetAngle) < 0.01F) {
            this.previousJawAngles.remove(entity.getId());
        } else {
            this.previousJawAngles.put(entity.getId(), angle);
        }

        this.model.setJawRotation(angle);
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, WHITE);
        this.model.resetJawRotation();

        poseStack.popPose();
    }

    private void pruneStaleAngles(Level level) {
        if (this.previousJawAngles.size() > MAX_CACHED_ANGLES) {
            this.previousJawAngles.entrySet().removeIf(entry -> level.getEntity(entry.getKey()) == null);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(BearTrapEntity entity) {
        return TEXTURE;
    }
}
