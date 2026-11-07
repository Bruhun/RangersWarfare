package net.Bruhun.rangerswarfare.client.model;// Made with Blockbench 5.2.2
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

public class BearTrapModel<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "bear_trap"), "main");
	private final ModelPart base;
	private final ModelPart outerRing;
	private final ModelPart bearTrap;
	private final ModelPart right;
	private final ModelPart longbones2;
	private final ModelPart lowbones2;
	private final ModelPart base2;
	private final ModelPart left;
	private final ModelPart longbones;
	private final ModelPart lowbones;
	private final ModelPart base3;

	public BearTrapModel(ModelPart root) {
		this.base = root.getChild("base");
		this.outerRing = root.getChild("outerRing");
		this.bearTrap = root.getChild("BearTrap");
		this.right = this.bearTrap.getChild("right");
		this.longbones2 = this.right.getChild("longbones2");
		this.lowbones2 = this.right.getChild("lowbones2");
		this.base2 = this.right.getChild("base2");
		this.left = this.bearTrap.getChild("left");
		this.longbones = this.left.getChild("longbones");
		this.lowbones = this.left.getChild("lowbones");
		this.base3 = this.left.getChild("base3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition base = partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -2.0F, -8.0F, 16.0F, 2.0F, 16.0F, new CubeDeformation(0.0F))
		.texOffs(40, 18).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition outerRing = partdefinition.addOrReplaceChild("outerRing", CubeListBuilder.create().texOffs(40, 30).addBox(-6.0F, -4.0F, 5.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 33).addBox(-6.0F, -4.0F, -6.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition cube_r1 = outerRing.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(40, 39).addBox(-5.0F, -2.0F, 5.0F, 10.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(11.0F, -2.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition cube_r2 = outerRing.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(40, 36).addBox(-5.0F, -2.0F, 5.0F, 10.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition BearTrap = partdefinition.addOrReplaceChild("BearTrap", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, 0.0F));

		PartDefinition right = BearTrap.addOrReplaceChild("right", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition longbones2 = right.addOrReplaceChild("longbones2", CubeListBuilder.create().texOffs(40, 42).addBox(-7.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(-7.0F, -3.0F, 1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(-7.0F, -3.0F, 3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(-7.0F, -3.0F, 5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(-7.0F, -3.0F, -3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(-7.0F, -3.0F, -5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(-7.0F, -3.0F, -7.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition lowbones2 = right.addOrReplaceChild("lowbones2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cube_r3 = lowbones2.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(44, 42).addBox(-0.5F, 0.0F, -2.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(44, 42).addBox(-0.5F, 0.0F, -4.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, -2.0F, 5.5F, 0.0F, 1.5708F, 0.0F));

		PartDefinition cube_r4 = lowbones2.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(44, 42).addBox(-0.5F, 0.0F, -2.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(44, 42).addBox(-0.5F, 0.0F, -4.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, -2.0F, -6.5F, 0.0F, 1.5708F, 0.0F));

		PartDefinition base2 = right.addOrReplaceChild("base2", CubeListBuilder.create().texOffs(0, 18).addBox(-7.0F, -1.0F, -7.0F, 7.0F, 1.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition left = BearTrap.addOrReplaceChild("left", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition longbones = left.addOrReplaceChild("longbones", CubeListBuilder.create().texOffs(40, 42).addBox(6.0F, -3.0F, -7.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(6.0F, -3.0F, -5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(6.0F, -3.0F, -3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(6.0F, -3.0F, 5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(6.0F, -3.0F, 3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(6.0F, -3.0F, 1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(40, 42).addBox(6.0F, -3.0F, -1.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition lowbones = left.addOrReplaceChild("lowbones", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cube_r5 = lowbones.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(44, 42).addBox(-0.5F, 0.0F, 3.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(44, 42).addBox(-0.5F, 0.0F, 5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, -2.0F, 5.5F, 0.0F, 1.5708F, 0.0F));

		PartDefinition cube_r6 = lowbones.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(44, 42).addBox(-0.5F, 0.0F, 3.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
		.texOffs(44, 42).addBox(-0.5F, 0.0F, 5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, -2.0F, -6.5F, 0.0F, 1.5708F, 0.0F));

		PartDefinition base3 = left.addOrReplaceChild("base3", CubeListBuilder.create().texOffs(0, 32).addBox(0.0F, -1.0F, -7.0F, 7.0F, 1.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	public void setJawRotation(float degrees) {
		float radians = (float) Math.toRadians(degrees);
		this.right.zRot = radians;
		this.left.zRot = -radians;
	}

	public void resetJawRotation() {
		this.right.zRot = 0.0F;
		this.left.zRot = 0.0F;
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		base.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
		outerRing.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
		bearTrap.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}
}
