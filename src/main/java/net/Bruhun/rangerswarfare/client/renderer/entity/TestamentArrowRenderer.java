package net.Bruhun.rangerswarfare.client.renderer.entity;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.Bruhun.rangerswarfare.entity.custom.TestamentArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpectralArrowItem;
import net.minecraft.world.item.TippedArrowItem;

public class TestamentArrowRenderer extends ArrowRenderer<TestamentArrowEntity> {

    public static final ResourceLocation NORMAL_ARROW_LOCATION = TippableArrowRenderer.NORMAL_ARROW_LOCATION;
    public static final ResourceLocation TIPPED_ARROW_LOCATION = TippableArrowRenderer.TIPPED_ARROW_LOCATION;
    private static final ResourceLocation SPECTRAL_ARROW_LOCATION =
            ResourceLocation.withDefaultNamespace("textures/entity/projectiles/spectral_arrow.png");

    public TestamentArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(TestamentArrowEntity entity) {
        ItemStack stack = entity.getPickupItemStackOrigin();
        Item item = stack.getItem();
        return ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID,
                "textures/entity/projectiles/testament_arrow.png");
    }

}
