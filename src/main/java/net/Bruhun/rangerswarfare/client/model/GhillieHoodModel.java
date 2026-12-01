package net.Bruhun.rangerswarfare.client.model;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * 3D worn helmet model for the ghillie hood, converted from {@code ghillie_hood.bbmodel}
 * at the standard 0.625 head-block scale so the 16x15x16 hood wraps cleanly around the
 * player's 8x8x8 head with the front eye opening preserved.
 */
public class GhillieHoodModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "ghillie_hood"), "main");

    public GhillieHoodModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // HumanoidModel requires all 7 biped parts; unused slots stay empty.
        partdefinition.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);

        // Converted from ghillie_hood.bbmodel (16x15x16 block units * 0.625 -> 10x9.375x10 entity pixels).
        // Front is -Z (lower face veil from chin up to eyes), back is +Z.
        partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                        // Top cap: [0, 14, 0] -> [16, 15, 16]
                        .texOffs(0, 0).addBox(-5.0F, -9.375F, -5.0F, 10.0F, 0.625F, 10.0F)
                        // Back wall: [1, 1, 15] -> [15, 14, 16]
                        .texOffs(4, 12).addBox(-4.375F, -8.75F, 4.375F, 8.75F, 8.125F, 0.625F)
                        // Front lower veil (leaves eye slit open): [1, 0, 0] -> [15, 7, 1]
                        .texOffs(2, 24).addBox(-4.375F, -4.375F, -5.0F, 8.75F, 4.375F, 0.625F)
                        // Right side wall: [0, 2, 0] -> [1, 14, 16]
                        .texOffs(6, 32).addBox(-5.0F, -8.75F, -5.0F, 0.625F, 7.5F, 10.0F)
                        // Left side wall: [15, 2, 0] -> [16, 14, 16]
                        .texOffs(30, 32).addBox(4.375F, -8.75F, -5.0F, 0.625F, 7.5F, 10.0F),
                PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 64, 64);
    }
}
