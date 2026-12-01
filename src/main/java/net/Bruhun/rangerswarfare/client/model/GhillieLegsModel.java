package net.Bruhun.rangerswarfare.client.model;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * 3D worn leggings model for the ghillie leggings, converted from {@code gh_leg.bbmodel}
 * (two box-UV 4x12x4 leg cubes on the 64x64 oak-leaves texture).
 *
 * <p>The legs are inflated by 0.5 / 0.49 (matching the bbmodel) so they sit outside the
 * player's {@code +0.25F} pants layer, and the two inflations differ slightly so the inner
 * faces where the legs overlap never Z-fight.</p>
 */
public class GhillieLegsModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "ghillie_legs"), "main");

    public GhillieLegsModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // HumanoidModel requires all 7 biped parts; unused slots stay empty.
        partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);

        // Right leg ("right_leg"): [8, 0, 7] -> [12, 12, 11], inflate 0.5, box UV at (0, 0).
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)),
                PartPose.offset(-1.9F, 12.0F, 0.0F));

        // Left leg ("left_leg"): [4, 0, 7] -> [8, 12, 11], inflate 0.49, box UV at (48, 0).
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.49F)),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }
}
