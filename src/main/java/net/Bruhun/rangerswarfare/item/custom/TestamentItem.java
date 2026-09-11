package net.Bruhun.rangerswarfare.item.custom;

import net.Bruhun.rangerswarfare.entity.custom.TestamentArrowEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class TestamentItem extends TippedArrowItem {
    public TestamentItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, @Nullable ItemStack weapon) {
        return new TestamentArrowEntity(level, shooter, ammo.copyWithCount(1), weapon);
    }

    @Override
    public ItemStack getDefaultInstance() {
        return new ItemStack(this);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return this.getDescriptionId();
    }
}
