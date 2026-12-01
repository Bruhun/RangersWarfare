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
 * 3D worn chestplate model for the ghillie suit, converted from the updated
 * {@code ghillie body.bbmodel} / {@code ghillie body-wo steve.json} (16 elements:
 * torso panels + torso side planes + sleeves with inner armpit planes, shoulder caps,
 * and full-width wrist caps).
 *
 * <p>All inner faces sit outside the vanilla player's {@code +0.25F} second skin layer
 * (jacket/sleeves) and adjacent boxes are slightly separated on shared axes so cutout
 * leaf faces never Z-fight against the player or each other.</p>
 */
public class GhillieBodyModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "ghillie_body"), "main");

    public GhillieBodyModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // HumanoidModel requires all 7 biped parts; unused slots stay empty.
        partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);

        // Torso ("ghillie"): Y_bb [0..14] maps to Y_mc [-1..13] so the 12px player body sits
        // at Y_bb [1..13]. Inner Z faces (+/-2.35) and side planes (+/-4.28) clear the player
        // jacket (+/-2.25, +/-4.25).
        partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
                        // Front torso panel: [4, 0, 6] -> [12, 14, 7]
                        .texOffs(0, 0).addBox(-4.0F, -1.0F, -3.35F, 8.0F, 14.0F, 1.0F)
                        // Back torso panel: [4, 0, 11] -> [12, 14, 12]
                        .texOffs(20, 0).addBox(-4.0F, -1.0F, 2.35F, 8.0F, 14.0F, 1.0F)
                        // Right torso side plane: [4, 0, 7] -> [4, 11, 11]
                        .texOffs(0, 16).addBox(-4.28F, 2.0F, -2.30F, 0.0F, 10.95F, 4.60F)
                        // Left torso side plane: [12, 0, 7] -> [12, 10, 11]
                        .texOffs(12, 16).addBox(4.28F, 3.0F, -2.30F, 0.0F, 9.95F, 4.60F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        // Right sleeve ("right"): pivot (-5, 2, 0). Sleeve walls run down to +10.26 above the
        // full-width wrist cap (+10.28..+11.28) so there is neither a gap nor coplanar Z-fighting.
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        // Front sleeve panel: [-1, 1, 6] -> [4, 14, 7]
                        .texOffs(26, 32).addBox(-4.35F, -3.04F, -3.42F, 5.31F, 13.30F, 1.0F)
                        // Outer sleeve panel: [-1, 1, 7] -> [0, 14, 11]
                        .texOffs(14, 32).addBox(-4.35F, -3.02F, -2.38F, 1.0F, 13.28F, 4.76F)
                        // Back sleeve panel: [-1, 1, 11] -> [4, 14, 12]
                        .texOffs(0, 32).addBox(-4.35F, -3.04F, 2.42F, 5.31F, 13.30F, 1.0F)
                        // Inner sleeve plane: [4, 0, 7] -> [4, 11, 11] (clears +1.25 arm overlay & torso side)
                        .texOffs(52, 16).addBox(1.26F, 0.0F, -2.38F, 0.0F, 10.24F, 4.76F)
                        // Top shoulder cap: [0, 13, 7] -> [4, 14, 11]
                        .texOffs(40, 0).addBox(-3.30F, -3.00F, -2.38F, 4.24F, 0.65F, 4.76F)
                        // Full-width bottom wrist cap: [-1, 0, 6] -> [4, 1, 12]
                        .texOffs(0, 52).addBox(-4.35F, 10.28F, -3.42F, 5.31F, 1.0F, 6.84F),
                PartPose.offset(-5.0F, 2.0F, 0.0F));

        // Left sleeve ("left"): pivot (+5, 2, 0).
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        // Front sleeve panel: [12, 1, 6] -> [17, 14, 7]
                        .texOffs(40, 32).addBox(-0.96F, -3.04F, -3.42F, 5.31F, 13.30F, 1.0F)
                        // Outer sleeve panel: [16, 1, 7] -> [17, 14, 11]
                        .texOffs(26, 16).addBox(3.35F, -3.02F, -2.38F, 1.0F, 13.28F, 4.76F)
                        // Back sleeve panel: [12, 1, 11] -> [17, 14, 12]
                        .texOffs(40, 16).addBox(-0.96F, -3.04F, 2.42F, 5.31F, 13.30F, 1.0F)
                        // Inner sleeve plane: [12, 0, 7] -> [12, 10, 11]
                        .texOffs(52, 32).addBox(-1.26F, 1.0F, -2.38F, 0.0F, 9.24F, 4.76F)
                        // Top shoulder cap: [12, 13, 7] -> [16, 14, 11]
                        .texOffs(40, 8).addBox(-0.94F, -3.00F, -2.38F, 4.24F, 0.65F, 4.76F)
                        // Full-width bottom wrist cap: [12, 0, 6] -> [17, 1, 12]
                        .texOffs(28, 52).addBox(-0.96F, 10.28F, -3.42F, 5.31F, 1.0F, 6.84F),
                PartPose.offset(5.0F, 2.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }
}
