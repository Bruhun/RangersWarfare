package net.Bruhun.rangerswarfare.client.model;
// Made with Blockbench 5.2.0
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class CatapultModel<T extends Entity> extends EntityModel<T> {
	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "catapult"), "main");
	private final ModelPart base;
	private final ModelPart chargePad;
	private final ModelPart arm;

	public CatapultModel(ModelPart root) {
		this.base = root.getChild("base");
		this.chargePad = root.getChild("chargePad");
		this.arm = root.getChild("arm");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -2.0F, -8.0F, 16.0F, 2.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition chargePad = partdefinition.addOrReplaceChild("chargePad", CubeListBuilder.create().texOffs(0, 19).addBox(-7.0F, -4.0F, -6.0F, 14.0F, 2.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition arm = partdefinition.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -1.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(34, 55).addBox(9.0F, -1.0F, -4.0F, 7.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 20.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	public void renderBase(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		this.base.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}

	public void renderChargePad(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		this.chargePad.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}

	public void renderArm(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		this.arm.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}

	public void setArmRotation(float degrees) {
		this.arm.zRot = (float) Math.toRadians(degrees);
	}

	public void resetArmRotation() {
		this.arm.zRot = 90.0F;
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		renderBase(poseStack, vertexConsumer, packedLight, packedOverlay, color);
		renderChargePad(poseStack, vertexConsumer, packedLight, packedOverlay, color);
		renderArm(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}
}
