package net.Bruhun.rangerswarfare.item.custom;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Custom armor item for ghillie pieces that use a dedicated 3D {@code HumanoidModel}
 * textured with the tiled oak-leaves armor texture.
 */
public class GhillieArmorItem extends ArmorItem {
    public static final ResourceLocation OAK_LEAVES_ARMOR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RangersWarfare.MODID, "textures/models/armor/ghillie_oak_leaves.png");

    public GhillieArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    /** Ghillie pieces can't be enchanted at an enchanting table. */
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    /** Ghillie pieces can't be enchanted with books in an anvil either. */
    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }

    @Override
    public @Nullable ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
            ArmorMaterial.Layer layer, boolean innerModel) {
        return OAK_LEAVES_ARMOR_TEXTURE;
    }
}
