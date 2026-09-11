package net.Bruhun.rangerswarfare.item.custom.recipe;

import net.Bruhun.rangerswarfare.item.ModItems;
import net.Bruhun.rangerswarfare.item.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class TippedTestamentRecipe extends CustomRecipe {

    public TippedTestamentRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput craftingInput, Level level) {
        if (craftingInput.width() != 3 || craftingInput.height() != 3) {
            return false;
        }
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                ItemStack stack = craftingInput.getItem(x, y);
                if (stack.isEmpty()) {
                    return false;
                }
                if (x == 1 && y == 1) {
                    PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
                    if (!(stack.getItem() instanceof PotionItem) || contents == null || contents.is(Potions.WATER)) {
                        return false;
                    }
                } else if (!stack.is(ModItems.TESTAMENT)) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput craftingInput, HolderLookup.Provider provider) {
        ItemStack center = craftingInput.getItem(1, 1);
        PotionContents contents = center.get(DataComponents.POTION_CONTENTS);
        if (!(center.getItem() instanceof PotionItem) || contents == null) {
            return ItemStack.EMPTY;
        }
        ItemStack result = new ItemStack(ModItems.TESTAMENT.get(), 8);
        result.set(DataComponents.POTION_CONTENTS, contents);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.TIPPED_TESTAMENT.get();
    }
}
