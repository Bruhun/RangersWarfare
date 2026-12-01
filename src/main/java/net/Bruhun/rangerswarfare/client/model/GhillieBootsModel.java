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
 * 3D worn boots model for the ghillie boots, converted from {@code gh_boots.bbmodel}
 * (two 4x4x4 cubes around the bottom of each leg on the 64x64 oak-leaves texture).
 *
 * <p>The boots are inflated by 1.0 / 0.99 (matching the bbmodel, and vanilla's outer armor
 * layer) so they sit outside the ghillie leggings' 0.5 inflation, and the two inflations
 * differ slightly so the inner faces where the boots overlap never Z-fight.</p>
 */
public class GhillieBootsModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "ghillie_boots"), "main");

    public GhillieBootsModel(ModelPart root) {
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

        // Right boot ("right leg"): [8, 0, 6] -> [12, 4, 10], inflate 0.99. Bottom 4px of the leg.
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.99F)),
                PartPose.offset(-1.9F, 12.0F, 0.0F));

        // Left boot ("left"): [4, 0, 6] -> [8, 4, 10], inflate 1.0.
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(16, 16).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(1.0F)),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }
}
