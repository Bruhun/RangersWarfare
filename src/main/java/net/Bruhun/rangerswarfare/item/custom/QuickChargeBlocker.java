package net.Bruhun.rangerswarfare.item.custom;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * Shared by the Hand Crossbow and Gale Force. Their draw time comes from the config, so
 * Quick Charge would do nothing. They stay in the crossbow tag for Multishot and Piercing,
 * so Quick Charge is blocked here instead.
 */
final class QuickChargeBlocker {

    private QuickChargeBlocker() {
    }

    static boolean isQuickCharge(Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.QUICK_CHARGE);
    }

    static boolean hasQuickCharge(ItemStack book) {
        return book.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
                .keySet().stream().anyMatch(QuickChargeBlocker::isQuickCharge);
    }
}
