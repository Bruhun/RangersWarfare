package net.Bruhun.rangerswarfare.client.model;

// Made with Blockbench 5.2.2 (TeslaTrap.bbmodel), ported to 1.21.1 Mojang mappings.

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class TeslaTrapModel<T extends Entity> extends EntityModel<T> {
	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "tesla_trap"), "main");
	private final ModelPart cross;
	private final ModelPart base;
	private final ModelPart head;
	private final ModelPart coil;
	private final ModelPart corners;

	public TeslaTrapModel(ModelPart root) {
		this.cross = root.getChild("cross");
		this.base = root.getChild("base");
		this.head = root.getChild("head");
		this.coil = this.head.getChild("coil");
		this.corners = this.head.getChild("corners");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		partdefinition.addOrReplaceChild("cross", CubeListBuilder.create().texOffs(20, 41).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 14.0F, 0.0F));

		partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -2.0F, -8.0F, 16.0F, 2.0F, 16.0F, new CubeDeformation(0.0F))
		.texOffs(0, 18).addBox(-6.0F, -4.0F, -6.0F, 12.0F, 2.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-5.0F, -2.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, 14.0F, 0.0F));

		head.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(24, 32).addBox(-5.0F, -2.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(-0.01F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 1.5708F, 1.5708F));

		PartDefinition coil = head.addOrReplaceChild("coil", CubeListBuilder.create().texOffs(0, 36).addBox(-4.0F, -3.0F, -6.0F, 8.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(20, 36).addBox(-4.0F, -3.0F, 4.0F, 8.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		coil.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 41).addBox(-4.0F, -3.0F, -1.0F, 8.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		coil.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(40, 36).addBox(-4.0F, -3.0F, -1.0F, 8.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition corners = head.addOrReplaceChild("corners", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		corners.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, 46).addBox(2.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 0.0F, 2.0F, 0.0F, -1.5708F, 0.0F));

		corners.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(44, 41).addBox(2.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, 0.0F, -8.0F, 0.0F, -1.5708F, 0.0F));

		corners.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(36, 41).addBox(2.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, 0.0F, 2.0F, 0.0F, -1.5708F, 0.0F));

		corners.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(28, 41).addBox(2.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, 0.0F, -8.0F, 0.0F, -1.5708F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		cross.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
		base.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
		head.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}
}
